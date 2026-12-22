package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Nucleo claro e brilho colorido por fora; raios ganham um feixe da origem ate a ponta. */
public class KiRenderer extends EntityRenderer<KiEntity> {
    private static final ResourceLocation BRANCO = new ResourceLocation(DragonBlockC.MODID, "textures/entity/branco.png");
    private final Cubo cubo = new Cubo();

    public KiRenderer(EntityRendererManager m) { super(m); }

    @Override
    public void render(KiEntity e, float yaw, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz) {
        Tecnica t = e.tecnica();
        float r = (float) t.raio, giro = (e.ticksExisted + parcial) * 18;
        float cr = ((e.cor() >> 16) & 255) / 255f, cg = ((e.cor() >> 8) & 255) / 255f, cb = (e.cor() & 255) / 255f;

        if (t.forma == Tecnica.Forma.DISCO) {
            for (int i = 0; i < 4; i++) {
                pilha.push();
                pilha.rotate(Vector3f.YP.rotationDegrees(giro * 2 + i * 22.5f));
                camadas(pilha, buffer, r * 1.4f, 0.05f, r * 1.4f, cr, cg, cb);
                pilha.pop();
            }
            return;
        }
        if (t.forma == Tecnica.Forma.RAIO) {
            Vec3d agora = new Vec3d(MathHelper.lerp(parcial, e.lastTickPosX, e.getPosX()), MathHelper.lerp(parcial, e.lastTickPosY, e.getPosY()),
                    MathHelper.lerp(parcial, e.lastTickPosZ, e.getPosZ()));
            Vec3d fio = e.origem().subtract(agora);
            double comp = fio.length();
            if (comp > 0.1 && comp < 200) {
                Vec3d d = fio.normalize();
                pilha.push();
                pilha.translate(fio.x / 2, fio.y / 2, fio.z / 2);
                pilha.rotate(Vector3f.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(d.x, d.z))));
                pilha.rotate(Vector3f.XP.rotationDegrees((float) -Math.toDegrees(Math.asin(d.y))));
                pilha.rotate(Vector3f.ZP.rotationDegrees(giro));
                camadas(pilha, buffer, r * 1.1f, r * 1.1f, (float) comp, cr, cg, cb);
                pilha.pop();
            }
        }
        for (int i = 0; i < 3; i++) { // tres cubos girados formam a esfera
            pilha.push();
            pilha.rotate(Vector3f.YP.rotationDegrees(giro + i * 30));
            pilha.rotate(Vector3f.XP.rotationDegrees(i * 45 + giro * 0.5f));
            float s = r * 1.5f;
            camadas(pilha, buffer, s, s, s, cr, cg, cb);
            pilha.pop();
        }
    }

    private void camadas(MatrixStack pilha, IRenderTypeBuffer buffer, float x, float y, float z, float r, float g, float b) {
        caixa(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), x * 0.6f, y * 0.6f, z, 0.6f + r * 0.4f, 0.6f + g * 0.4f, 0.6f + b * 0.4f);
        caixa(pilha, buffer.getBuffer(RenderType.getEyes(BRANCO)), x, y, z * 1.01f, r * 0.45f, g * 0.45f, b * 0.45f);
        caixa(pilha, buffer.getBuffer(RenderType.getEyes(BRANCO)), x * 1.35f, y * 1.35f, z * 1.02f, r * 0.2f, g * 0.2f, b * 0.2f);
    }

    private void caixa(MatrixStack pilha, IVertexBuilder v, float x, float y, float z, float r, float g, float b) {
        pilha.push();
        pilha.scale(x, y, z);
        cubo.render(pilha, v, CamadaPersonagem.LUZ_MAXIMA, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        pilha.pop();
    }

    @Override
    public ResourceLocation getEntityTexture(KiEntity e) { return BRANCO; }

    /** Cubo de 1 bloco centrado na origem. */
    private static class Cubo extends Model {
        private final ModelRenderer c;

        Cubo() {
            super(RenderType::getEntityCutoutNoCull);
            textureWidth = 64;
            textureHeight = 32;
            c = new ModelRenderer(this);
            c.setTextureOffset(0, 0);
            c.addBox(-8.0f, -8.0f, -8.0f, 16.0f, 16.0f, 16.0f, 0.0f);
        }

        @Override
        public void render(MatrixStack pilha, IVertexBuilder v, int luz, int sobreposicao, float r, float g, float b, float a) {
            c.render(pilha, v, luz, sobreposicao, r, g, b, a);
        }
    }
}
