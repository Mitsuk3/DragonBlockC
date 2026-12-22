package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import com.jinryuu.dragonblockc.core.Forma;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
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
        if (Minecraft.getInstance().currentScreen instanceof TelaCabelo && e.getPlayer() == Minecraft.getInstance().player) {
            virado = true;
            e.getMatrixStack().push();
            e.getMatrixStack().rotate(Vector3f.YP.rotationDegrees(TelaCabelo.giro));
            return;
        }
        Visual v = ClienteEstado.VISUAIS.get(e.getPlayer().getUniqueID());
        Anim a = Anim.olhar(e.getPlayer().getUniqueID());
        if (v == null || e.isCanceled() || Minecraft.getInstance().currentScreen != null && e.getPlayer() == Minecraft.getInstance().player) return;
        Forma forma = Forma.porOrdinal(v.forma);
        float escala = (forma == null || !v.corpo ? 1 : forma.escala()) * com.jinryuu.dragonblockc.core.Idade.tamanho(v.idade), frente = 0, lado = 0, giro = 0;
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
            lado -= a.tombo();
        }
        float gordo = v.fusao == 3 ? 1.75f : 1; // danca errada
        if (escala == 1 && gordo == 1 && Math.abs(frente) < 0.1f && Math.abs(lado) < 0.1f) return;
        virado = true;
        MatrixStack p = e.getMatrixStack();
        float yaw = MathHelper.lerp(e.getPartialRenderTick(), e.getPlayer().prevRenderYawOffset, e.getPlayer().renderYawOffset);
        p.push();
        p.scale(escala * gordo, escala * (gordo > 1 ? 0.92f : 1), escala * gordo);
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
            if (CamadaPersonagem.feminino(v)) m.bipedBody.showModel = false; // a camada desenha o tronco dela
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

    /** Braco da raca em primeira pessoa: os mesmos movimentos do jogo, com a pele do personagem. */
    @SubscribeEvent
    public static void mao(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getHand() != Hand.MAIN_HAND || !e.getItemStack().isEmpty() || mc.player == null || mc.player.isInvisible()) return;
        Visual v = ClienteEstado.VISUAIS.get(mc.player.getUniqueID());
        if (v == null || v.raca < 0 || !v.corpo) return;
        e.setCanceled(true);
        boolean direita = mc.player.getPrimaryHand() == HandSide.RIGHT;
        float f = direita ? 1 : -1, soco = e.getSwingProgress(), raiz = MathHelper.sqrt(soco), pi = (float) Math.PI;
        MatrixStack p = e.getMatrixStack();
        p.push();
        p.translate(f * (-0.3f * MathHelper.sin(raiz * pi) + 0.64f), 0.4f * MathHelper.sin(raiz * pi * 2) - 0.6f - e.getEquipProgress() * 0.6f, -0.4f * MathHelper.sin(soco * pi) - 0.72f);
        p.rotate(Vector3f.YP.rotationDegrees(f * 45));
        p.rotate(Vector3f.YP.rotationDegrees(f * MathHelper.sin(raiz * pi) * 70));
        p.rotate(Vector3f.ZP.rotationDegrees(f * MathHelper.sin(soco * soco * pi) * -20));
        p.translate(-f, 3.6, 3.5);
        p.rotate(Vector3f.ZP.rotationDegrees(f * 120));
        p.rotate(Vector3f.XP.rotationDegrees(200));
        p.rotate(Vector3f.YP.rotationDegrees(f * -135));
        p.translate(f * 5.6, 0, 0);
        if (braco == null) braco = new ModeloJogador(false);
        braco.swingProgress = 0;
        braco.setRotationAngles(mc.player, 0, 0, 0, 0, 0);
        ModelRenderer m = direita ? braco.bipedRightArm : braco.bipedLeftArm;
        m.rotateAngleX = 0;
        for (CamadaPersonagem.Pintura t : CamadaPersonagem.pinturas(v, Forma.porOrdinal(v.forma))) {
            m.render(p, e.getBuffers().getBuffer(RenderType.getEntityCutoutNoCull(CamadaPersonagem.jogador(t.tex))), e.getLight(), OverlayTexture.NO_OVERLAY,
                    ((t.cor >> 16) & 255) / 255f, ((t.cor >> 8) & 255) / 255f, (t.cor & 255) / 255f, 1.0f);
        }
        p.pop();
    }
    private static ModeloJogador braco;
}
