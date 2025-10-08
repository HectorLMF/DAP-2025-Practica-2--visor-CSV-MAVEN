package org.example.ui;

import org.example.DataContext;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;
import org.example.visualization.DataVisualizationStrategy;
import org.example.visualization.BarChartStrategy;
import org.example.visualization.PieChartStrategy;
import org.example.visualization.ScatterPlotStrategy;
import org.example.columnmodel.ColumnInfo;
import org.example.columnmodel.ColumnType;
import java.awt.event.ActionEvent;

public class DataViewer extends JFrame {
    private JTable table;
    private final int currentPage = 0;
    private final int rowsPerPage = 20;
    private List<String[]> rows;
    private final java.util.List<ColumnInfo> columnInfos = new java.util.ArrayList<>();
    private JComboBox<ComboColumnItem> datosYCombo;
    private final JPanel topPanel = new JPanel();

    public DataViewer(DataContext context) {
        setTitle("Visualizador de Datos Genérico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        try {
            rows = context.getData();
            if (rows == null || rows.isEmpty()) throw new Exception("No hay datos");
            String[] headers = rows.get(0);

            JPanel controlPanel = new JPanel();
            add(controlPanel, BorderLayout.NORTH);

            JPanel chartPanel = new JPanel();
            chartPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
            JComboBox<String> modeCombo = new JComboBox<>(new String[]{"1 variable", "2 variables"});
            JComboBox<ComboColumnItem> etiquetasCombo = new JComboBox<>(new DefaultComboBoxModel<>());
            JComboBox<ComboColumnItem> datosXCombo = new JComboBox<>(new DefaultComboBoxModel<>());
            datosYCombo = new JComboBox<>(new DefaultComboBoxModel<>());
            JLabel datosYLabel = new JLabel("Datos Y:");
            JComboBox<String> chartTypeCombo = new JComboBox<>();
            JButton generarGraficaBtn = new JButton("Generar Gráfica");
            controlPanel.add(new JLabel("Etiquetas:"));
            controlPanel.add(etiquetasCombo);
            controlPanel.add(new JLabel("Datos X:"));
            controlPanel.add(datosXCombo);
            controlPanel.add(datosYLabel);
            controlPanel.add(datosYCombo);

            controlPanel.add(new JLabel("Modo:"));
            controlPanel.add(modeCombo);
            controlPanel.add(new JLabel("Tipo de gráfica:"));
            controlPanel.add(chartTypeCombo);

            controlPanel.add(generarGraficaBtn);

            // Asociar funcionalidad al combo de modo (repoblado y visibilidad)
            modeCombo.addActionListener(e -> {
                boolean isTwoVars = modeCombo.getSelectedIndex() == 1;
                chartTypeCombo.removeAllItems();
                if (isTwoVars) {
                    chartTypeCombo.addItem("Dispersión");
                } else {
                    chartTypeCombo.addItem("Barras");
                    chartTypeCombo.addItem("Tarta");
                }
                etiquetasCombo.setVisible(true);
                datosXCombo.setVisible(true);
                datosYCombo.setVisible(isTwoVars);
                datosYLabel.setVisible(isTwoVars);

                // Repoblar combos según el modo
                etiquetasCombo.removeAllItems();
                datosXCombo.removeAllItems();
                datosYCombo.removeAllItems();
                for (int col = 0; col < headers.length; col++) {
                    ColumnType tipo = columnInfos.get(col).getType();
                    String nombre = columnInfos.get(col).getName() + (tipo == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)");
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

            generarGraficaBtn.addActionListener(e -> {
                String tipo = (String) chartTypeCombo.getSelectedItem();
                if ("Dispersión".equals(tipo)) {
                    DataVisualizationStrategy strategy = new ScatterPlotStrategy();
                    ComboColumnItem selectedEtiquetas = (ComboColumnItem) etiquetasCombo.getSelectedItem();
                    ComboColumnItem selectedDatosX = (ComboColumnItem) datosXCombo.getSelectedItem();
                    ComboColumnItem selectedDatosY = (ComboColumnItem) datosYCombo.getSelectedItem();
                    if (selectedEtiquetas != null && selectedDatosX != null && selectedDatosY != null) {
                        int etiquetasCol = selectedEtiquetas.index;
                        int datosXCol = selectedDatosX.index;
                        int datosYCol = selectedDatosY.index;
                        showChartWindow(strategy, headers, etiquetasCol, datosXCol, datosYCol);
                    } else {
                        JOptionPane.showMessageDialog(this, "Selecciona correctamente las columnas para la gráfica.");
                    }
                } else if ("Tarta".equals(tipo)) {
                    DataVisualizationStrategy strategy = new PieChartStrategy();
                    ComboColumnItem selectedEtiquetas = (ComboColumnItem) etiquetasCombo.getSelectedItem();
                    ComboColumnItem selectedDatosX = (ComboColumnItem) datosXCombo.getSelectedItem();
                    if (selectedEtiquetas != null && selectedDatosX != null) {
                        int etiquetasCol = selectedEtiquetas.index;
                        int datosCol = selectedDatosX.index;
                        showChartWindow(strategy, headers, etiquetasCol, datosCol, -1);
                    } else {
                        JOptionPane.showMessageDialog(this, "Selecciona correctamente las columnas para la gráfica.");
                    }
                } else if ("Barras".equals(tipo)) {
                    DataVisualizationStrategy strategy = new BarChartStrategy();
                    ComboColumnItem selectedEtiquetas = (ComboColumnItem) etiquetasCombo.getSelectedItem();
                    ComboColumnItem selectedDatosX = (ComboColumnItem) datosXCombo.getSelectedItem();
                    if (selectedEtiquetas != null && selectedDatosX != null) {
                        int etiquetasCol = selectedEtiquetas.index;
                        int datosCol = selectedDatosX.index;
                        showChartWindow(strategy, headers, etiquetasCol, datosCol, -1);
                    } else {
                        JOptionPane.showMessageDialog(this, "Selecciona correctamente las columnas para la gráfica.");
                    }
                }
            });
            add(chartPanel, BorderLayout.SOUTH);

            // Detectar tipo de columnas y poblar columnInfos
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

            String[] headersConTipo = new String[columnInfos.size()];
            for (int i = 0; i < columnInfos.size(); i++) {
                ColumnType tipo = columnInfos.get(i).getType();
                String sufijo = tipo == ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)";
                headersConTipo[i] = columnInfos.get(i).getName() + sufijo;
            }

            JComboBox<String> columnSelector = new JComboBox<>(headers);
            columnSelector.removeAllItems();
            for (int col = 0; col < numCols; col++) {
                ColumnType tipo = columnInfos.get(col).getType();
                if (tipo == ColumnType.CUANTITATIVA || tipo == ColumnType.CUALITATIVA) {
                    columnSelector.addItem(headersConTipo[col]);
                }
            }
            columnSelector.addActionListener(e -> updateTableWithColumn(columnSelector.getSelectedIndex()));

            if (columnSelector.getItemCount() > 0) {
                columnSelector.setSelectedIndex(0);
                updateTableWithColumn(columnSelector.getSelectedIndex());
            }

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

            // Inicializar opciones por defecto
            modeCombo.setSelectedIndex(0);
            // Asegurar estado inicial de 1 variable: ocultar datosY y poblar tipos de gráfico correspondientes
            datosYCombo.setVisible(false);
            datosYLabel.setVisible(false);
            etiquetasCombo.setVisible(true);
            datosXCombo.setVisible(true);
            chartTypeCombo.removeAllItems();
            chartTypeCombo.addItem("Barras");
            chartTypeCombo.addItem("Tarta");
            // Forzar la ejecución del ActionListener de modeCombo para repoblar los combos correctamente
            if (modeCombo.getActionListeners().length > 0) {
                modeCombo.getActionListeners()[0].actionPerformed(new ActionEvent(modeCombo, ActionEvent.ACTION_PERFORMED, ""));
            }

            updateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable() {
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

    private void updateTableWithColumn(int colIndex) {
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

    private void showChartWindow(DataVisualizationStrategy strategy, String[] headers, int etiquetasCol, int datosXCol, int datosYCol) {
        JFrame chartFrame = new JFrame("Gráfica");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.setSize(900, 600);
        chartFrame.setLocationRelativeTo(this);
        JPanel mainPanel = new JPanel(new BorderLayout());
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

        // Detectar si la visualización es una gráfica de barras (1 variable) para simplificar la UI
        boolean isBar = strategy instanceof org.example.visualization.BarChartStrategy;
        boolean isPie = strategy instanceof org.example.visualization.PieChartStrategy;

        // Selecciones por defecto (si existen elementos)
        if (etiquetasCombo.getItemCount() > 0) {
            int sel = findComboIndex(etiquetasCombo, etiquetasCol);
            if (sel >= 0 && sel < etiquetasCombo.getItemCount()) etiquetasCombo.setSelectedIndex(sel);
            else etiquetasCombo.setSelectedIndex(0);
        }
        if (datosXCombo.getItemCount() > 0) {
            int sel = findComboIndex(datosXCombo, datosXCol);
            if (sel >= 0 && sel < datosXCombo.getItemCount()) datosXCombo.setSelectedIndex(sel);
            else datosXCombo.setSelectedIndex(0);
        }
        if (datosYCombo.getItemCount() > 0) {
            int sel = findComboIndex(datosYCombo, datosYCol);
            if (sel >= 0 && sel < datosYCombo.getItemCount()) datosYCombo.setSelectedIndex(sel);
            else datosYCombo.setSelectedIndex(0);
        }

        JComboBox<Integer> entriesPerPageCombo = new JComboBox<>(new Integer[]{10, 20, 50, 100, 200});
        JLabel pageLabel = new JLabel();
        JButton prevChartPageButton = new JButton("<");
        JButton nextChartPageButton = new JButton(">");
        JComboBox<String> sortCombo = new JComboBox<>(new String[]{
            "Mayor a menor (valor)",
            "Menor a mayor (valor)",
        });
        JLabel ordenandoPorLabel = new JLabel();
        JPanel controlsPanel = new JPanel();

        // Construir controles según el tipo de gráfico
        if (isBar) {
            // Solo etiquetas (cualitativas) y valores (cuantitativos)
            controlsPanel.add(new JLabel("Etiquetas (X):"));
            controlsPanel.add(etiquetasCombo);
            controlsPanel.add(new JLabel("Valores (Y):"));
            controlsPanel.add(datosXCombo);
            // Añadir paginación y opciones mínimas también para barras y tartas según petición del usuario
            controlsPanel.add(new JLabel("Entradas por página:"));
            controlsPanel.add(entriesPerPageCombo);
            controlsPanel.add(prevChartPageButton);
            controlsPanel.add(pageLabel);
            controlsPanel.add(nextChartPageButton);
            controlsPanel.add(new JLabel("Ordenar:"));
            controlsPanel.add(sortCombo);
            controlsPanel.add(ordenandoPorLabel);
        } else {
            // UI completa para otros tipos (2 o 3 controles)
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
        }

        chartFrame.add(mainPanel);

        final int[] chartPage = {0};
        final int[] chartEntriesPerPage = {20};
        entriesPerPageCombo.setSelectedItem(20);
        sortCombo.setSelectedItem("Menor a mayor (valor)");
        entriesPerPageCombo.setSelectedItem(100);
        chartEntriesPerPage[0] = 100;
        chartPage[0] = 0;

        sortCombo.setModel(new DefaultComboBoxModel<>(new String[]{
            "Mayor a menor (valor)",
            "Menor a mayor (valor)"
        }));

        Runnable updateChart = () -> {
            java.util.List<String[]> filteredData = new java.util.ArrayList<>(rows.subList(1, rows.size()));
            int etiquetasColActual = etiquetasCombo.getSelectedItem() != null ? ((ComboColumnItem) etiquetasCombo.getSelectedItem()).index : -1;
            int datosXColActual = datosXCombo.getSelectedItem() != null ? ((ComboColumnItem) datosXCombo.getSelectedItem()).index : -1;
            int datosYColActual = datosYCombo.getSelectedItem() != null ? ((ComboColumnItem) datosYCombo.getSelectedItem()).index : -1;

            System.out.println("Valores en formato etiqueta - x - y:");
            for (String[] row : filteredData) {
                String etiqueta = etiquetasColActual >= 0 ? row[etiquetasColActual] : "";
                String x = datosXColActual >= 0 ? row[datosXColActual] : "";
                String y = datosYColActual >= 0 ? row[datosYColActual] : "";
                System.out.println(etiqueta + " - " + x + " - " + y);
            }

            int totalPages = (int) Math.ceil(filteredData.size() / (double) chartEntriesPerPage[0]);
            int start = chartPage[0] * chartEntriesPerPage[0];
            int end = Math.min(start + chartEntriesPerPage[0], filteredData.size());
            java.util.List<String[]> pageData = filteredData.subList(start, end);
            pageLabel.setText("Página " + (chartPage[0] + 1) + " de " + totalPages);
            java.util.List<String[]> chartRows = new java.util.ArrayList<>();
            chartRows.add(headers);
            chartRows.addAll(pageData);

            // Llamar a la estrategia con el orden correcto de parámetros: (etiquetasCol, datosCol)
            JPanel chartPanelSwing = null;
            try {
                if (isBar || isPie) {
                    // Seguridad: asegurarse de que hay columnas seleccionadas válidas
                    if (etiquetasColActual < 0 || datosXColActual < 0) {
                        JPanel placeholder = new JPanel(new BorderLayout());
                        placeholder.add(new JLabel("Selecciona columnas válidas: etiquetas cualitativas y valores cuantitativos."), BorderLayout.CENTER);
                        chartPanelSwing = placeholder;
                    } else {
                        chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasColActual, datosXColActual);
                    }
                } else {
                    // Para gráficas que usan 2 variables (por ejemplo dispersión) usamos la versión de 5 argumentos
                    if (etiquetasColActual < 0 || datosXColActual < 0 || datosYColActual < 0) {
                        JPanel placeholder = new JPanel(new BorderLayout());
                        placeholder.add(new JLabel("Selecciona columnas válidas para la gráfica (etiquetas y dos variables)."), BorderLayout.CENTER);
                        chartPanelSwing = placeholder;
                    } else {
                        chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasColActual, datosXColActual, datosYColActual);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            mainPanel.removeAll();
            if (chartPanelSwing != null) {
                mainPanel.add(chartPanelSwing, BorderLayout.CENTER);
            } else {
                JOptionPane.showMessageDialog(this, "Error: No se pudo generar la gráfica.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            mainPanel.add(topPanel, BorderLayout.NORTH);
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
            Integer sel = (Integer) entriesPerPageCombo.getSelectedItem();
            chartEntriesPerPage[0] = sel != null ? sel : chartEntriesPerPage[0];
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

            java.util.List<String[]> filteredData = new java.util.ArrayList<>(rows.subList(1, rows.size()));
            System.out.println("Valores proyectados en la gráfica de dispersión:");
            for (String[] r : filteredData) {
                System.out.println(java.util.Arrays.toString(r));
            }

            System.out.println("Tooltips en la gráfica de dispersión:");
            for (String[] r : filteredData) {
                String tooltip = r[etiquetasCombo.getSelectedIndex() >= 0 ? etiquetasCombo.getSelectedIndex() : 0];
                System.out.println((tooltip != null ? tooltip : "(sin tooltip)"));
            }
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

    static class ColumnTypeCellRenderer extends DefaultTableCellRenderer {
        private final java.util.List<ColumnInfo> columnInfos;
        public ColumnTypeCellRenderer(java.util.List<ColumnInfo> columnInfos) {
            this.columnInfos = columnInfos;
        }
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    static class ComboColumnItem {
        public final String name;
        public final int index;
        public ComboColumnItem(String name, int index) {
            this.name = name;
            this.index = index;
        }
        @Override
        public String toString() { return name; }
    }

    private int findComboIndex(JComboBox<ComboColumnItem> combo, int colIndex) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).index == colIndex) return i;
        }
        return 0;
    }
}
