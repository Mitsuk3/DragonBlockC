package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.bicho.DinoEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class DinoRenderer extends MobRenderer<DinoEntity, ModeloNpc<DinoEntity>> {
    private static final Map<String, ResourceLocation> PELES = new HashMap<>();
    private final float escala;

    public DinoRenderer(EntityRendererManager m, DinoEntity.Especie e) {
        super(m, new ModeloNpc<>(e.modelo), e.largura * 0.45f);
        escala = e.escala;
    }

    @Override
    protected void preRenderCallback(DinoEntity e, MatrixStack pilha, float parcial) { pilha.scale(escala, escala, escala); }

    @Override
    public ResourceLocation getEntityTexture(DinoEntity e) {
        return PELES.computeIfAbsent(e.pele(), p -> new ResourceLocation(DragonBlockC.MODID, "textures/entity/npc/" + p + ".png"));
    }
}
