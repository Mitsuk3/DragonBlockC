package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.Mechas;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;

/** Desenha o cabelo feito no editor (ver {@link Mechas}) e a aureola, tudo com um cubo de 1 pixel esticado. */
public class CabeloProprio extends Model {
    private static final Map<String, int[][]> LIDOS = new HashMap<>();
    private static final int SEGMENTOS = 3;
    private static final float[] GROSSURA = {1.0f, 0.78f, 0.45f};
    /** Mecha escolhida no editor, -1 fora dele. */
    static int destaque = -1;
    private final ModelRenderer cubo;

    public CabeloProprio() {
        super(RenderType::getEntityCutoutNoCull);
        textureWidth = 64;
        textureHeight = 32;
        cubo = new ModelRenderer(this);
        cubo.addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, 0.0f);
    }

    private static int[][] mechas(String codigo) {
        if (LIDOS.size() > 200) LIDOS.clear();
        return LIDOS.computeIfAbsent(codigo, Mechas::ler);
    }

    /** Medidas em pixels do modelo; a pilha ja esta na cabeca. */
    private void caixa(MatrixStack pilha, IVertexBuilder v, int luz, int camada, float x, float y, float z, float l, float a, float p, int cor, float tom) {
        pilha.push();
        pilha.translate(x / 16, y / 16, z / 16);
        pilha.scale(l, a, p);
        cubo(pilha, v, luz, camada, cor, tom);
        pilha.pop();
    }

    private void cubo(MatrixStack pilha, IVertexBuilder v, int luz, int camada, int cor, float tom) {
        cubo.render(pilha, v, luz, camada, ((cor >> 16) & 255) / 255f * tom, ((cor >> 8) & 255) / 255f * tom, (cor & 255) / 255f * tom, 1.0f);
    }

    /** estado: 0 normal, 1 arrepiado (Super Saiyajin), 2 longo nas costas (SSJ3 e SSJ4). */
    void cabelo(String codigo, int estado, MatrixStack pilha, IVertexBuilder v, int luz, int camada, int cor) {
        int[][] m = mechas(codigo);
        boolean topo = false, tras = false;
        for (int i = 0; i < 16; i++) { topo |= m[Mechas.inicio(Mechas.TOPO) + i][0] > 0; tras |= m[Mechas.inicio(Mechas.TRAS) + i][0] > 0; }
        // Base rente a cabeca, para o couro cabeludo nao aparecer entre as mechas.
        if (topo) caixa(pilha, v, luz, camada, 0, -7.1f, 0.35f, 8.3f, 2.2f, 7.7f, cor, 0.85f);
        if (tras) caixa(pilha, v, luz, camada, 0, -4.3f, 2.5f, 8.25f, 4.4f, 3.3f, cor, 0.82f);

        for (int f = 0; f < Mechas.FACES; f++) for (int l = 0; l < Mechas.LINHAS[f]; l++) for (int c = 0; c < Mechas.COLUNAS[f]; c++) {
            int i = Mechas.indice(f, c, l);
            int[] a = m[i];
            if (a[Mechas.COMPRIMENTO] == 0) {
                if (i != destaque) continue;
            }
            float x, y, z, nx = 0, ny = 0, nz = 0;
            switch (f) {
                case Mechas.TOPO: x = -3 + c * 2; y = -8; z = -3 + l * 2; ny = -1; break;
                case Mechas.FRENTE: x = -3 + c * 2; y = -7.5f; z = -4; nz = -1; break;
                case Mechas.TRAS: x = -3 + c * 2; y = -7 + l * 1.9f; z = 4; nz = 1; break;
                default: nx = f == Mechas.ESQUERDA ? 1 : -1; x = nx * 4; y = -7 + l * 1.9f; z = -1.5f + c * 2.2f;
            }
            float compr = Math.max(0.6f, a[Mechas.COMPRIMENTO] * 0.9f), ergue = (a[Mechas.INCLINA] - 8) / 8f * (f == Mechas.TOPO ? 90 : 100);
            float curva = (a[Mechas.CURVA] - 8) / 8f * 35, lado = (a[Mechas.LADO] - 8) / 8f * 1.4f;
            if (estado > 0) {
                compr = compr * 1.35f + 1;
                ergue = f == Mechas.TOPO ? ergue * 0.5f : MathHelper.lerp(0.55f, ergue, 65);
                if (estado == 2 && f == Mechas.TRAS) { compr = Math.max(compr * 2, 15); ergue = -45 - l * 10; curva = -8; }
            }
            float larg = 0.9f + a[Mechas.LARGURA] * 0.45f, passo = compr / SEGMENTOS, tom = 0.88f + (i * 7 % 5) * 0.03f;
            for (int s = 0; s < SEGMENTOS; s++) {
                double e = Math.toRadians(ergue + curva * s), co = Math.cos(e), se = Math.sin(e);
                // normal da face + "para cima" (na face de cima, para tras) + lado
                double dx = nx * co, dy = ny * co, dz = nz * co;
                if (f == Mechas.TOPO) dz += se; else dy -= se;
                if (nx != 0) dz += lado; else dx += lado;
                double n = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (n < 1e-4) continue;
                dx /= n; dy /= n; dz /= n;
                double queda = Math.acos(MathHelper.clamp(-dy, -1, 1)), giro = Math.sqrt(dx * dx + dz * dz) < 0.05 ? Math.atan2(nx, nz) : Math.atan2(dx, dz);
                pilha.push();
                pilha.translate((x + dx * passo / 2) / 16, (y + dy * passo / 2) / 16, (z + dz * passo / 2) / 16);
                pilha.rotate(Vector3f.YP.rotation((float) giro));
                pilha.rotate(Vector3f.XP.rotation((float) -queda));
                pilha.scale(larg * GROSSURA[s], passo + 0.35f, larg * GROSSURA[s] * 0.75f);
                cubo(pilha, v, luz, camada, i == destaque ? 0xFF40FF : cor, i == destaque ? 1 : tom);
                pilha.pop();
                x += dx * passo; y += dy * passo; z += dz * passo;
            }
        }
    }

    void aureola(MatrixStack pilha, IVertexBuilder v, int camada, float idade) {
        pilha.push();
        pilha.translate(0, (-13 + MathHelper.sin(idade * 0.07f) * 0.4f) / 16, 0);
        for (int i = 0; i < 12; i++) {
            pilha.push();
            pilha.rotate(Vector3f.YP.rotationDegrees(i * 30));
            caixa(pilha, v, CamadaPersonagem.LUZ_MAXIMA, camada, 0, 0, 3.6f, 2.1f, 0.8f, 0.9f, 0xFFE860, 1);
            pilha.pop();
        }
        pilha.pop();
    }

    @Override
    public void render(MatrixStack pilha, IVertexBuilder v, int luz, int camada, float r, float g, float b, float a) { }
}
