package controlereconecta;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.input.Controller;
import com.mrcrayfish.controllable.event.ControllerEvents;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A roda de focos do Thaumcraft só segue o mouse. Com ela aberta, o analógico direito leva o ponteiro até o foco
 * daquela direção e a câmera fica parada. Soltar o botão escolhe, como no teclado.
 */
final class RodaDeFocos {
    private static final Logger LOG = LoggerFactory.getLogger("Controle Extras");
    private static Method aberta;
    private static Field focos, mouseX, mouseY;
    private static boolean estavaAberta;
    private static int escolhido;

    private RodaDeFocos() {
    }

    static void registrar() {
        if (!ModList.get().isLoaded("thaumiclegacy")) return;
        try {
            Class<?> roda = Class.forName("thaumiclegacy.client.FocusRadial");
            aberta = roda.getMethod("isOpen");
            focos = roda.getDeclaredField("keys");
            focos.setAccessible(true);
            mouseX = ObfuscationReflectionHelper.findField(MouseHandler.class, "f_91507_");
            mouseY = ObfuscationReflectionHelper.findField(MouseHandler.class, "f_91508_");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOG.warn("Roda de focos do Thaumcraft sem controle: {}", e.toString());
            return;
        }
        ControllerEvents.UPDATE_CAMERA.register((giro, inclinacao) -> estavaAberta);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent evento) -> {
            if (evento.phase == TickEvent.Phase.START) apontar();
        });
    }

    private static void apontar() {
        try {
            Controller controle = Controllable.getController();
            boolean agora = controle != null && Controllable.getInput().isControllerInUse() && (boolean) aberta.invoke(null);
            if (agora && !estavaAberta) escolhido = -1;
            estavaAberta = agora;
            if (!agora) return;
            int total = ((List<?>) focos.get(null)).size();
            if (total == 0) return;
            float x = controle.getRThumbStickXValue(), y = controle.getRThumbStickYValue();
            if (x * x + y * y > Analogico.FOLGA * Analogico.FOLGA) escolhido = Analogico.maisPerto(x, y, total);
            Minecraft jogo = Minecraft.getInstance();
            // Raio e ângulos da própria roda, em pontos da interface; o ponteiro é medido em pontos da janela.
            double raio = escolhido < 0 ? 0 : 16 + 2.5 * total, angulo = Math.toRadians(-90 + 360.0 * escolhido / total);
            double w = jogo.getWindow().getGuiScaledWidth(), h = jogo.getWindow().getGuiScaledHeight();
            mouseX.setDouble(jogo.mouseHandler, (w / 2 + Math.cos(angulo) * raio) * jogo.getWindow().getScreenWidth() / w);
            mouseY.setDouble(jogo.mouseHandler, (h / 2 + Math.sin(angulo) * raio) * jogo.getWindow().getScreenHeight() / h);
        } catch (ReflectiveOperationException e) {
            estavaAberta = false;
        }
    }
}
