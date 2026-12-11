package svmichi.controladores;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import svmichi.logica.ServicioReportes;
import svmichi.model.CategoriaVentasDto;
import svmichi.model.ProductoTopDto;
import svmichi.model.Usuario;
import svmichi.ui.PanelReportesUI;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Controlador para el módulo de Business Intelligence y Reportes.
 * Gestiona la generación dinámica de gráficos estadísticos, la validación de 
 * rangos de fechas y la exportación de archivos Excel (XLSX).
 */
public class ControladorReportes {

    private final PanelReportesUI vista;
    private final ServicioReportes servicio;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Inicializa el controlador de reportes vinculándolo con la vista y el servicio.
     * 
     * @param vista El panel de interfaz que contiene los controles y contenedores de gráficos.
     * @param usuario El administrador responsable de la consulta.
     */
    public ControladorReportes(PanelReportesUI vista, Usuario usuario) {
        this.vista = vista;
        this.servicio = new ServicioReportes();

        initEvents();
    }

    /**
     * Configura los escuchadores de eventos para los filtros y la exportación.
     */
    private void initEvents() {
        // Ejecución de filtros y renderizado de dashboard
        vista.getBtnAplicarFiltros().addActionListener(e -> ejecutarFiltros());

        // Proceso de exportación a formato Excel
        vista.getBtnExportarReporte().addActionListener(e -> ejecutarExportacion());
    }

    /**
     * Valida las fechas ingresadas y actualiza los indicadores visuales del dashboard.
     */
    private void ejecutarFiltros() {
        try {
            String strInicio = vista.getTxtFechaInicio().getText();
            String strFin = vista.getTxtFechaFin().getText();

            LocalDate fechaInicio = LocalDate.parse(strInicio, formatter);
            LocalDate fechaFin = LocalDate.parse(strFin, formatter);

            // Validación de integridad cronológica
            if (fechaInicio.isAfter(fechaFin)) {
                throw new Exception("La fecha de inicio no puede ser posterior a la fecha de fin.");
            }

            Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);
            
            if (PanelReportesUI.mostrarConfirmacionFiltros(parent, strInicio, strFin)) {
                actualizarDashboard(fechaInicio, fechaFin);
            }

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(vista, "Formato de fecha inválido. Use dd/MM/aaaa", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Orquestador para la descarga de reportes en el sistema de archivos.
     */
    private void ejecutarExportacion() {
        try {
            String strInicio = vista.getTxtFechaInicio().getText();
            String strFin = vista.getTxtFechaFin().getText();

            LocalDate inicio = LocalDate.parse(strInicio, formatter);
            LocalDate fin = LocalDate.parse(strFin, formatter);

            if (inicio.isAfter(fin)) {
                throw new Exception("La fecha de inicio no puede ser posterior a la fecha de fin.");
            }

            Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);
            
            if (PanelReportesUI.mostrarConfirmacionExportar(parent, strInicio, strFin)) {
                
                String userHome = System.getProperty("user.home");
                JFileChooser fileChooser = new JFileChooser(userHome + "/Downloads");
                fileChooser.setDialogTitle("Guardar Reporte en Excel");
                
                String nombreSugerido = "Reporte_SV_Michi_" + strInicio.replace("/", "-") + "_al_" + strFin.replace("/", "-") + ".xlsx";
                fileChooser.setSelectedFile(new File(nombreSugerido));

                if (fileChooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
                    File archivoSeleccionado = fileChooser.getSelectedFile();
                    String ruta = archivoSeleccionado.getAbsolutePath();
                    
                    if (!ruta.toLowerCase().endsWith(".xlsx")) {
                        ruta += ".xlsx";
                    }

                    double ganancias = servicio.obtenerGananciasTotales(inicio, fin);
                    List<ProductoTopDto> prod = servicio.obtenerDatosGraficoBarras(inicio, fin);
                    List<CategoriaVentasDto> cat = servicio.obtenerDatosGraficoPastel(inicio, fin);

                    servicio.generarExcel(ganancias, prod, cat, ruta, inicio, fin);
                    
                    JOptionPane.showMessageDialog(vista, "¡Éxito! El reporte se guardó correctamente en:\n" + ruta, "Reporte Generado", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (NoClassDefFoundError ex) {
            JOptionPane.showMessageDialog(vista, 
                "Error de sistema: Falta una librería crítica (Apache Commons IO o POI).\n" +
                "Verifique la configuración del proyecto.", 
                "Librería Faltante", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Refresca los componentes visuales del panel con datos actualizados.
     */
    private void actualizarDashboard(LocalDate inicio, LocalDate fin) throws Exception {
        double ganancias = servicio.obtenerGananciasTotales(inicio, fin);
        vista.getLblGananciasTotales().setText(String.format("$%.2f", ganancias));

        List<ProductoTopDto> datosBarras = servicio.obtenerDatosGraficoBarras(inicio, fin);
        generarGraficoBarras(datosBarras);

        List<CategoriaVentasDto> datosPastel = servicio.obtenerDatosGraficoPastel(inicio, fin);
        generarGraficoPastel(datosPastel);

        vista.revalidate();
        vista.repaint();
    }

    /**
     * Construye y renderiza el gráfico de barras de productos más vendidos.
     */
    private void generarGraficoBarras(List<ProductoTopDto> datos) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (ProductoTopDto p : datos) {
            dataset.addValue(p.getCantidadVendida(), "Unidades", p.getNombreProducto());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                null, "Producto", "Cantidad",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        chart.setBackgroundPaint(Color.WHITE);
        BarRenderer renderer = (BarRenderer) chart.getCategoryPlot().getRenderer();
        renderer.setSeriesPaint(0, PanelReportesUI.COLOR_PRIMARIO); // Azul SV-Michi
        chart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
        chart.getCategoryPlot().setRangeGridlinePaint(PanelReportesUI.COLOR_ACENTO);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);
        
        vista.getPnlGraficoBarras().removeAll();
        vista.getPnlGraficoBarras().add(chartPanel, BorderLayout.CENTER);
    }

    /**
     * Construye y renderiza el gráfico circular de ventas por categoría.
     */
    private void generarGraficoPastel(List<CategoriaVentasDto> datos) {
        if (datos == null || datos.isEmpty()) {
            vista.getPnlGraficoPastel().removeAll();
            JLabel lblSinDatos = new JLabel("No hay movimientos registrados en este periodo", SwingConstants.CENTER);
            lblSinDatos.setFont(PanelReportesUI.FONT_TEXTO);
            vista.getPnlGraficoPastel().add(lblSinDatos);
            return;
        }

        DefaultPieDataset dataset = new DefaultPieDataset();
        for (CategoriaVentasDto c : datos) {
            dataset.setValue(c.getNombreCategoria(), c.getTotalVendido());
        }

        JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        // Aplicación cromática corporativa
        if (dataset.getItemCount() > 0) plot.setSectionPaint(dataset.getKey(0), PanelReportesUI.COLOR_PRIMARIO);
        if (dataset.getItemCount() > 1) plot.setSectionPaint(dataset.getKey(1), PanelReportesUI.COLOR_SECUNDARIO);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);

        vista.getPnlGraficoPastel().removeAll();
        vista.getPnlGraficoPastel().add(chartPanel, BorderLayout.CENTER);
    }
}