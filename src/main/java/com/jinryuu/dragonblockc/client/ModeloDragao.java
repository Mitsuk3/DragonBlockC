package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragaoEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Monta o modelo original do dragao a partir da tabela em {@link DragaoGeometria}. */
public class ModeloDragao extends EntityModel<DragaoEntity> {
    private final ModelRenderer[] pecas;
    private final ModelRenderer[] raizes;
    private final float[] giroZ;
    private final int corpoDe, corpoAte;
    private final float subir;

    /** corpoDe..corpoAte: pecas encadeadas do corpo que ondulam (-1 = nenhuma). subir: deslocamento em blocos (negativo sobe). */
    public ModeloDragao(int larguraTex, int alturaTex, float[][][] dados, int[] idRaizes, int corpoDe, int corpoAte, float subir) {
        textureWidth = larguraTex;
        textureHeight = alturaTex;
        this.corpoDe = corpoDe; this.corpoAte = corpoAte; this.subir = subir;
        pecas = new ModelRenderer[dados.length];
        giroZ = new float[dados.length];
        for (int i = 0; i < dados.length; i++) {
            float[] t = dados[i][0];
            ModelRenderer m = new ModelRenderer(this);
            m.setRotationPoint(t[0], t[1], t[2]);
            m.rotateAngleX = t[3]; m.rotateAngleY = t[4]; m.rotateAngleZ = t[5];
            giroZ[i] = t[5];
            for (int k = 2; k < dados[i].length; k++) {
                float[] c = dados[i][k];
                m.setTextureOffset((int) c[0], (int) c[1]);
                m.mirror = c[9] != 0;
                m.addBox(c[2], c[3], c[4], c[5], c[6], c[7], c[8]);
            }
            pecas[i] = m;
        }
        for (int i = 0; i < dados.length; i++) for (float filho : dados[i][1]) pecas[i].addChild(pecas[(int) filho]);
        raizes = new ModelRenderer[idRaizes.length];
        for (int i = 0; i < raizes.length; i++) raizes[i] = pecas[idRaizes[i]];
    }

    @Override
    public void setRotationAngles(DragaoEntity e, float passo, float forcaPasso, float idade, float yawCabeca, float pitchCabeca) {
        for (int i = corpoDe; i >= 0 && i <= corpoAte; i++) {
            pecas[i].rotateAngleZ = giroZ[i] + MathHelper.sin(idade * 0.05f + i * 0.6f) * 0.03f;
        }
    }

    @Override
    public void render(MatrixStack pilha, IVertexBuilder buffer, int luz, int sobreposicao, float r, float g, float b, float a) {
        pilha.push();
        pilha.translate(0.0, subir, 0.0);
        for (ModelRenderer m : raizes) m.render(pilha, buffer, luz, sobreposicao, r, g, b, a);
        pilha.pop();
    }
}
