public class Nivel3 extends Nivel {

    @Override
    protected String getRutaFondo() {
        return "/imagenes/imagen2.jpeg";
    }

    @Override
    protected void setupLevel() {
        int[] upperHeights = {
            150, 180, 160, 140, 170, 130, 190,
            150, 160, 180, 120, 150, 160, 170,
            140, 190, 160, 180, 130, 170
        };

        int lastX = construirPlataformas(upperHeights, 300, 190, 100, 50, 2,
                i -> i % 4 == 2 || i == 5 || i == 13);

        portales.add(new Portal(1300, 220, 80, 80, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(2200, 220, 80, 80, "imagenes/Portal_RE.png", false));

        misilSpawns.add(new DisparoMisil(30, 270));
        misilSpawns.add(new DisparoMisil(800, 300));
        misilSpawns.add(new DisparoMisil(2000, 300));
        misilSpawns.add(new DisparoMisil(2500, 300));

        flag = new Flag(lastX + 300, 0);
    }
}
