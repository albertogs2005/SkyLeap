public class Nivel5 extends Nivel {

    @Override
    protected String getRutaFondo() {
        return "/imagenes/imagen4.jpeg";
    }

    @Override
    protected void setupLevel() {
        int[] upperHeights = {
            150, 170, 130, 160, 140, 120, 190, 150, 180, 130, 160, 150, 170, 140
        };

        int lastX = construirPlataformas(upperHeights, 300, 180, 100, 50, 2,
                i -> i % 3 == 0);

        portales.add(new Portal(1600, 200, 80, 80, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(3000, 200, 80, 80, "imagenes/Portal_RE.png", false));
        portales.add(new Portal(3800, 200, 80, 80, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(4600, 200, 80, 80, "imagenes/Portal_RE.png", false));

        misilSpawns.add(new DisparoMisil(100, 250));
        misilSpawns.add(new DisparoMisil(400, 300));
        misilSpawns.add(new DisparoMisil(800, 280));

        flag = new Flag(lastX + 300, 0);
    }
}
