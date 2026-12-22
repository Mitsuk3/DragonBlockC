package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Esconde a segunda camada da skin (chapeu, jaqueta...) de quem usa o corpo da raca, senao ela ficaria por cima dele.
 * Este evento roda depois de o jogo decidir a visibilidade das partes, e ela e recalculada a cada jogador.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class EventosRender {
    @SubscribeEvent
    public static void antes(RenderLivingEvent.Pre<?, ?> e) {
        if (!(e.getEntity() instanceof AbstractClientPlayerEntity) || !(e.getRenderer().getEntityModel() instanceof PlayerModel)) return;
        Visual v = ClienteEstado.VISUAIS.get(e.getEntity().getUniqueID());
        if (v == null || v.raca < 0) return;
        PlayerModel<?> m = (PlayerModel<?>) e.getRenderer().getEntityModel();
        if (v.corpo) {
            m.bipedHeadwear.showModel = false;
            m.bipedBodyWear.showModel = false;
            m.bipedLeftArmwear.showModel = false;
            m.bipedRightArmwear.showModel = false;
            m.bipedLeftLegwear.showModel = false;
            m.bipedRightLegwear.showModel = false;
        } else if (Visual.temCabelo(v.raca) && v.cabelo > 0) {
            m.bipedHeadwear.showModel = false; // o cabelo do mod substitui o da skin
        }
    }
}
