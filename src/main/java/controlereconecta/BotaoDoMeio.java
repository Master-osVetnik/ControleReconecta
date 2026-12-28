package controlereconecta;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

/** O botão do meio do mouse, que o Minecraft só reconhece se for a tecla de "Selecionar bloco". */
final class BotaoDoMeio {
    static final int NUMERO = GLFW.GLFW_MOUSE_BUTTON_MIDDLE;
    private static final InputConstants.Key TECLA = InputConstants.Type.MOUSE.getOrCreate(NUMERO);

    private BotaoDoMeio() {
    }

    /** Faz o clique com a tecla valendo como o botão do meio e devolve em seguida a escolha do jogador. */
    static void valendoPara(KeyMapping tecla, Runnable clique) {
        InputConstants.Key escolhida = tecla.getKey();
        KeyModifier modificador = tecla.getKeyModifier();
        if (escolhida.equals(TECLA) && modificador == KeyModifier.NONE) {
            clique.run();
            return;
        }
        tecla.setKeyModifierAndCode(KeyModifier.NONE, TECLA);
        try {
            clique.run();
        } finally {
            tecla.setKeyModifierAndCode(modificador, escolhida);
        }
    }
}
