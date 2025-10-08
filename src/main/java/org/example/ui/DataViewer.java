package org.example.ui;

import org.example.context.DataContext;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.TableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.example.visualization.DataVisualizationStrategy;
import org.example.visualization.BarChartStrategy;
import org.example.visualization.PieChartStrategy;
import org.example.columnmodel.ColumnInfo;
import org.example.columnmodel.ColumnType;
import java.text.Collator;
import java.text.Normalizer;

public class DataViewer extends JFrame {
    private JTable table;
    private DataContext context;
    private int currentPage = 0;
    private int rowsPerPage = 20;
    private List<String[]> rows;
    private java.util.List<ColumnInfo> columnInfos;

    public DataViewer(DataContext context) {
        setTitle("Visualizador de Datos Genérico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        this.context = context;
        try {
            rows = context.getData();
            if (rows == null || rows.isEmpty()) throw new Exception("No hay datos");
            String[] headers = rows.get(0);

            // Panel superior de filtros y paginación
            JPanel controlPanel = new JPanel();
            JComboBox<String> columnSelector = new JComboBox<>(headers);
            JTextField filterField = new JTextField(15);
            JButton filterButton = new JButton("Aplicar Filtro");
            JButton prevPageButton = new JButton("Página Anterior");
            JButton nextPageButton = new JButton("Página Siguiente");
            controlPanel.add(new JLabel("Filtro:"));
            controlPanel.add(filterField);
            controlPanel.add(filterButton);
            controlPanel.add(prevPageButton);
            controlPanel.add(nextPageButton);
            add(controlPanel, BorderLayout.NORTH);

            filterButton.addActionListener(e -> {
                String filterText = filterField.getText();
                applyFilter(filterText);
            });
            prevPageButton.addActionListener(e -> {
                if (currentPage > 0) {
                    currentPage--;
                    updateTable();
                }
            });
            nextPageButton.addActionListener(e -> {
                if ((currentPage + 1) * rowsPerPage < rows.size()) {
                    currentPage++;
                    updateTable();
                }
            });

            // Panel inferior para gráficas
            JPanel chartPanel = new JPanel();
            chartPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
            JComboBox<String> modeCombo = new JComboBox<>(new String[]{"1 variable", "2 variables"});
            JComboBox<ComboColumnItem> etiquetasCombo = new JComboBox<>(new DefaultComboBoxModel<ComboColumnItem>());
            JComboBox<ComboColumnItem> datosXCombo = new JComboBox<>(new DefaultComboBoxModel<ComboColumnItem>());
            JComboBox<ComboColumnItem> datosYCombo = new JComboBox<>(new DefaultComboBoxModel<ComboColumnItem>());
            JComboBox<String> var2Combo = new JComboBox<>(headers);
            JComboBox<String> chartTypeCombo = new JComboBox<>();
            JButton generateChartButton = new JButton("Generar gráfica");
            chartPanel.add(new JLabel("Modo:"));
            chartPanel.add(modeCombo);
            chartPanel.add(new JLabel("Etiquetas:"));
            chartPanel.add(etiquetasCombo);
            chartPanel.add(new JLabel("Datos X:"));
            chartPanel.add(datosXCombo);
            chartPanel.add(new JLabel("Datos Y:"));
            chartPanel.add(datosYCombo);
            chartPanel.add(new JLabel("Tipo de gráfica:"));
            chartPanel.add(chartTypeCombo);
            chartPanel.add(generateChartButton);
            add(chartPanel, BorderLayout.SOUTH);

            // Detectar tipo de columnas y poblar columnInfos
            columnInfos = new java.util.ArrayList<>();
            int numCols = headers.length;
            for (int col = 0; col < numCols; col++) {
                int cuantitativos = 0;
                int noVacios = 0;
                for (int row = 1; row < rows.size(); row++) {
                    String val = rows.get(row)[col];
                    if (val != null && !val.trim().isEmpty()) {
                        noVacios++;
                        if (isNumeric(val)) cuantitativos++;
                    }
                }
                ColumnType tipo = (noVacios > 0 && cuantitativos >= noVacios * 0.8) ? ColumnType.CUANTITATIVA : ColumnType.CUALITATIVA;
                columnInfos.add(new ColumnInfo(headers[col], tipo));
            }
            // Generar headers con tipo para depuración
            String[] headersConTipo = new String[columnInfos.size()];
            for (int i = 0; i < columnInfos.size(); i++) {
                ColumnType tipo = columnInfos.get(i).getType();
                String sufijo = tipo == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)";
                headersConTipo[i] = columnInfos.get(i).getName() + sufijo;
            }
            // Poblar columnSelector solo con columnas válidas
            columnSelector.removeAllItems();
            for (int col = 0; col < numCols; col++) {
                ColumnType tipo = columnInfos.get(col).getType();
                if (tipo == ColumnType.CUANTITATIVA || tipo == ColumnType.CUALITATIVA) {
                    columnSelector.addItem(headersConTipo[col]);
                }
            }
            // Mostrar solo la columna seleccionada en la tabla
            columnSelector.addActionListener(e -> {
                updateTableWithColumn(columnSelector.getSelectedIndex());
            });
            // Mostrar la primera columna válida al inicio
            if (columnSelector.getItemCount() > 0) {
                columnSelector.setSelectedIndex(0);
                updateTableWithColumn(columnSelector.getSelectedIndex());
            }
            // Poblar combos de ejes: X solo cualitativas, Y solo cuantitativas
            etiquetasCombo.setModel(new DefaultComboBoxModel<>());
            datosXCombo.setModel(new DefaultComboBoxModel<>());
            datosYCombo.setModel(new DefaultComboBoxModel<>());
            for (int col = 0; col < numCols; col++) {
                ColumnType tipo = columnInfos.get(col).getType();
                if (tipo == ColumnType.CUALITATIVA) {
                    ((DefaultComboBoxModel<ComboColumnItem>)etiquetasCombo.getModel()).addElement(new ComboColumnItem(headersConTipo[col], col));
                }
                if (tipo == ColumnType.CUANTITATIVA) {
                    ((DefaultComboBoxModel<ComboColumnItem>)datosXCombo.getModel()).addElement(new ComboColumnItem(headersConTipo[col], col));
                    ((DefaultComboBoxModel<ComboColumnItem>)datosYCombo.getModel()).addElement(new ComboColumnItem(headersConTipo[col], col));
                }
            }

            modeCombo.addActionListener(e -> {
                boolean isTwoVars = modeCombo.getSelectedIndex() == 1;
                // Cambiar opciones del combo de tipo de gráfica
                chartTypeCombo.removeAllItems();
                if (isTwoVars) {
                    chartTypeCombo.addItem("Dispersión");
                    chartTypeCombo.addItem("Barras agrupadas");
                } else {
                    chartTypeCombo.addItem("Barras");
                    chartTypeCombo.addItem("Tarta");
                }
                // Visibilidad correcta de combos
                etiquetasCombo.setVisible(true); // Siempre visible
                datosXCombo.setVisible(true);    // Siempre visible
                datosYCombo.setVisible(isTwoVars); // Solo visible en modo 2 variables
                // Repoblar combos según el modo
                etiquetasCombo.removeAllItems();
                datosXCombo.removeAllItems();
                datosYCombo.removeAllItems();
                for (int col = 0; col < numCols; col++) {
                    ColumnType tipo = columnInfos.get(col).getType();
                    String nombre = headersConTipo[col];
                    if (tipo == ColumnType.CUALITATIVA) {
                        etiquetasCombo.addItem(new ComboColumnItem(nombre, col));
                    }
                    if (tipo == ColumnType.CUANTITATIVA) {
                        datosXCombo.addItem(new ComboColumnItem(nombre, col));
                        if (isTwoVars) {
                            datosYCombo.addItem(new ComboColumnItem(nombre, col));
                        }
                    }
                }
                chartPanel.revalidate();
                chartPanel.repaint();
            });
            chartTypeCombo.addItem("Barras");
            chartTypeCombo.addItem("Tarta");

            generateChartButton.addActionListener(e -> {
                String tipo = (String) chartTypeCombo.getSelectedItem();
                String modo = (String) modeCombo.getSelectedItem();
                DataVisualizationStrategy strategy = null;
                if (modo.equals("1 variable")) {
                    // Lógica original para 1 variable
                    if (tipo.equals("Barras")) {
                        strategy = new BarChartStrategy();
                    } else if (tipo.equals("Tarta")) {
                        strategy = new PieChartStrategy();
                    }
                    if (strategy != null) {
                        int etiquetasCol = ((ComboColumnItem) etiquetasCombo.getSelectedItem()).index;
                        int datosCol = ((ComboColumnItem) datosXCombo.getSelectedItem()).index;
                        showChartWindow(strategy, headers, etiquetasCol, datosCol, -1); // -1 para ignorar Y
                    } else {
                        JOptionPane.showMessageDialog(this, "Selecciona correctamente las columnas para la gráfica.");
                    }
                } else if (modo.equals("2 variables")) {
                    // Lógica para 2 variables
                    if (tipo.equals("Dispersión")) {
                        strategy = new org.example.visualization.ScatterPlotStrategy();
                        int etiquetasCol = ((ComboColumnItem) etiquetasCombo.getSelectedItem()).index;
                        int datosXCol = ((ComboColumnItem) datosXCombo.getSelectedItem()).index;
                        // Solo se pasan los 4 argumentos requeridos
                        showScatterPlotWindow((org.example.visualization.ScatterPlotStrategy)strategy, headers, etiquetasCol, datosXCol);
                    } else if (tipo.equals("Barras agrupadas")) {
                        strategy = new org.example.visualization.GroupedBarChartStrategy();
                        int etiquetasCol = ((ComboColumnItem) etiquetasCombo.getSelectedItem()).index;
                        int datosXCol = ((ComboColumnItem) datosXCombo.getSelectedItem()).index;
                        int datosYCol = ((ComboColumnItem) datosYCombo.getSelectedItem()).index;
                        showChartWindow(strategy, headers, etiquetasCol, datosXCol, datosYCol);
                    } else {
                        JOptionPane.showMessageDialog(this, "Selecciona correctamente las columnas para la gráfica.");
                    }
                }
            });

            updateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable() {
        // Usar headersConTipo para la tabla
        String[] headersConTipo = new String[columnInfos.size()];
        for (int i = 0; i < columnInfos.size(); i++) {
            ColumnType tipo = columnInfos.get(i).getType();
            String sufijo = tipo == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)";
            headersConTipo[i] = columnInfos.get(i).getName() + sufijo;
        }
        DefaultTableModel model = new DefaultTableModel(headersConTipo, 0);
        int start = currentPage * rowsPerPage + 1;
        int end = Math.min(start + rowsPerPage, rows.size());
        for (int i = start; i < end; i++) {
            model.addRow(rows.get(i));
        }
        if (table == null) {
            table = new JTable(model);
            table.setDefaultRenderer(Object.class, new ColumnTypeCellRenderer(columnInfos));
            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane, BorderLayout.CENTER);
        } else {
            table.setModel(model);
            table.setDefaultRenderer(Object.class, new ColumnTypeCellRenderer(columnInfos));
        }
        revalidate();
        repaint();
    }

