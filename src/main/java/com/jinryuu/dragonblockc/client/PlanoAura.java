package com.jinryuu.dragonblockc.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;

/** A chama da aura original: um plano de 20x20 pixels com a base no chao, a 8 pixels do corpo. */
class PlanoAura extends Model {
    private final ModelRenderer plano;

    PlanoAura() {
        super(RenderType::getEyes);
        textureWidth = 64;
        textureHeight = 32;
        plano = new ModelRenderer(this);
        plano.setTextureOffset(0, 0);
        plano.addBox(-10.0f, -20.0f, -8.0f, 20.0f, 20.0f, 0.0f, 0.0f);
        plano.rotateAngleX = -0.08f;
    }

    @Override
    public void render(MatrixStack pilha, IVertexBuilder buffer, int luz, int sobreposicao, float r, float g, float b, float a) {
        plano.render(pilha, buffer, luz, sobreposicao, r, g, b, a);
    }
}
