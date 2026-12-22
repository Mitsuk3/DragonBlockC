package com.jinryuu.dragonblockc.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.Matrix3f;
import net.minecraft.client.renderer.Matrix4f;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Formas feitas de cubinhos, com textura de 16 pixels por bloco: a cara do Minecraft classico. */
public class Voxel {
    /** Direcoes: +x -x +y -y +z -z. */
    private static final int[][] D = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    /** Sombra fixa de cada lado, como nos blocos do jogo. A luz do mundo nao mexe com poder de ki. */
    private static final float[] TOM = {0.84f, 0.84f, 1.0f, 0.7f, 0.92f, 0.92f};
    /** Normal "para cima" antes dos giros do poder: deixa todas as faces na claridade maxima. */
    private static Matrix3f cima;
    private static final Map<Integer, int[]> BOLAS = new HashMap<>(), DISCOS = new HashMap<>();

    private interface Cheio { boolean em(int x, int y, int z); }

    static void comecar(MatrixStack p) { cima = p.getLast().getNormal(); }

    /** So as faces de fora, em lotes de {x, y, z, direcao}. k = raio em cubinhos. */
    private static int[] casca(int k, int altura, Cheio c) {
        List<Integer> l = new ArrayList<>();
        for (int x = -k; x < k; x++) for (int y = -altura; y < altura; y++) for (int z = -k; z < k; z++) {
            if (!c.em(x, y, z)) continue;
            for (int d = 0; d < 6; d++) {
                if (y + D[d][1] >= -altura && y + D[d][1] < altura && c.em(x + D[d][0], y + D[d][1], z + D[d][2])) continue;
                l.add(x); l.add(y); l.add(z); l.add(d);
            }
        }
        int[] r = new int[l.size()];
        for (int i = 0; i < r.length; i++) r[i] = l.get(i);
        return r;
    }

    private static boolean dentro(double x, double y, double z, double r) { return (x + 0.5) * (x + 0.5) + (y + 0.5) * (y + 0.5) + (z + 0.5) * (z + 0.5) <= r * r; }

    /** Bola de cubinhos; quanto maior, mais cubinhos. */
    static void bola(MatrixStack p, IVertexBuilder v, double raio, int cor, float alfa, float rola) {
        int k = Math.max(2, Math.min(6, (int) Math.round(raio * 4)));
        desenhar(p, v, BOLAS.computeIfAbsent(k, n -> casca(n, n, (x, y, z) -> dentro(x, y, z, n + 0.15))), (float) (raio / k), (float) (raio / k), cor, alfa, rola);
    }

    /** Serra redonda de um cubinho de altura. */
    static void disco(MatrixStack p, IVertexBuilder v, double raio, double grossura, int cor, float alfa, float rola) {
        int k = Math.max(4, Math.min(8, (int) Math.round(raio * 6)));
        desenhar(p, v, DISCOS.computeIfAbsent(k, n -> casca(n, 1, (x, y, z) -> dentro(x, -0.5, z, n + 0.15))), (float) (raio / k), (float) (grossura / 2), cor, alfa, rola);
    }

    private static void desenhar(MatrixStack p, IVertexBuilder v, int[] f, float l, float a, int cor, float alfa, float rola) {
        for (int i = 0; i < f.length; i += 4) {
            float x = f[i] * l, y = f[i + 1] * a, z = f[i + 2] * l;
            face(p, v, f[i + 3], x, y, z, x + l, y + a, z + l, cor, alfa, rola);
        }
    }

    /** Caixa inteira. */
    static void caixa(MatrixStack p, IVertexBuilder v, float x0, float y0, float z0, float x1, float y1, float z1, int cor, float alfa, float rola) {
        for (int d = 0; d < 6; d++) face(p, v, d, x0, y0, z0, x1, y1, z1, cor, alfa, rola);
    }
    static void cubo(MatrixStack p, IVertexBuilder v, float x, float y, float z, float l, int cor, float alfa) {
        float m = l / 2;
        caixa(p, v, x - m, y - m, z - m, x + m, y + m, z + m, cor, alfa, 0);
    }

    /** Coluna quadrada no eixo z, sem as tampas; a textura corre ao longo dela, como no raio do sinalizador. */
    static void coluna(MatrixStack p, IVertexBuilder v, float meia, float comprimento, int cor, float alfa, float corre) {
        for (int d = 0; d < 4; d++) face(p, v, d, -meia, -meia, 0, meia, meia, comprimento, cor, alfa, corre);
    }

    /** As coordenadas da textura sao as do proprio bloco: 1 bloco = 16 pixels, em qualquer tamanho. */
    private static void face(MatrixStack p, IVertexBuilder v, int d, float x0, float y0, float z0, float x1, float y1, float z1, int cor, float alfa, float rola) {
        Matrix4f m = p.getLast().getMatrix();
        float t = TOM[d] / 255f, r = ((cor >> 16) & 255) * t, g = ((cor >> 8) & 255) * t, b = (cor & 255) * t;
        float[][] c;
        switch (d) {
            case 0: c = new float[][]{{x1, y0, z0, z0, y0}, {x1, y1, z0, z0, y1}, {x1, y1, z1, z1, y1}, {x1, y0, z1, z1, y0}}; break;
            case 1: c = new float[][]{{x0, y0, z1, z1, y0}, {x0, y1, z1, z1, y1}, {x0, y1, z0, z0, y1}, {x0, y0, z0, z0, y0}}; break;
            case 2: c = new float[][]{{x0, y1, z0, z0, x0}, {x0, y1, z1, z1, x0}, {x1, y1, z1, z1, x1}, {x1, y1, z0, z0, x1}}; break;
            case 3: c = new float[][]{{x0, y0, z1, z1, x0}, {x0, y0, z0, z0, x0}, {x1, y0, z0, z0, x1}, {x1, y0, z1, z1, x1}}; break;
            case 4: c = new float[][]{{x1, y0, z1, x1, y0}, {x1, y1, z1, x1, y1}, {x0, y1, z1, x0, y1}, {x0, y0, z1, x0, y0}}; break;
            default: c = new float[][]{{x0, y0, z0, x0, y0}, {x0, y1, z0, x0, y1}, {x1, y1, z0, x1, y1}, {x1, y0, z0, x1, y0}};
        }
        for (float[] q : c) {
            v.pos(m, q[0], q[1], q[2]).color(r, g, b, alfa).tex(q[3] + rola, q[4]).overlay(OverlayTexture.NO_OVERLAY).lightmap(CamadaPersonagem.LUZ_MAXIMA).normal(cima, 0, 1, 0).endVertex();
        }
    }
}
