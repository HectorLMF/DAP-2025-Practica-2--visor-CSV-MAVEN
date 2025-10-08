package org.example.ui;

import org.example.context.DataContext;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.TableModel;
import javax.swing.table.JTableHeader;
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

public class DataViewer extends JFrame {
    private JTable table;
    private DataContext context;
    private int currentPage = 0;
    private int rowsPerPage = 20;
    private List<String[]> rows;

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
            JComboBox<String> etiquetasCombo = new JComboBox<>(headers);
            JComboBox<String> datosCombo = new JComboBox<>(headers);
            JComboBox<String> var2Combo = new JComboBox<>(headers);
            JComboBox<String> chartTypeCombo = new JComboBox<>();
            JButton generateChartButton = new JButton("Generar gráfica");
            chartPanel.add(new JLabel("Modo:"));
            chartPanel.add(modeCombo);
            chartPanel.add(new JLabel("Etiquetas:"));
            chartPanel.add(etiquetasCombo);
            chartPanel.add(new JLabel("Datos:"));
            chartPanel.add(datosCombo);
            JLabel var2Label = new JLabel("2ª variable:");
            var2Label.setVisible(false);
            chartPanel.add(var2Label);
            chartPanel.add(var2Combo);
            chartPanel.add(new JLabel("Tipo de gráfica:"));
            chartPanel.add(chartTypeCombo);
            chartPanel.add(generateChartButton);
            add(chartPanel, BorderLayout.SOUTH);

