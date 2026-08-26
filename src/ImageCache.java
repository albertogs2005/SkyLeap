import java.awt.Image;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.ImageIcon;

// Carga cada imagen del classpath una sola vez y reutiliza la misma instancia
// entre todas las plataformas/portales/misiles que comparten sprite.
public final class ImageCache {
    private static final Map<String, Image> cache = new ConcurrentHashMap<>();

    private ImageCache() {}

    public static Image get(String resourcePath) {
        return cache.computeIfAbsent(resourcePath, ImageCache::cargar);
    }

    private static Image cargar(String resourcePath) {
        URL url = ImageCache.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("ERROR: No se encontró " + resourcePath + " en el classpath");
            return null;
        }
        return new ImageIcon(url).getImage();
    }
}
