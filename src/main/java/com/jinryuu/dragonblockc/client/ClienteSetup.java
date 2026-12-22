package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ModRoupas;
import com.jinryuu.dragonblockc.bicho.DinoEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

public class ClienteSetup {
    public static void registrar(IEventBus bus) {
        Ajustes.registrar();
        bus.addListener(ClienteSetup::cliente);
        bus.addListener(ClienteSetup::cores);
        bus.addListener(ClienteSetup::fim);
    }

    private static void cliente(FMLClientSetupEvent e) {
        RenderTypeLookup.setRenderLayer(ModBlocks.NAMEK_LEAVES.get(), RenderType.getCutoutMipped());
        RenderTypeLookup.setRenderLayer(ModBlocks.YELLOW_CLOUD.get(), RenderType.getTranslucent());
        RenderTypeLookup.setRenderLayer(ModBlocks.NUVEM_ALEM.get(), RenderType.getTranslucent());
        RenderTypeLookup.setRenderLayer(ModBlocks.PORTA_DO_TEMPO.get(), RenderType.getTranslucent());
        for (String n : com.jinryuu.dragonblockc.ModExtras.RECORTADOS) RenderTypeLookup.setRenderLayer(com.jinryuu.dragonblockc.ModExtras.bloco(n), n.endsWith("_leaves") ? RenderType.getCutoutMipped() : RenderType.getCutout());
        for (DinoEntity.Especie d : DinoEntity.Especie.values()) RenderingRegistry.registerEntityRenderingHandler(DinoEntity.TIPOS.get(d).get(), m -> new DinoRenderer(m, d));
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.LUTADOR.get(), LutadorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.CHEFE.get(), LutadorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.BONECO.get(), LutadorRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.ASSENTO.get(), m -> new net.minecraft.client.renderer.entity.EntityRenderer<com.jinryuu.dragonblockc.AssentoEntity>(m) {
            @Override public net.minecraft.util.ResourceLocation getEntityTexture(com.jinryuu.dragonblockc.AssentoEntity a) { return null; }
        });
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntityRenderer(com.jinryuu.dragonblockc.TronoTile.TIPO.get(), TronoRenderer::new);
        RenderTypeLookup.setRenderLayer(com.jinryuu.dragonblockc.Medicinal.PARADO.get(), RenderType.getTranslucent());
        RenderTypeLookup.setRenderLayer(com.jinryuu.dragonblockc.Medicinal.CORRENTE.get(), RenderType.getTranslucent());
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.DRAGAO.get(), DragaoRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.NUVEM.get(), NuvemRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntidades.KI.get(), KiRenderer::new);
        net.minecraft.client.gui.ScreenManager.registerFactory(com.jinryuu.dragonblockc.Recipientes.EXTRAS.get(), TelaEspacos::new);
        net.minecraft.client.gui.ScreenManager.registerFactory(com.jinryuu.dragonblockc.Recipientes.GRAVIDADE.get(), TelaGravidade::new);
        Teclas.registrar();
    }

    /** Os dois modelos de jogador (bracos largos e finos) ja existem quando o carregamento termina. */
    private static void fim(FMLLoadCompleteEvent e) {
        Minecraft.getInstance().getRenderManager().getSkinMap().forEach((tipo, r) -> {
            poses(r, tipo.equals("slim"));
            r.addLayer(new CamadaPersonagem(r));
        });
    }

    /** Troca o modelo do jogador e o das armaduras pelos que conhecem as poses. Se falhar, o mod segue sem as poses. */
    private static void poses(PlayerRenderer r, boolean fino) {
        try {
            ObfuscationReflectionHelper.setPrivateValue(LivingRenderer.class, r, new ModeloJogador(fino), "field_77045_g"); // entityModel
            for (Field f : LivingRenderer.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<LayerRenderer<?, ?>> camadas = (List<LayerRenderer<?, ?>>) f.get(r);
                for (int i = 0; i < camadas.size(); i++) {
                    if (!(camadas.get(i) instanceof BipedArmorLayer)) continue;
                    camadas.set(i, new BipedArmorLayer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>, ModeloArmadura>(
                            r, new ModeloArmadura(0.5f), new ModeloArmadura(1.0f)));
                }
            }
        } catch (Exception x) {
            LogManager.getLogger().error("Dragon Block C: poses do jogador indisponiveis", x);
        }
    }

    private static void cores(ColorHandlerEvent.Item e) {
        for (RegistryObject<Item> o : com.jinryuu.dragonblockc.ModExtras.OVOS) {
            e.getItemColors().register((i, camada) -> camada == 0 ? ((com.jinryuu.dragonblockc.OvoItem) i.getItem()).fundo : ((com.jinryuu.dragonblockc.OvoItem) i.getItem()).manchas, o.get());
        }
        Item[] pecas = ModRoupas.TINGIVEIS.stream().map(RegistryObject::get).toArray(Item[]::new);
        if (pecas.length > 0) {
            e.getItemColors().register((stack, tint) -> tint == 0 ? ((IDyeableArmorItem) stack.getItem()).getColor(stack) : 0xFFFFFF, pecas);
        }
    }
}
