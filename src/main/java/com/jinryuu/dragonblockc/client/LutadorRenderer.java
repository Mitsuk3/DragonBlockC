package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.Npcs;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Cada NPC usa o modelo original dele; sem modelo proprio, o do jogador. */
public class LutadorRenderer extends MobRenderer<LutadorEntity, EntityModel<LutadorEntity>> {
    private static final Map<String, EntityModel<LutadorEntity>> MODELOS = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURAS = new HashMap<>();
    private final EntityModel<LutadorEntity> padrao;

    public LutadorRenderer(EntityRendererManager manager) {
        super(manager, new PlayerModel<>(0.0f, false), 0.5f);
        padrao = entityModel;
    }

    @Override
    public void render(LutadorEntity e, float yaw, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz) {
        String modelo = Npcs.modelo(e.getSkin());
        entityModel = modelo == null ? padrao : MODELOS.computeIfAbsent(modelo, m -> new ModeloNpc<LutadorEntity>(m));
        super.render(e, yaw, parcial, pilha, buffer, luz);
    }

    @Override
    public ResourceLocation getEntityTexture(LutadorEntity e) {
        return TEXTURAS.computeIfAbsent(e.getSkin(), s -> new ResourceLocation(DragonBlockC.MODID, "textures/entity/npc/" + s + ".png"));
    }
}
