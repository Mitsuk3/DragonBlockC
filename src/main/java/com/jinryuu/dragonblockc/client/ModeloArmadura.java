package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;

/** Armaduras e gis: o jogo recalcula os angulos delas a parte, entao as poses entram aqui tambem. */
public class ModeloArmadura extends BipedModel<AbstractClientPlayerEntity> {
    private final ModelRenderer busto;

    public ModeloArmadura(float folga) {
        super(folga);
        busto = new ModelRenderer(this);
        busto.setTextureOffset(17, 18);
        busto.addBox(-4, 2.27f, -1, 8, 3, 3, folga * 0.6f);
        bipedBody.addChild(busto);
    }

    @Override
    public void setRotationAngles(AbstractClientPlayerEntity j, float passo, float forcaPasso, float idade, float yaw, float pitch) {
        super.setRotationAngles(j, passo, forcaPasso, idade, yaw, pitch);
        Poses.aplicar(this, j, idade, pitch);
        Visual v = ClienteEstado.VISUAIS.get(j.getUniqueID());
        busto.showModel = v != null && CamadaPersonagem.feminino(v);
        if (busto.showModel) busto.rotateAngleX = CamadaPersonagem.inclinaBusto(v.feminino);
    }
}
