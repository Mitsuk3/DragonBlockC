package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.client.ClienteSetup;
import com.jinryuu.dragonblockc.core.CoreComandos;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Dragon Block C 1.15.2: mod unico que integra o DBC, o JRMCore (core: racas, atributos, ki, TP)
 * e o cliente do JBRA (teclas e HUD). Atributos sem limite maximo.
 */
@Mod(DragonBlockC.MODID)
public class DragonBlockC {
    public static final String MODID = "dragonblockc";

    public static final ItemGroup ABA = new ItemGroup("dragonblockc") {
        @OnlyIn(Dist.CLIENT)
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.SENZU.get());
        }
    };

    public DragonBlockC() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Config.registrar();
        ModEsferas.carregar();
        ModRoupas.carregar();
        ModExtras.carregar();
        com.jinryuu.dragonblockc.bicho.DinoEntity.registrar();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntidades.ENTIDADES.register(bus);
        ModSons.SONS.register(bus);
        Medicinal.FLUIDOS.register(bus);
        com.jinryuu.dragonblockc.mundo.GravidadeTile.registrar();
        TronoTile.TIPOS.register(bus);
        Recipientes.TIPOS.register(bus);
        ModNamek.registrar(bus);
        com.jinryuu.dragonblockc.mundo.ModMundos.registrar(bus);
        bus.addListener(this::comum);
        DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> ClienteSetup.registrar(bus));
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void comum(FMLCommonSetupEvent e) {
        com.jinryuu.dragonblockc.core.SemLimite.soltar();
        GeracaoMinerios.registrar();
        ModNamek.configurar();
        com.jinryuu.dragonblockc.mundo.ModMundos.configurar();
        GeracaoBichos.registrar();
        Rede.registrar();
    }

    @SubscribeEvent
    public void aoIniciarServidor(FMLServerStartingEvent e) {
        CoreComandos.registrar(e.getCommandDispatcher());
        ComandosDbc.registrar(e.getCommandDispatcher());
    }
}
