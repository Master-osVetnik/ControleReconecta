package controlereconecta;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AnalogicoTest {
    @Test
    void direcoesDaRoda() {
        assertEquals(0, Analogico.maisPerto(0, -1, 4));
        assertEquals(1, Analogico.maisPerto(1, 0, 4));
        assertEquals(2, Analogico.maisPerto(0, 1, 4));
        assertEquals(3, Analogico.maisPerto(-1, 0, 4));
        assertEquals(0, Analogico.maisPerto(-0.1f, -1, 4));
        assertEquals(0, Analogico.maisPerto(1, 1, 1));
    }

    @Test
    void umToqueUmPasso() {
        Analogico a = new Analogico();
        assertEquals(0, a.passos(0.2f, 0.01));
        assertEquals(-1, a.passos(1, 0.01));
        assertEquals(0, a.passos(1, 0.01));
        assertEquals(0, a.passos(0, 0.01));
        assertEquals(1, a.passos(-1, 0.01));
    }

    @Test
    void segurarRepeteIgualEmQualquerFps() {
        for (int fps : new int[]{30, 60, 144}) {
            Analogico a = new Analogico();
            int total = 0;
            for (int i = 0; i < fps * 2; i++) total += a.passos(1, 1.0 / fps);
            assertEquals(-20, total, 3, fps + " fps");
        }
    }
}
