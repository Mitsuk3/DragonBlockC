package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragaoEntity;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class DragaoRenderer extends MobRenderer<DragaoEntity, ModeloDragao> {
    private static final ResourceLocation TEX_SHENRON = new ResourceLocation(DragonBlockC.MODID, "textures/entity/dragao/shenron.png");
    private static final ResourceLocation TEX_PORUNGA = new ResourceLocation(DragonBlockC.MODID, "textures/entity/dragao/porunga.png");
    /** Luz maxima: o dragao brilha mesmo com o ceu escuro. */
    private static final int LUZ = 15728880;
    private final ModeloDragao shenron, porunga;

    public DragaoRenderer(EntityRendererManager manager) {
        super(manager, new ModeloDragao(128, 128, DragaoGeometria.SHENRON, DragaoGeometria.SHENRON_RAIZES, 41, 66, 0.0f), 0.0f);
        shenron = entityModel;
        porunga = new ModeloDragao(256, 256, DragaoGeometria.PORUNGA, DragaoGeometria.PORUNGA_RAIZES, -1, -1, -0.5f);
    }

    @Override
    public void render(DragaoEntity e, float yaw, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz) {
        entityModel = e.ehPorunga() ? porunga : shenron;
        super.render(e, yaw, parcial, pilha, buffer, LUZ);
    }

    @Override
    protected void preRenderCallback(DragaoEntity e, MatrixStack pilha, float parcial) {
        // Surge crescendo do chao em 3 segundos.
        float t = Math.min(1, (e.ticksExisted + parcial) / 60f);
        float s = (e.ehPorunga() ? 3.0f : 2.0f) * (0.05f + 0.95f * t * t * (3 - 2 * t));
        pilha.scale(s, s, s);
    }

    @Override
    public ResourceLocation getEntityTexture(DragaoEntity e) { return e.ehPorunga() ? TEX_PORUNGA : TEX_SHENRON; }
}
