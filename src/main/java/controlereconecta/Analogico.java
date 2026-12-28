package controlereconecta;

/** Contas do analógico, sem nada do jogo, para poderem ser testadas sozinhas. */
final class Analogico {
    static final float FOLGA = 0.4f;
    /** Segundos entre o primeiro passo da rodinha e a repetição. */
    private static final double ESPERA = 0.35;

    private int sentido;
    private double falta;

    /** Item da roda na direção do analógico: o primeiro fica em cima, os outros no sentido do relógio. Para cima é negativo. */
    static int maisPerto(float x, float y, int total) {
        double volta = (Math.toDegrees(Math.atan2(y, x)) + 90 + 360) % 360;
        return (int) Math.round(volta * total / 360) % total;
    }

    /** Passos da rodinha neste quadro: um na hora, uma pausa e depois de 4 a 12 por segundo. Positivo sobe, como no mouse. */
    int passos(float y, double segundos) {
        int agora = Math.abs(y) < FOLGA ? 0 : y < 0 ? 1 : -1;
        if (agora != sentido) {
            sentido = agora;
            falta = ESPERA;
            return agora;
        }
        if (agora == 0) return 0;
        falta -= segundos;
        if (falta > 0) return 0;
        falta = 1 / (4 + 8 * (Math.min(1, Math.abs(y)) - FOLGA) / (1 - FOLGA));
        return agora;
    }

    void zerar() {
        sentido = 0;
    }
}
