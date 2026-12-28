package controlereconecta;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ControleReconecta.ID)
public class ControleReconecta {
    public static final String ID = "controlereconecta";

    public ControleReconecta() {
        // Em servidor dedicado o mod não faz nada.
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        Reconector reconector = new Reconector();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent evento) -> {
            if (evento.phase == TickEvent.Phase.START) reconector.tick();
        });
        FMLJavaModLoadingContext.get().getModEventBus().addListener(
                (FMLClientSetupEvent evento) -> evento.enqueueWork(() -> {
                    Duplicador.registrar();
                    RodaDeFocos.registrar();
                    Rodinha.registrar();
                    Montarias.registrar();
                }));
    }
}
