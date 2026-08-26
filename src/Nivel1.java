public class Nivel1 extends Nivel {

    @Override
    protected String getRutaFondo() {
        return "/imagenes/imagen2.jpeg";
    }

    @Override
    protected void setupLevel() {
        int[] upperHeights = {150, 180, 130, 160, 170, 120, 190, 140, 160, 150};

        int lastX = construirPlataformas(upperHeights, 300, 200, 100, 50, 2,
                i -> i == 2 || i == 5 || i == 7);

        flag = new Flag(lastX + 300, 0);
    }
}
