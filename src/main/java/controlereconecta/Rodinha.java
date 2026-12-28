package controlereconecta;

import com.mojang.blaze3d.Blaze3D;
import com.mrcrayfish.controllable.Config;
import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.Thumbstick;
import com.mrcrayfish.controllable.client.binding.ButtonBindings;
import com.mrcrayfish.controllable.client.input.Controller;
import com.mrcrayfish.controllable.client.util.ScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.widget.ScrollPanel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/**
 * O Controllable só rola as listas do próprio Minecraft. Nas telas dos mods, o analógico que não move o cursor
 * vale como a rodinha do mouse na posição do cursor.
 */
final class Rodinha {
    private static final Analogico ANALOGICO = new Analogico();
    private static Screen ultima;
    private static double antes;

    private Rodinha() {
    }

    static void registrar() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent evento) -> {
            if (evento.phase == TickEvent.Phase.START) quadro();
        });
    }

    private static void quadro() {
        double agora = Blaze3D.getTime(), passou = Math.min(0.1, agora - antes);
        antes = agora;
        Screen tela = Minecraft.getInstance().screen;
        Controller controle = Controllable.getController();
        if (tela == null || controle == null) {
            ultima = tela;
            ANALOGICO.zerar();
            return;
        }
        float y = Config.CLIENT.client.options.cursorThumbstick.get() == Thumbstick.LEFT
                ? controle.getRThumbStickYValue() : controle.getLThumbStickYValue();
        // O Controllable só rola as listas dele com o controle em uso; depois de 5 s parado, este analógico não o acordava.
        if (Math.abs(y) >= Analogico.FOLGA) manterEmUso(controle);
        if (tela != ultima || !minha(tela)) {
            ultima = tela;
            ANALOGICO.zerar();
            return;
        }
        int passo = ANALOGICO.passos(y, passou);
        if (passo == 0) return;
        double cx = Duplicador.cursorX(), cy = Duplicador.cursorY();
        // Listas do Minecraft: o Controllable já rola.
        if (ScreenHelper.findHoveredListener(tela, cx, cy, item -> item instanceof AbstractSelectionList<?>).isPresent()) return;
        rolar(tela, cx, cy, passo);
    }

    /** Botão -1 só avisa que o controle está em uso; sem isso o cursor some depois de 5 s. */
    private static void manterEmUso(Controller controle) {
        // Conta de 100 a 0 em 5 s; basta avisar de vez em quando.
        if (Controllable.getInput().getLastUse() > 60) return;
        // Com o clique sem botão no menu do Controllable, ele também vale -1 e o aviso viraria um clique solto.
        if (ButtonBindings.PICKUP_ITEM.getButton() < 0 || ButtonBindings.SPLIT_STACK.getButton() < 0) return;
        Controllable.getInput().handleButtonInput(controle, -1, false, true);
    }

    private static void rolar(Screen tela, double cx, double cy, int passo) {
        // Em cima de um espaço, os mods de organizar baú moveriam itens com a rodinha: ali só a tela é avisada.
        if (tela instanceof AbstractContainerScreen<?> caixa && caixa.getSlotUnderMouse() != null) {
            if (tela.mouseScrolled(cx, cy, passo)) return;
            // Com o Mouse Tweaks, as mochilas e baús do Sophisticated só rolam com o cursor na barrinha.
            // Fora do painel não há espaço, então (-1, -1) rola do mesmo jeito, sem mover item.
            tela.getChildAt(cx, cy).ifPresent(parte -> {
                if (parte instanceof ScrollPanel painel) painel.mouseScrolled(-1, -1, passo);
            });
            return;
        }
        // Mesma ordem do Forge para a rodinha de verdade; o JEI, por exemplo, só ouve estes avisos.
        if (MinecraftForge.EVENT_BUS.post(new ScreenEvent.MouseScrolled.Pre(tela, cx, cy, passo))) return;
        if (tela.mouseScrolled(cx, cy, passo)) return;
        MinecraftForge.EVENT_BUS.post(new ScreenEvent.MouseScrolled.Post(tela, cx, cy, passo));
    }

    /** Ficam de fora as telas que já rolam pelo Controllable ou pelos nossos addons do ReMorphed e do mapa. */
    private static boolean minha(Screen tela) {
        if (tela instanceof MerchantScreen) return false;
        if (tela instanceof CreativeModeInventoryScreen criativo) {
            // Fora da janela do criativo o cursor está na lista do JEI.
            double x = Duplicador.cursorX();
            return x < criativo.getGuiLeft() || x > criativo.getGuiLeft() + criativo.getXSize();
        }
        String nome = tela.getClass().getName();
        return !nome.equals("tocraft.remorphed.screen.RemorphedScreen") && !nome.startsWith("journeymap.");
    }
}
