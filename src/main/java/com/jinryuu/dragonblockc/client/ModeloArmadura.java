package com.jinryuu.dragonblockc.client;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.BipedModel;

/** Armaduras e gis: o jogo recalcula os angulos delas a parte, entao as poses entram aqui tambem. */
public class ModeloArmadura extends BipedModel<AbstractClientPlayerEntity> {
    public ModeloArmadura(float folga) { super(folga); }

    @Override
    public void setRotationAngles(AbstractClientPlayerEntity j, float passo, float forcaPasso, float idade, float yaw, float pitch) {
        super.setRotationAngles(j, passo, forcaPasso, idade, yaw, pitch);
        Poses.aplicar(this, j, idade, pitch);
    }
}
