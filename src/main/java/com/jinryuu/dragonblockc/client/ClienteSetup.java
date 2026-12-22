package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ModRoupas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

public class ClienteSetup {
    public static void registrar(IEventBus bus) {
        bus.addListener(ClienteSetup::cliente);
        bus.addListener(ClienteSetup::cores);
        bus.addListener(ClienteSetup::fim);
    }

    private static void cliente(FMLClientSetupEvent e) {
        RenderTypeLookup.setRenderLayer(ModBlocks.NAMEK_LEAVES.get(), RenderType.getCutoutMipped());
        RenderTypeLookup.setRenderLayer(ModBlocks.YELLOW_CLOUD.get(), RenderType.getTranslucent());
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.LUTADOR.get(), LutadorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.DRAGAO.get(), DragaoRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.NUVEM.get(), NuvemRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.KI.get(), KiRenderer::new);
        Teclas.registrar();
    }

    /** Os dois modelos de jogador (bracos largos e finos) ja existem quando o carregamento termina. */
    private static void fim(FMLLoadCompleteEvent e) {
        for (PlayerRenderer r : Minecraft.getInstance().getRenderManager().getSkinMap().values()) r.addLayer(new CamadaPersonagem(r));
    }

    private static void cores(ColorHandlerEvent.Item e) {
        Item[] pecas = ModRoupas.TINGIVEIS.stream().map(RegistryObject::get).toArray(Item[]::new);
        if (pecas.length > 0) {
            e.getItemColors().register((stack, tint) -> tint == 0 ? ((IDyeableArmorItem) stack.getItem()).getColor(stack) : 0xFFFFFF, pecas);
        }
    }
}