    // Nueva función para mostrar solo una columna en la tabla
    private void updateTableWithColumn(int colIndex) {
        // Usar headersConTipo para la tabla de una columna
        String[] headersConTipo = new String[]{columnInfos.get(colIndex).getName() + (columnInfos.get(colIndex).getType() == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)")};
        DefaultTableModel model = new DefaultTableModel(headersConTipo, 0);
        int start = currentPage * rowsPerPage + 1;
        int end = Math.min(start + rowsPerPage, rows.size());
        for (int i = start; i < end; i++) {
            model.addRow(new String[]{rows.get(i)[colIndex]});
        }
        if (table == null) {
            table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane, BorderLayout.CENTER);
        } else {
            table.setModel(model);
        }
        revalidate();
        repaint();
    }

    private void applyFilter(String filterText) {
        rows = context.getData();
        if (filterText != null && !filterText.isEmpty()) {
            rows = rows.stream()
                    .filter(row -> String.join(" ", row).contains(filterText))
                    .toList();
        }
        currentPage = 0;
        updateTable();
    }

    private double parseDoubleSafe(String value) {
    if (value == null) return Double.NEGATIVE_INFINITY;
    value = value.replace("%", "").replace(" ", "").replace(",", ".");
    try {
        return Double.parseDouble(value);
    } catch (Exception e) {
        return Double.NEGATIVE_INFINITY; // Los valores no numéricos quedan al final
    }
}

