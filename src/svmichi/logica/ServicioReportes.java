package svmichi.logica;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import svmichi.dao.ReportesDAO;
import svmichi.model.CategoriaVentasDto;
import svmichi.model.ProductoTopDto;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servicio de Lógica de Negocio para la generación de informes y estadísticas.
 * Coordina la obtención de datos desde la persistencia y su exportación a formatos
 * externos (Excel), aplicando validaciones de rangos cronológicos.
 */
public class ServicioReportes {
    
    private final ReportesDAO reportesDAO;

    /**
     * Inicializa el servicio vinculándolo con su respectivo objeto de acceso a datos.
     */
    public ServicioReportes() {
        this.reportesDAO = new ReportesDAO();
    }

    /**
     * Recupera el total de ingresos brutos en un periodo definido.
     * 
     * @param inicio Fecha de apertura del reporte.
     * @param fin Fecha de cierre del reporte.
     * @return double Utilidad neta calculada.
     * @throws Exception Si ocurre un error en la consulta SQL.
     */
    public double obtenerGananciasTotales(LocalDate inicio, LocalDate fin) throws Exception {
        return reportesDAO.obtenerGananciasTotalesPorPeriodo(inicio, fin);
    }

    /**
     * Obtiene los datos necesarios para renderizar el gráfico de barras del top de ventas.
     * 
     * @param inicio Fecha inicial.
     * @param fin Fecha final.
     * @return List de ProductoTopDto con los datos estadísticos.
     */
    public List<ProductoTopDto> obtenerDatosGraficoBarras(LocalDate inicio, LocalDate fin) throws Exception {
        return reportesDAO.obtenerTop5ProductosMasVendidos(inicio, fin);
    }

    /**
     * Obtiene la distribución de ventas por categoría para el gráfico de pastel.
     * 
     * @param inicio Fecha inicial.
     * @param fin Fecha final.
     * @return List de CategoriaVentasDto con los totales recaudados por rubro.
     */
    public List<CategoriaVentasDto> obtenerDatosGraficoPastel(LocalDate inicio, LocalDate fin) throws Exception {
        return reportesDAO.obtenerVentasTotalesPorCategoria(inicio, fin);
    }

    /**
     * Genera un archivo físico en formato Excel (.xlsx) con los datos del reporte.
     * Organiza la información en tres hojas: Resumen, Top Productos y Categorías.
     * 
     * @param ganancias Monto total de utilidad neta.
     * @param productos Lista de productos más vendidos.
     * @param categorias Lista de ventas por categoría.
     * @param ruta Dirección del sistema de archivos donde se guardará el libro.
     * @param inicio Fecha de inicio del reporte.
     * @param fin Fecha de fin del reporte.
     * @throws Exception Si hay errores en la escritura del archivo o acceso a disco.
     */
    public void generarExcel(double ganancias, List<ProductoTopDto> productos, 
                             List<CategoriaVentasDto> categorias, String ruta, 
                             LocalDate inicio, LocalDate fin) throws Exception {
        
        try (Workbook libro = new XSSFWorkbook()) {
            // CONFIGURACIÓN DE ESTILOS
            CellStyle estiloHeader = libro.createCellStyle();
            Font fuenteHeader = libro.createFont();
            fuenteHeader.setBold(true);
            estiloHeader.setFont(fuenteHeader);
            estiloHeader.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            estiloHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // HOJA 1: RESUMEN FINANCIERO
            Sheet hojaResumen = libro.createSheet("Resumen del Periodo");
            Row fTitulo = hojaResumen.createRow(0);
            Cell cTitulo = fTitulo.createCell(0);
            cTitulo.setCellValue("REPORTE DE VENTAS SV-MICHI");
            cTitulo.setCellStyle(estiloHeader);
            
            hojaResumen.createRow(1).createCell(0).setCellValue("Generado el: " + LocalDate.now());
            hojaResumen.createRow(2).createCell(0).setCellValue("Periodo: " + inicio + " al " + fin);
            
            Row fGanancia = hojaResumen.createRow(4);
            fGanancia.createCell(0).setCellValue("UTILIDAD NETA TOTAL:");
            fGanancia.createCell(1).setCellValue(ganancias);

            //HOJA 2: ESTADÍSTICAS DE PRODUCTOS
            Sheet hojaProd = libro.createSheet("Top 5 Productos");
            Row hProd = hojaProd.createRow(0);
            String[] cabecerasProd = {"Producto", "Cantidad Vendida"};
            for(int i=0; i<cabecerasProd.length; i++) {
                Cell c = hProd.createCell(i);
                c.setCellValue(cabecerasProd[i]);
                c.setCellStyle(estiloHeader);
            }

            for (int i = 0; i < productos.size(); i++) {
                Row f = hojaProd.createRow(i + 1);
                f.createCell(0).setCellValue(productos.get(i).getNombreProducto());
                f.createCell(1).setCellValue(productos.get(i).getCantidadVendida());
            }
            hojaProd.autoSizeColumn(0);

            //HOJA 3: DISTRIBUCIÓN POR CATEGORÍA ---
            Sheet hojaCat = libro.createSheet("Ventas por Categoría");
            Row hCat = hojaCat.createRow(0);
            String[] cabecerasCat = {"Categoría", "Total Recaudado ($)"};
            for(int i=0; i<cabecerasCat.length; i++) {
                Cell c = hCat.createCell(i);
                c.setCellValue(cabecerasCat[i]);
                c.setCellStyle(estiloHeader);
            }

            for (int i = 0; i < categorias.size(); i++) {
                Row f = hojaCat.createRow(i + 1);
                f.createCell(0).setCellValue(categorias.get(i).getNombreCategoria());
                f.createCell(1).setCellValue(categorias.get(i).getTotalVendido());
            }
            hojaCat.autoSizeColumn(0);

            // Persistencia del archivo en el medio de almacenamiento
            try (FileOutputStream out = new FileOutputStream(ruta)) {
                libro.write(out);
            }
        } catch (IOException e) {
            throw new Exception("Error al escribir el archivo Excel: " + e.getMessage());
        }
    }

    /**
     * Valida la integridad del rango de fechas seleccionado por el usuario.
     * Previene consultas futuras o rangos invertidos que comprometan la lógica del reporte.
     * 
     * @param inicio Fecha inicial del filtro.
     * @param fin Fecha final del filtro.
     * @throws Exception Si las fechas son nulas, futuras o cronológicamente incorrectas.
     */
    public void validarRangoFechas(LocalDate inicio, LocalDate fin) throws Exception {
        if (inicio == null || fin == null) throw new Exception("Ambas fechas son obligatorias.");
        if (inicio.isAfter(fin)) throw new Exception("La fecha de inicio no puede ser posterior a la final.");
        if (fin.isAfter(LocalDate.now())) throw new Exception("No se pueden generar reportes de fechas futuras.");
    }
}