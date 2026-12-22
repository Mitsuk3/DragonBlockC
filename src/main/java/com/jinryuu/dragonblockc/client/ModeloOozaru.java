package com.jinryuu.dragonblockc.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * Oozaru do addon "DBC Oozaru Remodel" (1.7.10), portado: mandibula articulada, presas, bracos grandes,
 * cauda de seis pecas e armadura saiyajin opcional. Textura 128x128, chao em y = 24.
 */
public class ModeloOozaru extends Model {
    private final ModelRenderer corpo, cabeca, mandibula, bracoE, antebracoE, bracoD, antebracoD, pernaE, canelaE, pernaD, canelaD;
    private final ModelRenderer[] cauda = new ModelRenderer[6], armadura;
    /** Preenchidos antes de cada desenho. */
    float golpe, rugido;
    boolean agachado, comArmadura;

    private ModelRenderer peca(ModelRenderer pai, int u, int v, float px, float py, float pz, float x, float y, float z, int l, int a, int p, boolean espelho) {
        ModelRenderer m = new ModelRenderer(this);
        m.setTextureOffset(u, v);
        m.mirror = espelho;
        m.setRotationPoint(px, py, pz);
        m.addBox(x, y, z, l, a, p, 0.0f);
        if (pai != null) pai.addChild(m);
        return m;
    }

    public ModeloOozaru() {
        super(RenderType::getEntityCutoutNoCull);
        textureWidth = 128;
        textureHeight = 128;
        corpo = peca(null, 0, 0, 0, 6, 0, -7, -8, -4, 14, 9, 9, false);
        peca(corpo, 48, 0, 0, 0, 0, -5.5f, 1, -3.5f, 11, 6, 7, false);     // barriga
        peca(corpo, 86, 0, 0, 0, 0, -6, -7, -5, 12, 6, 2, false);          // peito
        peca(corpo, 0, 20, 0, 0, 0, -6, -9.5f, -2, 12, 4, 7, false);       // corcova

        ModelRenderer ombroE = peca(corpo, 0, 82, 7, -8.5f, 0.5f, -1, -1.5f, -4, 7, 3, 8, false), ombroD = peca(corpo, 0, 82, -7, -8.5f, 0.5f, -6, -1.5f, -4, 7, 3, 8, true);
        ombroE.rotateAngleZ = -0.18f; ombroD.rotateAngleZ = 0.18f;
        ModelRenderer frente = peca(corpo, 32, 82, 0, 6, -4, -5, 0, -0.5f, 10, 5, 1, false);
        frente.rotateAngleX = -0.12f;
        ModelRenderer ladoE = peca(corpo, 56, 82, 6, 6, 0, -0.5f, 0, -3.5f, 1, 5, 7, false), ladoD = peca(corpo, 56, 82, -6, 6, 0, -0.5f, 0, -3.5f, 1, 5, 7, true);
        ladoE.rotateAngleZ = -0.15f; ladoD.rotateAngleZ = 0.15f;
        armadura = new ModelRenderer[]{ombroE, ombroD, frente, ladoE, ladoD,
                peca(corpo, 74, 82, 3.5f, -9.2f, 0.5f, -1.5f, -0.5f, -4.5f, 3, 2, 9, false), peca(corpo, 74, 82, -3.5f, -9.2f, 0.5f, -1.5f, -0.5f, -4.5f, 3, 2, 9, true)};

        cabeca = peca(corpo, 40, 20, 0, -9, -2, -5, -8, -5, 10, 8, 9, false);
        peca(cabeca, 80, 20, 0, 0, 0, -5.5f, -7.2f, -6, 11, 2, 3, false);  // testa
        peca(cabeca, 80, 27, 0, 0, 0, -3.5f, -4.5f, -9.2f, 7, 4, 5, false); // focinho
        peca(cabeca, 0, 33, 0, 0, 0, -4, -10, -3.5f, 8, 2, 7, false);
        peca(cabeca, 32, 39, 0, 0, 0, -5, -7, 3, 10, 6, 3, false);
        ModelRenderer orelhaE = peca(cabeca, 60, 39, 4.8f, -5, -0.5f, 0, -2, -1, 3, 4, 2, false), orelhaD = peca(cabeca, 60, 39, -4.8f, -5, -0.5f, -3, -2, -1, 3, 4, 2, true);
        orelhaE.rotateAngleY = -0.25f; orelhaE.rotateAngleZ = -0.22f; orelhaD.rotateAngleY = 0.25f; orelhaD.rotateAngleZ = 0.22f;
        peca(cabeca, 72, 39, 0, 0, 0, 1.5f, -1, -8.8f, 1, 2, 1, false);
        peca(cabeca, 72, 39, 0, 0, 0, -2.5f, -1, -8.8f, 1, 2, 1, false);
        mandibula = peca(cabeca, 105, 27, 0, -1.2f, -4.2f, -3, 0, -4.5f, 6, 3, 5, false);
        peca(mandibula, 72, 39, 0, 0, 0, 1.2f, -1.2f, -4, 1, 2, 1, false);
        peca(mandibula, 72, 39, 0, 0, 0, -2.2f, -1.2f, -4, 1, 2, 1, false);

        bracoE = peca(corpo, 0, 50, 8, -6, 0, -1, -2, -3, 6, 10, 6, false);
        antebracoE = peca(bracoE, 26, 50, 2, 8, 0, -3, 0, -3, 6, 10, 6, false);
        peca(antebracoE, 52, 50, 0, 0, 0, -3.5f, 7.5f, -3.5f, 7, 4, 7, false);
        bracoD = peca(corpo, 0, 50, -8, -6, 0, -5, -2, -3, 6, 10, 6, true);
        antebracoD = peca(bracoD, 26, 50, -2, 8, 0, -3, 0, -3, 6, 10, 6, true);
        peca(antebracoD, 52, 50, 0, 0, 0, -3.5f, 7.5f, -3.5f, 7, 4, 7, true);

        pernaE = peca(null, 82, 50, 4, 13, 0, -3, 0, -3, 6, 6, 6, false);
        canelaE = peca(pernaE, 108, 50, 0, 6, 0, -2.5f, 0, -2.5f, 5, 5, 5, false);
        peca(canelaE, 0, 68, 0, 0, 0, -3, 3, -5, 6, 2, 8, false);
        pernaD = peca(null, 82, 50, -4, 13, 0, -3, 0, -3, 6, 6, 6, true);
        canelaD = peca(pernaD, 108, 50, 0, 6, 0, -2.5f, 0, -2.5f, 5, 5, 5, true);
        peca(canelaD, 0, 68, 0, 0, 0, -3, 3, -5, 6, 2, 8, true);

        for (int i = 0; i < 6; i++) {
            boolean ponta = i == 5;
            cauda[i] = i == 0 ? peca(corpo, 30, 68, 0, 5.5f, 3.5f, -1.5f, -1.5f, 0, 3, 3, 5, false)
                    : peca(cauda[i - 1], ponta ? 48 : 30, 68, 0, 0, 4.4f, ponta ? -1 : -1.5f, ponta ? -1 : -1.5f, 0, ponta ? 2 : 3, ponta ? 2 : 3, ponta ? 4 : 5, false);
        }
    }

