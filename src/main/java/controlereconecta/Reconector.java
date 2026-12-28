package controlereconecta;

import static com.mrcrayfish.controllable_sdl.api.joystick.SdlJoystick.*;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.gui.toasts.ConnectionToast;
import com.mrcrayfish.controllable.client.input.Buttons;
import com.mrcrayfish.controllable.client.input.Controller;
import com.mrcrayfish.controllable.client.input.ControllerManager;
import com.mrcrayfish.controllable.client.input.sdl2.SDL2ControllerManager;
import net.minecraft.client.Minecraft;

/**
 * O SDL só procura controles novos quando alguém chama SDL_JoystickUpdate. O Controllable só chama ao ler os
 * botões do controle ativo; quando ele cai, não sobra controle ativo e a busca para até o jogo ser reiniciado.
 * Esta classe mantém a busca viva enquanto se espera o controle que caiu.
 */
final class Reconector {
    /** Abrir um controle que ainda está iniciando pode travar o jogo por um instante; não insistir a cada tick. */
    private static final int ESPERA_APOS_FALHA = 20;

    private Controller atual;
    private Modelo modelo;
    /** Controle que caiu e está sendo esperado; null se não há nada a esperar. */
    private Modelo esperado;
    private int espera;

    void tick() {
        // Com a opção GLFW do Controllable, quem procura controles é o próprio Minecraft.
        if (!(Controllable.getManager() instanceof SDL2ControllerManager gerente)) return;

        soltarSeMorto(gerente);
        Controller ativo = gerente.getActiveController();
        if (ativo != atual) trocou(ativo);
        if (ativo == null && esperado != null) tentarReconectar(gerente);
    }

    /**
     * O Controllable só percebe mudanças na quantidade de controles. Se um cai e outro entra entre duas leituras
     * (numa tela de carregamento, por exemplo), ele continua preso ao que caiu.
     */
    private void soltarSeMorto(ControllerManager gerente) {
        Controller ativo = gerente.getActiveController();
        if (ativo == null || ativo.isOpen()) return;
        gerente.tick();
        if (gerente.getActiveController() != ativo) return;
        gerente.setActiveController(null);
        // Com a lista vazia, o Controllable a refaz na próxima leitura.
        gerente.getControllers().clear();
        avisar(false, ativo);
    }

    private void trocou(Controller ativo) {
        // Se o anterior continua conectado, foi o jogador quem trocou ou desativou: não há o que esperar.
        if (atual != null && !conectado(atual)) {
            soltarBotoes(atual);
            esperado = modelo;
            espera = 0;
        }
        if (ativo != null) {
            modelo = Modelo.de(ativo);
            esperado = null;
        }
        atual = ativo;
    }

    private void tentarReconectar(ControllerManager gerente) {
        SDL_JoystickUpdate();
        if (espera > 0) {
            espera--;
            return;
        }
        int indice = esperado.procurar();
        if (indice < 0) return;
        Controller controle = gerente.createController(indice, SDL_JoystickGetDeviceInstanceID(indice));
        if (gerente.setActiveController(controle)) {
            trocou(controle);
            avisar(true, controle);
        } else {
            espera = ESPERA_APOS_FALHA;
        }
    }

    private static boolean conectado(Controller controle) {
        for (int i = 0; i < SDL_NumJoysticks(); i++) {
            if (controle.getJid().equals(SDL_JoystickGetDeviceInstanceID(i))) return true;
        }
        return false;
    }

    /** Sem isto, um botão segurado na hora da queda continuaria valendo quando o controle voltasse. */
    private static void soltarBotoes(Controller controle) {
        for (int botao : Buttons.BUTTONS) {
            if (!controle.getButtonsStates().getState(botao)) continue;
            controle.getButtonsStates().setState(botao, false);
            Controllable.getInput().handleButtonInput(controle, botao, false, false);
        }
    }

    private static void avisar(boolean conectou, Controller controle) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.getToasts().addToast(new ConnectionToast(conectou, controle.getName()));
    }
}
