public class Nivel2 extends Nivel {

    @Override
    protected String getRutaFondo() {
        return "/imagenes/imagen2.jpeg";
    }

    @Override
    protected void setupLevel() {
        int[] upperHeights = {
            140, 170, 160, 150, 180, 130, 200,
            120, 170, 160, 150, 160, 130, 180, 170, 150
        };

        int lastX = construirPlataformas(upperHeights, 300, 180, 100, 60, 2,
                i -> i % 3 == 1 || i % 4 == 0 || i == 13);

        portales.add(new Portal(1070, 200, 100, 100, "imagenes/Portal_IN.png", true));
        portales.add(new Portal(2250, 180, 100, 100, "imagenes/Portal_RE.png", false));

        flag = new Flag(lastX + 300, 0);
    }
}
