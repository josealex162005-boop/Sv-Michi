package svmichi.controladores;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Utilidad de procesamiento gráfico para SV-Michi.
 * Proporciona algoritmos de escalado inteligente (Bicúbico y Progresivo) 
 * y un sistema de caché en memoria para optimizar el rendimiento de la UI.
 */
public class ImagenesUtil {

    /**
     * Almacén de iconos procesados para evitar re-escalados costosos.
     * La clave se compone de la ruta y las dimensiones solicitadas.
     */
    private static final Map<String, ImageIcon> cache = new HashMap<>();

    /**
     * Carga una imagen desde el classpath en su tamaño original.
     * Utiliza ImageIO para garantizar una carga síncrona y evitar el parpadeo en la UI.
     * 
     * @param ruta Dirección relativa dentro de los recursos (ej. "/Resources/Iconos/Venta.png").
     * @return ImageIcon cargado o null si el recurso no existe.
     */
    public static ImageIcon cargar(String ruta) {
        URL url = ImagenesUtil.class.getResource(ruta);

        if (url == null) {
            return null;
        }

        try {
            BufferedImage bimg = ImageIO.read(url);
            if (bimg != null) {
                return new ImageIcon(bimg);
            }
        } catch (Exception e) {
            // Fallback en caso de error de lectura síncrona
        }

        return new ImageIcon(url);
    }

    /**
     * Carga y escala una imagen aplicando algoritmos de alta calidad.
     * Implementa un sistema de caché para retornar instantáneamente imágenes ya procesadas.
     * 
     * @param ruta Dirección del recurso.
     * @param ancho Ancho máximo deseado.
     * @param alto Alto máximo deseado.
     * @return ImageIcon escalado proporcionalmente.
     */
    public static ImageIcon cargar(String ruta, int ancho, int alto) {
        String clave = ruta + "_" + ancho + "x" + alto;

        // Recuperación desde caché para optimizar memoria y CPU
        if (cache.containsKey(clave)) {
            return cache.get(clave);
        }

        URL url = ImagenesUtil.class.getResource(ruta);
        if (url == null) {
            return null;
        }

        try {
            BufferedImage original = ImageIO.read(url);
            if (original == null) return null;

            int anchoOriginal = original.getWidth();
            int altoOriginal = original.getHeight();

            // Cálculo de proporción para evitar deformaciones
            double escala = Math.min(
                    (double) ancho / anchoOriginal,
                    (double) alto / altoOriginal
            );

            int targetW = (int) (anchoOriginal * escala);
            int targetH = (int) (altoOriginal * escala);

            // Si el tamaño solicitado es igual al original, se evita el procesado
            if (targetW == anchoOriginal && targetH == altoOriginal) {
                ImageIcon icon = new ImageIcon(original);
                cache.put(clave, icon);
                return icon;
            }

            // Aplicación de escalado inteligente
            BufferedImage resultado = scaleImageInteligente(original, targetW, targetH);
            ImageIcon finalIcon = new ImageIcon(resultado);

            cache.put(clave, finalIcon);
            return finalIcon;

        } catch (Exception e) {
            // Ante cualquier fallo, se intenta cargar la original para no dejar la UI vacía
            return cargar(ruta);
        }
    }

    /**
     * Algoritmo de escalado adaptativo.
     * - Upscaling: Usa interpolación Bicúbica en un solo paso.
     * - Downscaling: Usa técnica progresiva multi-paso para evitar aliasing (bordes dentados).
     */
    private static BufferedImage scaleImageInteligente(BufferedImage img, int targetW, int targetH) {
        int w = img.getWidth();
        int h = img.getHeight();

        // CASO A: Agrandar (Upscaling) -> Interpolación directa de alta calidad
        if (targetW > w || targetH > h) {
            BufferedImage tmp = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = tmp.createGraphics();
            aplicarMaximaCalidad(g2);
            g2.drawImage(img, 0, 0, targetW, targetH, null);
            g2.dispose();
            return tmp;
        }

        // CASO B: Reducir (Downscaling) -> Reducción progresiva por mitades
        BufferedImage current = img;
        while (w > targetW || h > targetH) {
            w = Math.max(w / 2, targetW);
            h = Math.max(h / 2, targetH);

            BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = tmp.createGraphics();
            aplicarMaximaCalidad(g2);
            g2.drawImage(current, 0, 0, w, h, null);
            g2.dispose();

            current = tmp;
        }

        return current;
    }

    /**
     * Configura los algoritmos de renderizado para obtener la mejor fidelidad visual posible,
     * optimizando transparencias y suavizado de bordes.
     */
    private static void aplicarMaximaCalidad(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
    }
}