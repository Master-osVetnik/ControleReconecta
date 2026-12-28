package controlereconecta;

import com.mojang.blaze3d.Blaze3D;
import com.mrcrayfish.controllable.Config;
import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.ActionVisibility;
import com.mrcrayfish.controllable.client.ButtonIcons;
import com.mrcrayfish.controllable.client.binding.BindingRegistry;
import com.mrcrayfish.controllable.client.util.ScreenHelper;
import com.mrcrayfish.controllable.event.ControllerEvents;
import com.mrcrayfish.controllable.platform.ClientServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/**
 * No criativo, o botão faz o clique do meio do mouse na posição do cursor. Quem duplica é o próprio Minecraft:
 * aqui não se cria item nem se fala com o servidor.
 */
final class Duplicador {
    private static final BotaoDuplicar BOTAO = new BotaoDuplicar();
    /** Tela em que o botão foi apertado e ainda não foi solto; null se está solto. */
    private static Screen apertadoEm;

    private Duplicador() {
    }

    /** Precisa rodar antes de o Controllable ler a configuração de botões, no fim do carregamento do jogo. */
    static void registrar() {
        BindingRegistry.getInstance().register(BOTAO);
        ControllerEvents.BUTTON.register(controle -> {
            atualizar();
            return false;
        });
        // Trocar de tela solta os botões sem avisar.
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent evento) -> {
            if (evento.phase == TickEvent.Phase.END) atualizar();
        });
        MinecraftForge.EVENT_BUS.addListener(Duplicador::desenharDica);
    }

    private static void atualizar() {
        boolean apertado = BOTAO.isButtonDown();
        if (apertado == (apertadoEm != null)) return;
        Screen tela = Minecraft.getInstance().screen;
        if (apertado) {
            // isButtonPressed só vale no instante do aperto: segurar o botão e trocar de tela não duplica nada.
            if (!BOTAO.isButtonPressed() || !podeDuplicar(tela)) return;
            apertadoEm = tela;
            // Com o botão ativo, o Controllable avisa a tela quando o cursor anda, e o Minecraft espalha as cópias.
            ClientServices.CLIENT.setActiveMouseButton(BotaoDoMeio.NUMERO);
            ClientServices.CLIENT.setLastMouseEventTime(Blaze3D.getTime());
            clicar(() -> ClientServices.CLIENT.sendScreenMouseClick(tela, cursorX(), cursorY(), BotaoDoMeio.NUMERO));
        } else {
            boolean mesmaTela = apertadoEm == tela;
            apertadoEm = null;
            // Se outro botão foi apertado no meio do caminho, o ativo já é ele.
            if (ClientServices.CLIENT.getActiveMouseButton() == BotaoDoMeio.NUMERO) ClientServices.CLIENT.setActiveMouseButton(-1);
            if (mesmaTela) clicar(() -> ClientServices.CLIENT.sendScreenMouseReleased(tela, cursorX(), cursorY(), BotaoDoMeio.NUMERO));
        }
    }

    private static void clicar(Runnable clique) {
        BotaoDoMeio.valendoPara(Minecraft.getInstance().options.keyPickItem, clique);
    }

    private static boolean podeDuplicar(Screen tela) {
        Minecraft mc = Minecraft.getInstance();
        // É a mesma condição que o Minecraft usa para duplicar; vale também para o servidor.
        return tela instanceof AbstractContainerScreen<?> && mc.player != null && mc.player.getAbilities().instabuild;
    }

    static double cursorX() {
        Minecraft mc = Minecraft.getInstance();
        if (Controllable.getInput().isVirtualCursorActive()) return Controllable.getInput().getScaledCursorX();
        return mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
    }

    static double cursorY() {
        Minecraft mc = Minecraft.getInstance();
        if (Controllable.getInput().isVirtualCursorActive()) return Controllable.getInput().getScaledCursorY();
        return mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
    }

    /** As dicas do Controllable não aceitam ações de outros mods; esta segue o visual e os ícones dele. */
    private static void desenharDica(ScreenEvent.Render.Post evento) {
        Minecraft mc = Minecraft.getInstance();
        var opcoes = Config.CLIENT.client.options;
        if (evento.getScreen() != mc.screen || !podeDuplicar(mc.screen) || !BOTAO.disponivel() || mc.options.hideGui
                || Controllable.getController() == null || !Controllable.getInput().isControllerInUse()
                || opcoes.showButtonHints.get() == ActionVisibility.NONE) return;
        AbstractContainerScreen<?> tela = (AbstractContainerScreen<?>) mc.screen;
        Slot espaco = tela.getSlotUnderMouse();
        if (espaco == null || !espaco.hasItem() || !tela.getMenu().getCarried().isEmpty()) return;

        GuiGraphics desenho = evento.getGuiGraphics();
        Component texto = Component.translatable("controlereconecta.dica.duplicar");
        int largura = mc.font.width(texto);
        // Logo acima de "Fechar inventário", a única dica do Controllable no lado direito das telas.
        int x = tela.width - 18;
        int y = tela.height - 33;
        int xTexto = x - 5 - largura;
        desenho.blit(ButtonIcons.TEXTURE, x, y, BOTAO.getButton() * 13, opcoes.controllerIcons.get().ordinal() * 13,
                13, 13, ButtonIcons.TEXTURE_WIDTH, ButtonIcons.TEXTURE_HEIGHT);
        if (opcoes.drawHintBackground.get()) {
            ScreenHelper.drawRoundedBox(desenho, xTexto, y, largura, 13, mc.options.getBackgroundColor(0.5F));
        }
        desenho.pose().pushPose();
        desenho.pose().translate(0, 0, 400);
        desenho.drawString(mc.font, texto, xTexto, y + 3, 0xFFFFFFFF);
        desenho.pose().popPose();
    }
}
