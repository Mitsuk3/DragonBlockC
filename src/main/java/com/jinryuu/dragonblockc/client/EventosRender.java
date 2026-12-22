package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import com.jinryuu.dragonblockc.core.Forma;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Esconde a segunda camada da skin (chapeu, jaqueta...) de quem usa o corpo da raca, senao ela ficaria por cima dele.
 * Este evento roda depois de o jogo decidir a visibilidade das partes, e ela e recalculada a cada jogador.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class EventosRender {
    private static boolean virado;

    /** Inclina e redimensiona o corpo inteiro (com roupas): voo deitado, dash e formas maiores. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void corpo(RenderPlayerEvent.Pre e) {
        virado = false;
        Visual v = ClienteEstado.VISUAIS.get(e.getPlayer().getUniqueID());
        Anim a = Anim.olhar(e.getPlayer().getUniqueID());
        if (v == null || e.isCanceled() || Minecraft.getInstance().currentScreen != null && e.getPlayer() == Minecraft.getInstance().player) return;
        Forma forma = Forma.porOrdinal(v.forma);
        float escala = forma == null || !v.corpo ? 1 : forma.escala(), frente = 0, lado = 0, giro = 0;
        if (a != null) {
            float rapido = Anim.v(a.rapido), solto = 1 - rapido;
            frente = (90 + e.getPlayer().rotationPitch) * rapido + Anim.v(a.frente) * 22 * solto;
            lado = Anim.v(a.lado) * 16 * solto;
            giro = Anim.v(a.inclina) * rapido;
            if (a.dash > 0) {
                float q = Math.min(1, (a.dash - Anim.parcial()) / 5f) * solto;
                frente += a.dashFrente == 0 && a.dashLado == 0 ? 35 * q : a.dashFrente * 35 * q;
                lado += a.dashLado * 28 * q;
            }
        }
        if (escala == 1 && Math.abs(frente) < 0.1f && Math.abs(lado) < 0.1f) return;
        virado = true;
        MatrixStack p = e.getMatrixStack();
        float yaw = MathHelper.lerp(e.getPartialRenderTick(), e.getPlayer().prevRenderYawOffset, e.getPlayer().renderYawOffset);
        p.push();
        p.scale(escala, escala, escala);
        p.translate(0, 0.9, 0);
        p.rotate(Vector3f.YP.rotationDegrees(-yaw));
        p.rotate(Vector3f.XP.rotationDegrees(frente));
        p.rotate(Vector3f.ZP.rotationDegrees(lado));
        p.rotate(Vector3f.YP.rotationDegrees(giro)); // com o corpo deitado, este eixo aponta para a frente
        p.rotate(Vector3f.YP.rotationDegrees(yaw));
        p.translate(0, -0.9, 0);
    }

    @SubscribeEvent
    public static void depois(RenderPlayerEvent.Post e) {
        if (virado) e.getMatrixStack().pop();
        virado = false;
    }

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
