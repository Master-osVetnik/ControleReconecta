package controlereconecta;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.binding.ButtonBindings;
import com.mrcrayfish.controllable.client.input.Buttons;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * O Controllable pula sem apertar a tecla de pular, e o dragão do Ice and Fire e o Happy Ghast só olham a tecla.
 * Montado num deles, o botão de pular (A) e o B também apertam as teclas de subir e descer. Em qualquer outra
 * situação nada muda. Os mods são reconhecidos só pelo nome: sem eles instalados, nada acontece.
 */
final class Montarias {
    private static final Set<String> DRAGOES = Set.of("fire_dragon", "ice_dragon", "lightning_dragon");

    private static boolean procurou;
    private static Espelho pular, ghastSobe, ghastDesce;
    private static KeyMapping formas;

    private Montarias() {
    }

    static void registrar() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Montarias::aoPassarTick);
    }

    private static void aoPassarTick(TickEvent.ClientTickEvent evento) {
        Minecraft jogo = Minecraft.getInstance();
        if (!procurou) {
            procurou = true;
            pular = new Espelho(jogo.options.keyJump);
            ghastSobe = new Espelho(tecla(jogo, "key.happyghast.rise"));
            ghastDesce = new Espelho(tecla(jogo, "key.happyghast.descend"));
            formas = tecla(jogo, "key.remorphed_menu");
        }
        // Numa tela, a seta direita move o cursor. O ReMorphed abriria o menu dele por cima: o pedido é descartado.
        if (jogo.screen != null && formas != null) while (formas.consumeClick()) { }
        if (evento.phase != TickEvent.Phase.START) return;

        var controle = Controllable.getController();
        Entity montaria = jogo.player != null && jogo.screen == null && controle != null ? jogo.player.getVehicle() : null;
        ResourceLocation tipo = montaria == null ? null : EntityType.getKey(montaria.getType());
        boolean ghast = ghast(tipo);
        boolean sobe = (ghast || dragao(tipo)) && ButtonBindings.JUMP.isButtonDown();
        // O B do dragão já vem do mapa do controle ("Descer" do Ice and Fire).
        boolean desce = ghast && controle.isButtonPressed(Buttons.B);
        boolean noMundo = jogo.player != null;
        pular.passar(sobe, true);
        // Sem jogador, mudar uma tecla do Happy Ghast fecha o jogo.
        ghastSobe.passar(sobe && ghast, noMundo);
        ghastDesce.passar(desce, noMundo);
    }

    static boolean dragao(ResourceLocation tipo) {
        return tipo != null && tipo.getNamespace().equals("iceandfire") && DRAGOES.contains(tipo.getPath());
    }

    static boolean ghast(ResourceLocation tipo) {
        return tipo != null && tipo.getNamespace().equals("happyghast");
    }

    private static KeyMapping tecla(Minecraft jogo, String nome) {
        for (KeyMapping k : jogo.options.keyMappings) if (k.getName().equals(nome)) return k;
        return null;
    }

    /** Uma tecla apertada pelo botão. Só solta a que foi apertada aqui, para não atrapalhar o teclado. */
    static final class Espelho {
        private final KeyMapping tecla;
        private boolean nossa;

        Espelho(KeyMapping tecla) {
            this.tecla = tecla;
        }

        void passar(boolean apertada, boolean podeMexer) {
            if (tecla == null) return;
            // Abrir uma tela solta todas as teclas; por isso a apertada é repetida a cada vez.
            if (podeMexer && (apertada || nossa)) tecla.setDown(apertada);
            nossa = podeMexer && apertada;
        }
    }
}