    private void showChartWindow(DataVisualizationStrategy strategy, String[] headers, int etiquetasCol, int datosXCol, int datosYCol) {
        JFrame chartFrame = new JFrame("Gráfica");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.setSize(900, 600);
        chartFrame.setLocationRelativeTo(this);
        JPanel mainPanel = new JPanel(new BorderLayout());
        // Combos locales para la gráfica de dispersión
        JComboBox<ComboColumnItem> etiquetasCombo = new JComboBox<>();
        JComboBox<ComboColumnItem> datosXCombo = new JComboBox<>();
        JComboBox<ComboColumnItem> datosYCombo = new JComboBox<>();
        for (int i = 0; i < columnInfos.size(); i++) {
            ColumnType tipo = columnInfos.get(i).getType();
            String nombre = columnInfos.get(i).getName() + (tipo == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)");
            if (tipo == ColumnType.CUALITATIVA) {
                etiquetasCombo.addItem(new ComboColumnItem(nombre, i));
            }
            if (tipo == ColumnType.CUANTITATIVA) {
                datosXCombo.addItem(new ComboColumnItem(nombre, i));
                datosYCombo.addItem(new ComboColumnItem(nombre, i));
            }
        }
        etiquetasCombo.setSelectedIndex(Math.max(0, etiquetasCombo.getItemCount() > 0 ? findComboIndex(etiquetasCombo, etiquetasCol) : 0));
        datosXCombo.setSelectedIndex(Math.max(0, datosXCombo.getItemCount() > 0 ? findComboIndex(datosXCombo, datosXCol) : 0));
        datosYCombo.setSelectedIndex(Math.max(0, datosYCombo.getItemCount() > 0 ? findComboIndex(datosYCombo, datosYCol) : 0));
        // Controles de paginación y ordenación
        JComboBox<Integer> entriesPerPageCombo = new JComboBox<>(new Integer[]{10, 20, 50, 100, 200});
        JLabel pageLabel = new JLabel();
        JButton prevChartPageButton = new JButton("<");
        JButton nextChartPageButton = new JButton(">");
        JComboBox<String> sortCombo = new JComboBox<>(new String[]{
            "Mayor a menor (valor)",
            "Menor a mayor (valor)",
            "Alfabético ascendente (etiqueta)",
            "Alfabético descendente (etiqueta)"
        });
        JLabel ordenandoPorLabel = new JLabel();
        JPanel controlsPanel = new JPanel();
        controlsPanel.add(new JLabel("Etiquetas:"));
        controlsPanel.add(etiquetasCombo);
        controlsPanel.add(new JLabel("Datos X:"));
        controlsPanel.add(datosXCombo);
        controlsPanel.add(new JLabel("Datos Y:"));
        controlsPanel.add(datosYCombo);
        controlsPanel.add(new JLabel("Entradas por página:"));
        controlsPanel.add(entriesPerPageCombo);
        controlsPanel.add(prevChartPageButton);
        controlsPanel.add(pageLabel);
        controlsPanel.add(nextChartPageButton);
        controlsPanel.add(new JLabel("Ordenar:"));
        controlsPanel.add(sortCombo);
        controlsPanel.add(ordenandoPorLabel);
        mainPanel.add(controlsPanel, BorderLayout.SOUTH);
        chartFrame.add(mainPanel);
        // Estado de paginación y ordenación
        final int[] chartPage = {0};
        final int[] chartEntriesPerPage = {20};
        entriesPerPageCombo.setSelectedItem(20);
        // Función para actualizar la gráfica
        Runnable updateChart = () -> {
            int etiquetasColActual = ((ComboColumnItem) etiquetasCombo.getSelectedItem()).index;
            int datosXColActual = ((ComboColumnItem) datosXCombo.getSelectedItem()).index;
            int datosYColActual = ((ComboColumnItem) datosYCombo.getSelectedItem()).index;
            java.util.List<String[]> data = rows.subList(1, rows.size());
            // Para dispersión, no se ordena por valor, solo por etiqueta si se desea
            String sortType = (String) sortCombo.getSelectedItem();
            java.util.List<String[]> filteredData = new java.util.ArrayList<>(data);
            if (sortType != null && sortType.startsWith("Alfabético")) {
                Collator collator = Collator.getInstance(new java.util.Locale("es", "ES"));
                filteredData.sort((a, b) -> {
                    String sa = a[etiquetasColActual] != null ? Normalizer.normalize(a[etiquetasColActual], Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "").replaceAll("\\s", "").toLowerCase() : "";
                    String sb = b[etiquetasColActual] != null ? Normalizer.normalize(b[etiquetasColActual], Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "").replaceAll("\\s", "").toLowerCase() : "";
                    return sortType.contains("ascendente") ? collator.compare(sa, sb) : collator.compare(sb, sa);
                });
            }
            int totalPages = (int) Math.ceil(filteredData.size() / (double) chartEntriesPerPage[0]);
            int start = chartPage[0] * chartEntriesPerPage[0];
            int end = Math.min(start + chartEntriesPerPage[0], filteredData.size());
            java.util.List<String[]> pageData = filteredData.subList(start, end);
            pageLabel.setText("Página " + (chartPage[0] + 1) + " de " + totalPages);
            java.util.List<String[]> chartRows = new java.util.ArrayList<>();
            chartRows.add(headers);
            chartRows.addAll(pageData);
            JPanel chartPanelSwing;
            if (strategy instanceof org.example.visualization.ScatterPlotStrategy) {
                chartPanelSwing = ((org.example.visualization.ScatterPlotStrategy)strategy).visualize(chartRows, headers, etiquetasColActual, datosXColActual);
            } else {
                chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasColActual, datosXColActual, datosYColActual);
            }
            mainPanel.removeAll();
            mainPanel.add(chartPanelSwing, BorderLayout.CENTER);
            mainPanel.add(controlsPanel, BorderLayout.SOUTH);
            mainPanel.revalidate();
            mainPanel.repaint();
        };
        Runnable updateOrdenandoPorLabel = () -> {
            String sortType = (String) sortCombo.getSelectedItem();
            ComboColumnItem etiquetasItem = (ComboColumnItem) etiquetasCombo.getSelectedItem();
            ComboColumnItem datosItem = (ComboColumnItem) datosXCombo.getSelectedItem();
            String campo;
            if (sortType != null) {
                if (sortType.startsWith("Alfabético")) {
                    campo = etiquetasItem != null ? etiquetasItem.name : "";
                } else {
                    campo = datosItem != null ? datosItem.name : "";
                }
                ordenandoPorLabel.setText("Ordenando por: " + campo);
            } else {
                ordenandoPorLabel.setText("");
            }
        };
        entriesPerPageCombo.addActionListener(e -> {
            chartEntriesPerPage[0] = (Integer) entriesPerPageCombo.getSelectedItem();
            chartPage[0] = 0;
            updateChart.run();
        });
        prevChartPageButton.addActionListener(e -> {
            if (chartPage[0] > 0) {
                chartPage[0]--;
                updateChart.run();
            }
        });
        nextChartPageButton.addActionListener(e -> {
            int totalPages = (int) Math.ceil((rows.size()-1) / (double) chartEntriesPerPage[0]);
            if (chartPage[0] < totalPages-1) {
                chartPage[0]++;
                updateChart.run();
            }
        });
        sortCombo.addActionListener(e -> {
            chartPage[0] = 0;
            updateChart.run();
            updateOrdenandoPorLabel.run();
        });
        etiquetasCombo.addActionListener(e -> {
            updateChart.run();
            updateOrdenandoPorLabel.run();
        });
        datosXCombo.addActionListener(e -> {
            updateChart.run();
            updateOrdenandoPorLabel.run();
        });
        updateChart.run();
        updateOrdenandoPorLabel.run();
        chartFrame.setVisible(true);
    }

    // Añadir el nuevo método para dispersión
    private void showScatterPlotWindow(org.example.visualization.ScatterPlotStrategy strategy, String[] headers, int etiquetasCol, int datosXCol) {
        JFrame chartFrame = new JFrame("Gráfica de dispersión");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.setSize(900, 600);
        chartFrame.setLocationRelativeTo(this);
        java.util.List<String[]> chartRows = new java.util.ArrayList<>();
        chartRows.add(headers);
        chartRows.addAll(rows.subList(1, rows.size()));
        JPanel chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasCol, datosXCol);
        chartFrame.add(chartPanelSwing);
        chartFrame.setVisible(true);
    }

    // Métodos auxiliares
    private boolean isNumeric(String str) {
        if (str == null) return false;
        str = str.trim().replace("%", "").replace(" ", "");
        if (str.isEmpty()) return false;
        try {
            Double.parseDouble(str.replace(",", "."));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    private boolean isBoolean(String str) {
        return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false");
    }

    // Renderer personalizado para colorear columnas según tipo
    class ColumnTypeCellRenderer extends DefaultTableCellRenderer {
        private final java.util.List<ColumnInfo> columnInfos;
        public ColumnTypeCellRenderer(java.util.List<ColumnInfo> columnInfos) {
            this.columnInfos = columnInfos;
        }
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (column < columnInfos.size()) {
                ColumnType tipo = columnInfos.get(column).getType();
                if (tipo == ColumnType.CUANTITATIVA) {
                    c.setBackground(new java.awt.Color(175, 238, 238)); // azul turquesa claro
                } else if (tipo == ColumnType.CUALITATIVA) {
                    c.setBackground(new java.awt.Color(189, 183, 107)); // verde caqui claro
                } else {
                    c.setBackground(java.awt.Color.WHITE);
                }
            } else {
                c.setBackground(java.awt.Color.WHITE);
            }
            return c;
        }
    }

    // Clase auxiliar para combos de columnas
    class ComboColumnItem {
        public final String name;
        public final int index;
        public ComboColumnItem(String name, int index) {
            this.name = name;
            this.index = index;
        }
        @Override
        public String toString() { return name; }
    }
    // Añadir método auxiliar para encontrar el índice inicial en el combo
    private int findComboIndex(JComboBox<ComboColumnItem> combo, int colIndex) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).index == colIndex) return i;
        }
        return 0;
    }
}
