package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.NuvemEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class NuvemRenderer extends EntityRenderer<NuvemEntity> {
    private static final ResourceLocation AMARELA = new ResourceLocation(DragonBlockC.MODID, "textures/entity/nuvem_voadora.png");
    private static final ResourceLocation NEGRA = new ResourceLocation(DragonBlockC.MODID, "textures/entity/nuvem_negra.png");
    private final ModeloPecas modelo = new ModeloPecas("nuvem.txt", 128, 64);

    public NuvemRenderer(EntityRendererManager m) { super(m); shadowSize = 0.7f; }

    @Override
    public void render(NuvemEntity e, float yaw, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz) {
        pilha.push();
        pilha.rotate(Vector3f.YP.rotationDegrees(180.0f - yaw));
        pilha.translate(0.0, MathHelper.sin((e.ticksExisted + parcial) * 0.1f) * 0.04, 0.0);
        pilha.scale(-1.3f, -1.3f, 1.3f);
        pilha.translate(0.0, 0.24, 0.0); // a base do modelo fica em y = -3,7 px
        modelo.desenhar("nuvem", pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(getEntityTexture(e))), luz, OverlayTexture.NO_OVERLAY, 0xFFFFFF);
        pilha.pop();
        super.render(e, yaw, parcial, pilha, buffer, luz);
    }

    @Override
    public ResourceLocation getEntityTexture(NuvemEntity e) { return e.ehNegra() ? NEGRA : AMARELA; }
}
