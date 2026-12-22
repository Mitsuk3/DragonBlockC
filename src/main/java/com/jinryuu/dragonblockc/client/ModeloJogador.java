package com.jinryuu.dragonblockc.client;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;

/** Modelo normal do jogador com as poses do mod por cima. */
public class ModeloJogador extends PlayerModel<AbstractClientPlayerEntity> {
    public ModeloJogador(boolean bracosFinos) { super(0.0f, bracosFinos); }

    @Override
    public void setRotationAngles(AbstractClientPlayerEntity j, float passo, float forcaPasso, float idade, float yaw, float pitch) {
        super.setRotationAngles(j, passo, forcaPasso, idade, yaw, pitch);
        Poses.aplicar(this, j, idade, pitch);
        bipedLeftLegwear.copyModelAngles(bipedLeftLeg);
        bipedRightLegwear.copyModelAngles(bipedRightLeg);
        bipedLeftArmwear.copyModelAngles(bipedLeftArm);
        bipedRightArmwear.copyModelAngles(bipedRightArm);
        bipedBodyWear.copyModelAngles(bipedBody);
    }
}
