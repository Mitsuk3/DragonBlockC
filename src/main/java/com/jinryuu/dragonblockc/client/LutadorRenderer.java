package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.util.ResourceLocation;

public class LutadorRenderer extends BipedRenderer<LutadorEntity, PlayerModel<LutadorEntity>> {
    public LutadorRenderer(EntityRendererManager manager) {
        super(manager, new PlayerModel<>(0.0f, false), 0.5f);
    }

    @Override
    public ResourceLocation getEntityTexture(LutadorEntity e) {
        return new ResourceLocation(DragonBlockC.MODID, "textures/entity/npc/" + e.getSkin() + ".png");
    }
}
