public class Nivel4 extends Nivel {

    @Override
    protected String getRutaFondo() {
        return "/imagenes/imagen3.jpeg";
    }

    @Override
    protected void setupLevel() {
        int[] upperHeights = {
            150, 180, 120, 160, 140, 180, 130, 170, 110, 160,
            150, 180, 140, 160, 130, 170, 120, 180, 140, 150
        };

        int lastX = construirPlataformas(upperHeights, 250, 200, 100, 60, 2,
                i -> i % 3 == 0);

        portales.add(new Portal(1800, 240, 80, 80, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(2600, 180, 80, 80, "imagenes/Portal_RE.png", false));
        portales.add(new Portal(3200, 220, 80, 80, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(3900, 220, 80, 80, "imagenes/Portal_RE.png", false));

        misilSpawns.add(new DisparoMisil(20, 270));
        misilSpawns.add(new DisparoMisil(390, 250));
        misilSpawns.add(new DisparoMisil(820, 300));

        flag = new Flag(lastX + 400, 0);
    }
}
