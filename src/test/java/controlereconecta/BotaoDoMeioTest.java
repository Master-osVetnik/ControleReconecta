package controlereconecta;

import static org.junit.jupiter.api.Assertions.*;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyModifier;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class BotaoDoMeioTest {
    private static final InputConstants.Key MEIO = InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_MIDDLE);
    private static final InputConstants.Key K = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_K);

    private static KeyMapping tecla(String nome) {
        return new KeyMapping("teste." + nome, InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE, "teste");
    }

    private static void confere(KeyMapping tecla, KeyModifier modificador, InputConstants.Key escolhida) {
        tecla.setKeyModifierAndCode(modificador, escolhida);
        boolean[] clicou = {false};
        BotaoDoMeio.valendoPara(tecla, () -> {
            clicou[0] = true;
            assertEquals(MEIO, tecla.getKey());
            assertEquals(KeyModifier.NONE, tecla.getKeyModifier());
        });
        assertTrue(clicou[0]);
        assertEquals(escolhida, tecla.getKey());
        assertEquals(modificador, tecla.getKeyModifier());
    }

    @Test
    void valeComQualquerTeclaEscolhidaEDevolveAEscolha() {
        confere(tecla("padrao"), KeyModifier.NONE, MEIO);
        confere(tecla("outra"), KeyModifier.NONE, K);
        confere(tecla("combinada"), KeyModifier.CONTROL, K);
        confere(tecla("combinadaComMeio"), KeyModifier.SHIFT, MEIO);
        confere(tecla("semTecla"), KeyModifier.NONE, InputConstants.UNKNOWN);
    }

    @Test
    void devolveAEscolhaMesmoSeOCliqueFalhar() {
        KeyMapping tecla = tecla("falha");
        tecla.setKeyModifierAndCode(KeyModifier.CONTROL, K);
        assertThrows(IllegalStateException.class, () -> BotaoDoMeio.valendoPara(tecla, () -> {
            throw new IllegalStateException();
        }));
        assertEquals(K, tecla.getKey());
        assertEquals(KeyModifier.CONTROL, tecla.getKeyModifier());
    }
}
