package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.XYItemEntity;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.JPanel;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.axis.ValueAxis;
import java.util.ArrayList;
import java.util.List;

public class ScatterPlotStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        // Por compatibilidad: asumir que Y está en datosCol+1
        return createScatterPanel(data, headers, etiquetasCol, datosCol, datosCol + 1, false);
    }

    // Nuevo método para opciones avanzadas (regresión opcional)
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, boolean showRegression) {
        return createScatterPanel(data, headers, etiquetasCol, datosCol, datosCol + 1, showRegression);
    }

    // Versión con columna Y específica (usada por la UI cuando se seleccionan X e Y explícitamente)
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol) {
        // Imprimir los datos procesados en formato "etiqueta - x - y"
        List<String> processedData = getProcessedData(data, etiquetasCol, datosCol, datosYCol);
        System.out.println("Datos procesados (etiqueta - x - y):");
        processedData.forEach(System.out::println);

        return createScatterPanel(data, headers, etiquetasCol, datosCol, datosYCol, false);
    }

    // Helper que construye el scatter plot usando columnas X e Y arbitrarias
    private JPanel createScatterPanel(List<String[]> data, String[] headers, int etiquetasCol, int xCol, int yCol, boolean showRegression) {
        // No auto-sort y permitir duplicados: preservar orden de inserción para que itemIdx coincida con las listas auxiliares
        XYSeries series = new XYSeries("Datos", false, true);
        XYSeriesCollection dataset = new XYSeriesCollection();
        java.util.List<Double> xVals = new java.util.ArrayList<>();
        java.util.List<Double> yVals = new java.util.ArrayList<>();
        java.util.List<String> etiquetas = new java.util.ArrayList<>();
        java.util.Map<String, String> pointLabelMap = new java.util.HashMap<>();
        java.util.Map<Integer, String> itemLabelMap = new java.util.HashMap<>();

        if (data == null || data.size() <= 1) {
            JPanel placeholder = new JPanel();
            placeholder.add(new javax.swing.JLabel("No hay datos para mostrar"));
            return placeholder;
        }

        for (int i = 1; i < data.size(); i++) {
            try {
                String[] row = data.get(i);
                if (xCol >= row.length || yCol >= row.length || etiquetasCol >= row.length) continue;
                String etiqueta = row[etiquetasCol];
                String xStr = row[xCol];
                String yStr = row[yCol];
                double x = Double.parseDouble(xStr.replace(",", "."));
                double y = Double.parseDouble(yStr.replace(",", "."));
                series.add(x, y);
                xVals.add(x);
                yVals.add(y);
                String labelVal = etiqueta != null ? etiqueta : "";
                etiquetas.add(labelVal);
                int addedIndex = series.getItemCount() - 1;
                itemLabelMap.put(addedIndex, labelVal);
                String key = String.format(java.util.Locale.ROOT, "%.6f|%.6f", x, y);
                // Si hay colisiones de clave (mismo par x,y), preservamos la primera etiqueta
                pointLabelMap.putIfAbsent(key, labelVal);
            } catch (Exception ignored) {
                // Ignorar filas con parseo inválido
            }
        }

        dataset.addSeries(series);

        // Depuración: mostrar recuento de items y una muestra de los primeros elementos para comprobar mapeo
        System.out.println("[DEBUG] Series itemCount=" + series.getItemCount() + ", xVals=" + xVals.size() + ", yVals=" + yVals.size() + ", etiquetas=" + etiquetas.size());
        int sample = Math.min(10, series.getItemCount());
        for (int i = 0; i < sample; i++) {
            Number sx = series.getX(i);
            Number sy = series.getY(i);
            String lab = i < etiquetas.size() ? etiquetas.get(i) : "(no label)";
            System.out.println("[DEBUG] series[" + i + "] -> x=" + sx + ", y=" + sy + ", label='" + lab + "'");
            String mapKey = String.format(java.util.Locale.ROOT, "%.6f|%.6f", sx.doubleValue(), sy.doubleValue());
            System.out.println("[DEBUG] mapKey='" + mapKey + "' -> mappedLabel='" + pointLabelMap.get(mapKey) + "'");
            System.out.println("[DEBUG] itemLabelMap[" + i + "] -> '" + itemLabelMap.get(i) + "'");
        }

        JFreeChart chart = ChartFactory.createScatterPlot(
            "Gráfico de dispersión",
            (xCol >= 0 && xCol < headers.length) ? headers[xCol] : "X",
            (yCol >= 0 && yCol < headers.length) ? headers[yCol] : "Y",
            dataset
        );

        if (showRegression && !xVals.isEmpty() && !yVals.isEmpty()) {
            double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
            int n = xVals.size();
            for (int i = 0; i < n; i++) {
                double x = xVals.get(i);
                double y = yVals.get(i);
                sumX += x;
                sumY += y;
                sumXY += x * y;
                sumX2 += x * x;
            }
            double denom = (n * sumX2 - sumX * sumX);
            if (denom != 0) {
                double slope = (n * sumXY - sumX * sumY) / denom;
                double intercept = (sumY - slope * sumX) / n;
                XYSeries regressionLine = new XYSeries("Línea de regresión");
                double minX = xVals.stream().min(Double::compare).orElse(0.0);
                double maxX = xVals.stream().max(Double::compare).orElse(0.0);
                regressionLine.add(minX, slope * minX + intercept);
                regressionLine.add(maxX, slope * maxX + intercept);
                dataset.addSeries(regressionLine);
            }
        }

        ChartPanel chartPanel = new ChartPanel(chart) {
             @Override
             public String getToolTipText(MouseEvent e) {
                 ChartEntity entity = getEntityForPoint(e.getX(), e.getY());
                 if (entity instanceof XYItemEntity) {
                     XYItemEntity item = (XYItemEntity) entity;
                     int sIdx = item.getSeriesIndex();
                     int itIdx = item.getItem();
                     try {
                         Number dx = item.getDataset().getX(sIdx, itIdx);
                         Number dy = item.getDataset().getY(sIdx, itIdx);
                         String key = String.format(java.util.Locale.ROOT, "%.6f|%.6f", dx.doubleValue(), dy.doubleValue());
                         String mapped = pointLabelMap.get(key);
                         String indexLabel = itemLabelMap.get(itIdx);
                         String labelToShow = mapped != null ? mapped : (indexLabel != null ? indexLabel : (itIdx >= 0 && itIdx < etiquetas.size() ? etiquetas.get(itIdx) : ""));
                         String tx = String.format("%.3f", dx.doubleValue());
                         String ty = String.format("%.3f", dy.doubleValue());
                         System.out.println("[DEBUG] getToolTipText entity -> sIdx=" + sIdx + ", itIdx=" + itIdx + ", key='" + key + "', mapped='" + mapped + "', indexLabel='" + indexLabel + "'");
                         return (labelToShow == null || labelToShow.isEmpty() ? "(sin etiqueta)" : labelToShow) + " - X: " + tx + " - Y: " + ty;
                     } catch (Exception ex) {
                         System.out.println("[DEBUG] getToolTipText error: " + ex.getMessage());
                         return null;
                     }
                 }
                 return null;
             }
         };
         // Habilitar ToolTipManager para que consulte getToolTipText
         chartPanel.setToolTipText("");

        // Añadir listener que haga fallback por búsqueda del punto más cercano si la entidad no da resultado
        chartPanel.addChartMouseListener(new ChartMouseListener() {
            @Override
            public void chartMouseClicked(ChartMouseEvent event) { }

            @Override
            public void chartMouseMoved(ChartMouseEvent event) {
                ChartEntity entity = event.getEntity();
                String tip = null;
                if (entity instanceof XYItemEntity) {
                    // Ya manejado por getToolTipText pero calculamos de nuevo para robustez
                    XYItemEntity item = (XYItemEntity) entity;
                    int sIdx = item.getSeriesIndex();
                    int itIdx = item.getItem();
                    try {
                        Number dx = item.getDataset().getX(sIdx, itIdx);
                        Number dy = item.getDataset().getY(sIdx, itIdx);
                        String key = String.format(java.util.Locale.ROOT, "%.6f|%.6f", dx.doubleValue(), dy.doubleValue());
                        String mapped = pointLabelMap.get(key);
                        String indexLabel = itemLabelMap.get(itIdx);
                        String labelToShow = mapped != null ? mapped : (indexLabel != null ? indexLabel : (itIdx >= 0 && itIdx < etiquetas.size() ? etiquetas.get(itIdx) : ""));
                        String tx = String.format("%.3f", dx.doubleValue());
                        String ty = String.format("%.3f", dy.doubleValue());
                        tip = (labelToShow == null || labelToShow.isEmpty() ? "(sin etiqueta)" : labelToShow) + " - X: " + tx + " - Y: " + ty;
                    } catch (Exception ignored) {}
                }
                if (tip == null) {
                    // Fallback: buscar punto más cercano en datos convirtiendo coordenadas
                    try {
                        Point2D pt = chartPanel.translateScreenToJava2D(event.getTrigger().getPoint());
                        XYPlot plot = (XYPlot) ((JFreeChart)chartPanel.getChart()).getPlot();
                        PlotRenderingInfo info = chartPanel.getChartRenderingInfo().getPlotInfo();
                        ValueAxis domain = plot.getDomainAxis();
                        ValueAxis range = plot.getRangeAxis();
                        double mouseX = domain.java2DToValue(pt.getX(), info.getDataArea(), plot.getDomainAxisEdge());
                        double mouseY = range.java2DToValue(pt.getY(), info.getDataArea(), plot.getRangeAxisEdge());
                        // Convertir umbral de 8 píxeles a unidades de datos aproximadas
                        double thresholdPx = 8;
                        // calcular distancia en datos transformando puntos a valores de datos para desplazamiento en x
                        double minDist2 = Double.MAX_VALUE;
                        int minIndex = -1;
                        for (int i = 0; i < xVals.size(); i++) {
                            double dx = xVals.get(i) - mouseX;
                            double dy = yVals.get(i) - mouseY;
                            double dist2 = dx*dx + dy*dy;
                            if (dist2 < minDist2) {
                                minDist2 = dist2;
                                minIndex = i;
                            }
                        }
                        if (minIndex >= 0) {
                            // convertir thresholdPx a unidades de datos aproximadas usando axis scale
                            // obtenemos un delta en datos correspondiente a thresholdPx en píxeles en X
                            Point2D p0 = chartPanel.translateScreenToJava2D(event.getTrigger().getPoint());
                            Point2D p1 = new Point2D.Double(p0.getX() + thresholdPx, p0.getY());
                            double v0 = domain.java2DToValue(p0.getX(), info.getDataArea(), plot.getDomainAxisEdge());
                            double v1 = domain.java2DToValue(p1.getX(), info.getDataArea(), plot.getDomainAxisEdge());
                            double dxUnit = Math.abs(v1 - v0);
                            double thresholdData2 = dxUnit*dxUnit * 4; // cuadrado, multiplicado para tolerancia
                            if (minDist2 <= thresholdData2) {
                                String label = itemLabelMap.get(minIndex);
                                if (label == null || label.isEmpty()) label = pointLabelMap.get(String.format(java.util.Locale.ROOT, "%.6f|%.6f", xVals.get(minIndex), yVals.get(minIndex)));
                                tip = (label == null || label.isEmpty() ? "(sin etiqueta)" : label) + " - X: " + String.format("%.3f", xVals.get(minIndex)) + " - Y: " + String.format("%.3f", yVals.get(minIndex));
                            }
                        }
                    } catch (Exception ignored) {}
                }
                chartPanel.setToolTipText(tip);
            }
        });
        return chartPanel;
     }

     // Implementar el método getProcessedData para devolver los datos en formato "etiqueta - x - y"
    @Override
    public List<String> getProcessedData(List<String[]> data, int etiquetasCol, int datosCol, int datosYCol) {
        List<String> processedData = new ArrayList<>();
        for (int i = 1; i < data.size(); i++) {
            String etiqueta = (etiquetasCol >= 0 && etiquetasCol < data.get(i).length) ? data.get(i)[etiquetasCol] : "";
            String xStr = (datosCol >= 0 && datosCol < data.get(i).length) ? data.get(i)[datosCol] : "";
            String yStr = (datosYCol >= 0 && datosYCol < data.get(i).length) ? data.get(i)[datosYCol] : "N/A";
            processedData.add(etiqueta + " - " + xStr + " - " + yStr);
        }
        return processedData;
    }
}
