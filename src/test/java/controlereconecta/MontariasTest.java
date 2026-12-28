package controlereconecta;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class MontariasTest {
    private static ResourceLocation id(String s) {
        return new ResourceLocation(s);
    }

    @Test
    void soDragaoEGhast() {
        assertTrue(Montarias.dragao(id("iceandfire:fire_dragon")));
        assertTrue(Montarias.dragao(id("iceandfire:ice_dragon")));
        assertTrue(Montarias.dragao(id("iceandfire:lightning_dragon")));
        assertTrue(Montarias.ghast(id("happyghast:happy_ghast")));
        for (String s : List.of("minecraft:horse", "minecraft:boat", "ultimate_unicorn_mod:unicorn", "minecraft:ender_dragon")) {
            assertFalse(Montarias.dragao(id(s)), s);
            assertFalse(Montarias.ghast(id(s)), s);
        }
        assertFalse(Montarias.dragao(null));
        assertFalse(Montarias.ghast(null));
    }

    @Test
    void naoSoltaTeclaDoTeclado() {
        List<Boolean> mudancas = new ArrayList<>();
        KeyMapping tecla = new KeyMapping("teste.subir", -1, "teste") {
            @Override public void setDown(boolean v) { mudancas.add(v); }
        };
        var espelho = new Montarias.Espelho(tecla);
        espelho.passar(false, true);
        assertEquals(List.of(), mudancas);
        espelho.passar(true, true);
        espelho.passar(false, true);
        espelho.passar(false, true);
        assertEquals(List.of(true, false), mudancas);
        // Saiu do mundo com o botão apertado: não mexe mais na tecla.
        espelho.passar(true, true);
        espelho.passar(true, false);
        espelho.passar(false, false);
        espelho.passar(false, true);
        assertEquals(List.of(true, false, true), mudancas);
        new Montarias.Espelho(null).passar(true, true);
    }
}
