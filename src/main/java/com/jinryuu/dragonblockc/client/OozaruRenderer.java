package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Visual;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Desenha o macaco gigante no lugar do jogador transformado. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class OozaruRenderer {
    private static final ResourceLocation CLASSICO = tex("oozaru_classic"), ARMADURA = tex("oozaru_vegeta"), DOURADO = tex("oozaru_golden"), OLHOS = tex("oozaru_eyes_emissive");
    private static ModeloOozaru modelo;

    private static ResourceLocation tex(String n) { return new ResourceLocation(DragonBlockC.MODID, "textures/entity/oozaru/" + n + ".png"); }

    private static float angulo(float t, float antes, float agora) { return antes + MathHelper.wrapDegrees(agora - antes) * t; }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void desenhar(RenderPlayerEvent.Pre e) {
        PlayerEntity j = e.getPlayer();
        Visual v = ClienteEstado.VISUAIS.get(j.getUniqueID());
        Forma f = v == null || !v.corpo ? null : Forma.porOrdinal(v.forma);
        if (f == null || !f.oozaru() || j.isInvisible() || j.isSpectator()) return;
        e.setCanceled(true);
        if (modelo == null) modelo = new ModeloOozaru();
        float t = e.getPartialRenderTick();
        boolean tela = Minecraft.getInstance().currentScreen != null && j == Minecraft.getInstance().player;
        float yaw = angulo(t, j.prevRenderYawOffset, j.renderYawOffset), cabeca = angulo(t, j.prevRotationYawHead, j.rotationYawHead);
        // O modelo tem 37 pixels de altura; 3.2 vezes da uns 7 blocos. No inventario ele encolhe para caber.
        float s = tela ? 0.72f : f == Forma.OOZARU_DOURADO ? 3.35f : 3.2f;
        MatrixStack p = e.getMatrixStack();
        p.push();
        p.rotate(Vector3f.YP.rotationDegrees(180 - yaw));
        p.scale(-s, -s, s);
        p.translate(0, -1.501, 0);
        Anim a = Anim.olhar(j.getUniqueID());
        modelo.agachado = j.isSneaking();
        modelo.golpe = j.getSwingProgress(t);
        modelo.comArmadura = f == Forma.OOZARU && !j.getItemStackFromSlot(EquipmentSlotType.CHEST).isEmpty();
        modelo.rugido = a == null ? 0 : Math.max(Anim.v(a.rugido), Anim.v(a.carga));
        float forca = Math.min(1, MathHelper.lerp(t, j.prevLimbSwingAmount, j.limbSwingAmount));
        modelo.animar(j.limbSwing - j.limbSwingAmount * (1 - t), forca, j.ticksExisted + t, MathHelper.wrapDegrees(cabeca - yaw), MathHelper.lerp(t, j.prevRotationPitch, j.rotationPitch));
        boolean ferido = j.hurtTime > 0 || j.deathTime > 0;
        ResourceLocation pele = f == Forma.OOZARU_DOURADO ? DOURADO : modelo.comArmadura ? ARMADURA : CLASSICO;
        modelo.render(p, e.getBuffers().getBuffer(RenderType.getEntityCutoutNoCull(pele)), e.getLight(), OverlayTexture.NO_OVERLAY, 1, ferido ? 0.55f : 1, ferido ? 0.55f : 1, 1);
        modelo.olhos(p, e.getBuffers().getBuffer(RenderType.getEyes(OLHOS)), OverlayTexture.NO_OVERLAY); // brilham no escuro
        p.pop();
    }
}