            // Detectar tipo de columnas (ya implementado)
            int numCols = headers.length;
            boolean[] isCualitativa = new boolean[numCols];
            boolean[] isCuantitativa = new boolean[numCols];
            boolean[] isBoolean = new boolean[numCols];
            boolean[] isLista = new boolean[numCols];
            for (int col = 0; col < numCols; col++) {
                int cualitativos = 0, cuantitativos = 0, booleanos = 0, listas = 0;
                for (int row = 1; row < rows.size(); row++) {
                    String val = rows.get(row)[col];
                    if (isNumeric(val)) cuantitativos++;
                    else if (isBoolean(val)) booleanos++;
                    else if (val.startsWith("[") && val.endsWith("]")) listas++;
                    else cualitativos++;
                }
                int total = rows.size()-1;
                isCualitativa[col] = cualitativos > total/2;
                isCuantitativa[col] = cuantitativos > total/2;
                isBoolean[col] = booleanos > total/2;
                isLista[col] = listas > total/2;
            }
            // Poblar columnSelector solo con columnas válidas
            columnSelector.removeAllItems();
            for (int col = 0; col < numCols; col++) {
                if (isCualitativa[col] || isCuantitativa[col] || isBoolean[col] || isLista[col]) {
                    columnSelector.addItem(headers[col]);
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
            // ...resto de inicialización...
            // Detectar tipo de columnas
            int numCols = headers.length;
            boolean[] isCualitativa = new boolean[numCols];
            boolean[] isCuantitativa = new boolean[numCols];
            boolean[] isBoolean = new boolean[numCols];
            boolean[] isLista = new boolean[numCols];
            for (int col = 0; col < numCols; col++) {
                int cualitativos = 0, cuantitativos = 0, booleanos = 0, listas = 0;
                for (int row = 1; row < rows.size(); row++) {
                    String val = rows.get(row)[col];
                    if (isNumeric(val)) cuantitativos++;
                    else if (isBoolean(val)) booleanos++;
                    else if (val.startsWith("[") && val.endsWith("]")) listas++;
                    else cualitativos++;
                }
                int total = rows.size()-1;
                isCualitativa[col] = cualitativos > total/2;
                isCuantitativa[col] = cuantitativos > total/2;
                isBoolean[col] = booleanos > total/2;
                isLista[col] = listas > total/2;
            }
            // Poblar combos filtrados
            for (int col = 0; col < numCols; col++) {
                if (isCualitativa[col]) etiquetasCombo.addItem(headers[col]);
                if (isCuantitativa[col] || isBoolean[col] || isLista[col]) datosCombo.addItem(headers[col]);
            }

            modeCombo.addActionListener(e -> {
                boolean isTwoVars = modeCombo.getSelectedIndex() == 1;
                var2Combo.setVisible(isTwoVars);
                var2Label.setVisible(isTwoVars);
                if (!isTwoVars) {
                    chartTypeCombo.removeAllItems();
                    chartTypeCombo.addItem("Barras");
                    chartTypeCombo.addItem("Tarta");
                } else {
                    chartTypeCombo.removeAllItems();
                    chartTypeCombo.addItem("Dispersión");
                    chartTypeCombo.addItem("Barras agrupadas");
                }
                chartPanel.revalidate();
                chartPanel.repaint();
            });
            chartTypeCombo.addItem("Barras");
            chartTypeCombo.addItem("Tarta");

            generateChartButton.addActionListener(e -> {
                String tipo = (String) chartTypeCombo.getSelectedItem();
                String modo = (String) modeCombo.getSelectedItem();
                int etiquetasCol = etiquetasCombo.getSelectedIndex();
                int datosCol = datosCombo.getSelectedIndex();
                DataVisualizationStrategy strategy = null;
                if (modo.equals("1 variable")) {
                    if (tipo.equals("Barras")) {
                        strategy = new BarChartStrategy();
                    } else if (tipo.equals("Tarta")) {
                        strategy = new PieChartStrategy();
                    }
                }
                if (strategy != null) {
                    showChartWindow(strategy, headers, etiquetasCol, datosCol);
                } else {
                    JOptionPane.showMessageDialog(this, "Funcionalidad gráfica solo implementada para barras y tarta de 1 variable con etiquetas y datos.");
                }
            });

            updateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable() {
        String[] headers = rows.get(0);
        DefaultTableModel model = new DefaultTableModel(headers, 0);
        int start = currentPage * rowsPerPage + 1;
        int end = Math.min(start + rowsPerPage, rows.size());
        for (int i = start; i < end; i++) {
            model.addRow(rows.get(i));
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

    // Nueva función para mostrar solo una columna en la tabla
    private void updateTableWithColumn(int colIndex) {
        String[] headers = rows.get(0);
        DefaultTableModel model = new DefaultTableModel(new String[]{headers[colIndex]}, 0);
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
    try {
        return Double.parseDouble(value.replace(",", "."));
    } catch (Exception e) {
        return 0.0;
    }
}

    private void showChartWindow(DataVisualizationStrategy strategy, String[] headers, int etiquetasCol, int datosCol) {
        JFrame chartFrame = new JFrame("Gráfica");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.setSize(900, 600);
        chartFrame.setLocationRelativeTo(this);
        JPanel mainPanel = new JPanel(new BorderLayout());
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
        JPanel controlsPanel = new JPanel();
        controlsPanel.add(new JLabel("Entradas por página:"));
        controlsPanel.add(entriesPerPageCombo);
        controlsPanel.add(prevChartPageButton);
        controlsPanel.add(pageLabel);
        controlsPanel.add(nextChartPageButton);
        controlsPanel.add(new JLabel("Ordenar:"));
        controlsPanel.add(sortCombo);
        mainPanel.add(controlsPanel, BorderLayout.SOUTH);
        chartFrame.add(mainPanel);
        // Estado de paginación y ordenación
        final int[] chartPage = {0};
        final int[] chartEntriesPerPage = {20};
        entriesPerPageCombo.setSelectedItem(20);
        // Función para actualizar la gráfica
        Runnable updateChart = () -> {
            java.util.List<String[]> data = rows.subList(1, rows.size());
            java.util.List<String[]> sortedData = new java.util.ArrayList<>(data);
            String sortType = (String) sortCombo.getSelectedItem();
            if (sortType.equals("Mayor a menor (valor)")) {
                sortedData.sort((a, b) -> Double.compare(parseDoubleSafe(b[datosCol]), parseDoubleSafe(a[datosCol])));
            } else if (sortType.equals("Menor a mayor (valor)")) {
                sortedData.sort((a, b) -> Double.compare(parseDoubleSafe(a[datosCol]), parseDoubleSafe(b[datosCol])));
            } else if (sortType.equals("Alfabético ascendente (etiqueta)")) {
                sortedData.sort((a, b) -> a[etiquetasCol].compareToIgnoreCase(b[etiquetasCol]));
            } else if (sortType.equals("Alfabético descendente (etiqueta)")) {
                sortedData.sort((a, b) -> b[etiquetasCol].compareToIgnoreCase(a[etiquetasCol]));
            }
            int totalPages = (int) Math.ceil(sortedData.size() / (double) chartEntriesPerPage[0]);
            int start = chartPage[0] * chartEntriesPerPage[0];
            int end = Math.min(start + chartEntriesPerPage[0], sortedData.size());
            java.util.List<String[]> pageData = sortedData.subList(start, end);
            pageLabel.setText("Página " + (chartPage[0] + 1) + " de " + totalPages);
            java.util.List<String[]> chartRows = new java.util.ArrayList<>();
            chartRows.add(headers);
            chartRows.addAll(pageData);
            JPanel chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasCol, datosCol);
            mainPanel.removeAll();
            mainPanel.add(chartPanelSwing, BorderLayout.CENTER);
            mainPanel.add(controlsPanel, BorderLayout.SOUTH);
            mainPanel.revalidate();
            mainPanel.repaint();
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
        });
        updateChart.run();
        chartFrame.setVisible(true);
    }

    // Métodos auxiliares
    private boolean isNumeric(String str) {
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
}
