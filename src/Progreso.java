import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

// Progreso del jugador persistido en disco: qué nivel máximo se ha desbloqueado
// y el mejor resultado (menos intentos) conseguido en cada nivel.
public final class Progreso {
    private static final Path RUTA = Paths.get(System.getProperty("user.home"), ".skyleap", "progreso.properties");
    private static final int TOTAL_NIVELES = 5;

    private static boolean cargado = false;
    private static int nivelDesbloqueado = 1;
    private static final Map<Integer, Integer> mejoresIntentos = new HashMap<>();

    private Progreso() {}

    private static synchronized void cargarSiHaceFalta() {
        if (cargado) return;
        cargado = true;

        Properties props = new Properties();
        try (InputStream is = Files.newInputStream(RUTA)) {
            props.load(is);
        } catch (IOException e) {
            return; // No hay progreso guardado todavía: se mantienen los valores por defecto.
        }

        nivelDesbloqueado = parseIntSeguro(props.getProperty("nivelDesbloqueado"), 1);
        for (int nivel = 1; nivel <= TOTAL_NIVELES; nivel++) {
            String valor = props.getProperty("mejoresIntentos." + nivel);
            if (valor != null) {
                mejoresIntentos.put(nivel, parseIntSeguro(valor, 0));
            }
        }
    }

    private static int parseIntSeguro(String valor, int porDefecto) {
        try {
            return valor == null ? porDefecto : Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    public static synchronized boolean estaDesbloqueado(int nivel) {
        cargarSiHaceFalta();
        return nivel <= nivelDesbloqueado;
    }

    public static synchronized Integer getMejorIntentos(int nivel) {
        cargarSiHaceFalta();
        return mejoresIntentos.get(nivel);
    }

    // Se llama al completar `nivel` en `intentos` intentos: desbloquea el siguiente
    // nivel y actualiza el récord si mejora al que hubiera guardado.
    public static synchronized void registrarNivelCompletado(int nivel, int intentos) {
        cargarSiHaceFalta();
        boolean cambios = false;

        if (nivel < TOTAL_NIVELES && nivel + 1 > nivelDesbloqueado) {
            nivelDesbloqueado = nivel + 1;
            cambios = true;
        }

        Integer mejorActual = mejoresIntentos.get(nivel);
        if (mejorActual == null || intentos < mejorActual) {
            mejoresIntentos.put(nivel, intentos);
            cambios = true;
        }

        if (cambios) guardar();
    }

    private static void guardar() {
        Properties props = new Properties();
        props.setProperty("nivelDesbloqueado", String.valueOf(nivelDesbloqueado));
        for (Map.Entry<Integer, Integer> entrada : mejoresIntentos.entrySet()) {
            props.setProperty("mejoresIntentos." + entrada.getKey(), String.valueOf(entrada.getValue()));
        }

        try {
            Files.createDirectories(RUTA.getParent());
            try (OutputStream os = Files.newOutputStream(RUTA)) {
                props.store(os, "Progreso de SkyLeap");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
