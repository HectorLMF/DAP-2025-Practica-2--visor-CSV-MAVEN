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
import org.example.util.Utils;
import org.example.util.Paginator;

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
                        if (Utils.isNumeric(val)) cuantitativos++;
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
        // Delegar la ventana de la gráfica a ChartWindow (refactor)
        new ChartWindow(this, strategy, rows, headers, columnInfos, etiquetasCol, datosXCol, datosYCol);
    }

    // Métodos auxiliares
    static class ColumnTypeCellRenderer extends DefaultTableCellRenderer {
        private final java.util.List<ColumnInfo> columnInfos;
        public ColumnTypeCellRenderer(java.util.List<ColumnInfo> columnInfos) {
            this.columnInfos = columnInfos;
        }
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            // Usar columnInfos para añadir un tooltip descriptivo a las celdas
            if (columnInfos != null && column >= 0 && column < columnInfos.size()) {
                String colName = columnInfos.get(column).getName();
                if (c instanceof JComponent) ((JComponent)c).setToolTipText(colName);
            }
            return c;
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