    void animar(float passo, float forca, float idade, float yaw, float pitch) {
        float respira = MathHelper.sin(idade * 0.09f), f = Math.min(forca, 1), anda = MathHelper.cos(passo * 0.6662f) * f, baixa = agachado ? 1 : 0;
        corpo.rotationPointY = 6 + respira * 0.35f + baixa * 2.5f;
        corpo.rotateAngleX = 0.14f + baixa * 0.30f + f * 0.12f - rugido * 0.18f;
        corpo.rotateAngleZ = anda * 0.07f;
        cabeca.rotateAngleY = (float) Math.toRadians(yaw);
        cabeca.rotateAngleX = (float) Math.toRadians(pitch) - corpo.rotateAngleX * 0.5f - rugido * 0.25f;
        mandibula.rotateAngleX = 0.06f + Math.max(0, respira) * 0.05f + rugido * 0.58f;

        float d = anda * 0.95f, e = -anda * 0.95f;
        bracoD.rotateAngleX = -0.22f + d - rugido * 0.45f;
        bracoE.rotateAngleX = -0.22f + e - rugido * 0.45f;
        bracoD.rotateAngleZ = 0.12f + respira * 0.03f + rugido * 0.42f;
        bracoE.rotateAngleZ = -0.12f - respira * 0.03f - rugido * 0.42f;
        antebracoD.rotateAngleX = -0.35f - Math.max(0, -d) * 0.35f;
        antebracoE.rotateAngleX = -0.35f - Math.max(0, -e) * 0.35f;
        corpo.rotateAngleY = 0;
        if (golpe > 0) { // esmaga com o braco direito
            float q = MathHelper.sin(golpe * (float) Math.PI), desce = MathHelper.sin((1 - (1 - golpe) * (1 - golpe)) * (float) Math.PI);
            bracoD.rotateAngleX = -1.85f * q + 0.55f * desce;
            bracoD.rotateAngleZ = 0.25f * q;
            antebracoD.rotateAngleX = -0.45f * q;
            corpo.rotateAngleY = -0.22f * q;
            mandibula.rotateAngleX = Math.max(mandibula.rotateAngleX, 0.35f * q);
        }
        pernaE.rotationPointY = pernaD.rotationPointY = 13 + baixa * 1.5f;
        float le = anda * 0.85f, ld = -le, base = agachado ? 0.25f : 0.08f;
        pernaE.rotateAngleX = le - base;
        pernaD.rotateAngleX = ld - base;
        canelaE.rotateAngleX = 0.12f + Math.max(0, -le) * 0.55f + baixa * 0.35f;
        canelaD.rotateAngleX = 0.12f + Math.max(0, -ld) * 0.55f + baixa * 0.35f;
        for (int i = 0; i < cauda.length; i++) {
            float y = MathHelper.sin(idade * 0.11f - i * 0.65f), x = MathHelper.cos(idade * 0.08f - i * 0.55f);
            cauda[i].rotateAngleX = i == 0 ? -0.35f + x * 0.08f : 0.12f + x * 0.09f;
            cauda[i].rotateAngleY = y * (i == 0 ? 0.20f + f * 0.18f : 0.24f + f * 0.12f);
        }
        for (ModelRenderer m : armadura) m.showModel = comArmadura;
    }

    /** So o tronco e a cabeca, para a passada dos olhos. */
    void olhos(MatrixStack p, IVertexBuilder v, int camada) {
        for (ModelRenderer m : armadura) m.showModel = false;
        corpo.render(p, v, CamadaPersonagem.LUZ_MAXIMA, camada, 1, 1, 1, 1);
    }

    @Override
    public void render(MatrixStack p, IVertexBuilder v, int luz, int camada, float r, float g, float b, float a) {
        corpo.render(p, v, luz, camada, r, g, b, a);
        pernaE.render(p, v, luz, camada, r, g, b, a);
        pernaD.render(p, v, luz, camada, r, g, b, a);
    }
}
