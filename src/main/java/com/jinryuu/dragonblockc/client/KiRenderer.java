package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ki.Golpe;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Poderes em estilo classico: nucleo solido de cubinhos, casca translucida como a do slime, feixe quadrado como o do sinalizador
 * e animacao em passos, com textura de pixels. Nada de brilho borrado.
 */
public class KiRenderer extends EntityRenderer<KiEntity> {
    private static final int QUADROS = 4;
    private static final ResourceLocation[][] TEXTURAS = new ResourceLocation[Golpe.Estilo.values().length][QUADROS];
    static {
        for (Golpe.Estilo e : Golpe.Estilo.values()) for (int i = 0; i < QUADROS; i++) {
            TEXTURAS[e.ordinal()][i] = new ResourceLocation(DragonBlockC.MODID, "textures/entity/ki/" + e.name().toLowerCase(java.util.Locale.ROOT) + "_" + i + ".png");
        }
    }

    public KiRenderer(EntityRendererManager m) { super(m); }

    private static ResourceLocation textura(Golpe g, int idade) { return TEXTURAS[g.estilo.ordinal()][idade / 2 % QUADROS]; }

    @Override
    public void render(KiEntity e, float yaw, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz) {
        Golpe g = e.golpe();
        LivingEntity dono = e.dono();
        Vec3d agora = new Vec3d(MathHelper.lerp(parcial, e.lastTickPosX, e.getPosX()), MathHelper.lerp(parcial, e.lastTickPosY, e.getPosY()), MathHelper.lerp(parcial, e.lastTickPosZ, e.getPosZ()));
        boolean solto = e.estaSolto();
        pilha.push();
        if (dono != null && (!solto || g.noCorpo())) { // preso ao corpo: segue o dono a cada quadro, sem atraso de rede
            Vec3d d = KiEntity.saida(dono, g, KiEntity.escala(dono), solto, parcial, 0).subtract(agora);
            pilha.translate(d.x, d.y, d.z);
        }
        if (solto && !g.raioContinuo() && !g.noCorpo()) rastro(pilha, buffer, g, e.ticksExisted, new Vec3d(e.getPosX() - e.lastTickPosX, e.getPosY() - e.lastTickPosY, e.getPosZ() - e.lastTickPosZ));
        desenhar(pilha, buffer, g, e.ticksExisted, e.tamanho(parcial), solto, solto ? caminho(e, agora) : null, dono == null ? 1 : KiEntity.escala(dono));
        pilha.pop();
    }

    /** Cauda de cubos que encolhe e some atras do poder. */
    private static void rastro(MatrixStack pilha, IRenderTypeBuffer buffer, Golpe g, int idade, Vec3d d) {
        double v = d.length();
        if (v < 0.05) return;
        float r = (float) g.raio;
        int n = (int) Math.min(9, Math.min(idade + 1, 4 + v * 2));
        double passo = Math.max(r * 0.55, v * 0.45);
        Vec3d q = d.scale(-passo / v);
        IVertexBuilder b = buffer.getBuffer(RenderType.getEntityTranslucent(textura(g, idade)));
        Voxel.comecar(pilha);
        for (int i = n; i >= 1; i--) {
            float f = 1 - i / (n + 1f);
            pilha.push();
            pilha.translate(q.x * i, q.y * i, q.z * i);
            pilha.rotate(Vector3f.YP.rotationDegrees(idade * 14 + i * 40));
            if (g.tipo == Golpe.Tipo.DISCO) Voxel.disco(pilha, b, r * f, 0.03, g.cor, 0.35f * f, 0); else Voxel.bola(pilha, b, r * f * 0.95, g.cor, 0.45f * f, 0);
            pilha.pop();
        }
        for (int i = 0; i < 7; i++) { // pixels soltos
            double t = (idade * 0.3 + i * 0.37) % 1 * (n + 2), a = i * 2.4 + idade * 0.4;
            Voxel.cubo(pilha, b, (float) (q.x * t + Math.cos(a) * r * 0.8), (float) (q.y * t + Math.sin(a) * r * 0.8), (float) (q.z * t + Math.sin(a * 1.7) * r * 0.8), 0.07f, g.corNucleo(), 0.8f);
        }
    }

    /** Pontos do raio, da mao ate a ponta, em relacao a ponta. */
    private static List<Vec3d> caminho(KiEntity e, Vec3d agora) {
        if (!e.golpe().raioContinuo()) return null;
        List<Vec3d> l = new ArrayList<>();
        if (e.rastro.size() > 1) {
            for (int i = 0; i < e.rastro.size() - 1; i++) l.add(e.rastro.get(i).subtract(agora));
        } else l.add(e.origem().subtract(agora));
        l.add(Vec3d.ZERO);
        return l;
    }

    /**
     * Usado tambem pela previa do criador de tecnicas. tam vai de 0 a 1 durante a carga (e no crescimento da explosao).
     * Sao duas passadas inteiras, nucleo e depois casca: o jogo so mantem um lote de desenho aberto por vez.
     */
    static void desenhar(MatrixStack pilha, IRenderTypeBuffer buffer, Golpe g, int idade, float tam, boolean solto, List<Vec3d> caminho, double escala) {
        passada(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(textura(g, idade))), false, g, idade, tam, solto, caminho, (float) escala);
        passada(pilha, buffer.getBuffer(RenderType.getEntityTranslucent(textura(g, idade + 2))), true, g, idade, tam, solto, caminho, (float) escala);
    }

    private static void passada(MatrixStack pilha, IVertexBuilder v, boolean casca, Golpe g, int idade, float tam, boolean solto, List<Vec3d> caminho, float escala) {
        Voxel.comecar(pilha);
        float r = (float) g.raio * tam, passo = idade / 2 * 22.5f, corre = -(idade % 16) / 4f;
        int cor = casca ? g.cor : g.corNucleo();
        if (!casca && !solto && !g.noCorpo()) particulas(pilha, v, idade, Math.max(0.35f, r), g.cor);
        switch (g.tipo) {
            case DISCO:
                pilha.push();
                pilha.rotate(Vector3f.YP.rotationDegrees(passo * 2));
                if (casca) Voxel.disco(pilha, v, r * 1.25, 0.045, cor, 0.6f, 0); else Voxel.disco(pilha, v, r * 0.8, 0.07, cor, 1, 0);
                pilha.pop();
                return;
            case ESCUDO:
                if (casca) Voxel.bola(pilha, v, solto ? r * escala : r * 0.4f, cor, 0.32f, 0);
                return;
            case EXPLOSAO:
                if (casca) Voxel.bola(pilha, v, solto ? r : Math.max(0.6f, r * 0.25f), cor, 0.45f, 0);
                else if (solto) Voxel.bola(pilha, v, r * 0.55, cor, 1, 0);
                return;
            default: break;
        }
        if (caminho != null) for (int i = 1; i < caminho.size(); i++) trecho(pilha, v, casca, g, caminho.get(i - 1), caminho.get(i), r, idade, corre, i == 1);
        float bola = g.tipo == Golpe.Tipo.LASER ? Math.max(0.12f, r * 1.4f) : g.tipo == Golpe.Tipo.ESPIRAL ? r * 1.3f : g.tipo == Golpe.Tipo.ONDA && solto ? r * 1.25f : r;
        pilha.push();
        pilha.rotate(Vector3f.YP.rotationDegrees(passo));
        Voxel.bola(pilha, v, casca ? bola : bola * 0.72, cor, casca ? 0.5f : 1, 0);
        pilha.pop();
    }

    /** Pedaco reto do feixe entre dois pontos. */
    private static void trecho(MatrixStack pilha, IVertexBuilder v, boolean casca, Golpe g, Vec3d a, Vec3d b, float r, int idade, float corre, boolean primeiro) {
        Vec3d d = b.subtract(a);
        float comp = (float) d.length();
        if (comp < 0.05f || comp > 220) return;
        d = d.scale(1 / comp);
        pilha.push();
        pilha.translate(a.x, a.y, a.z);
        pilha.rotate(Vector3f.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(d.x, d.z))));
        pilha.rotate(Vector3f.XP.rotationDegrees((float) -Math.toDegrees(Math.asin(MathHelper.clamp(d.y, -1, 1)))));
        if (casca) {
            Voxel.coluna(pilha, v, r, comp, g.cor, 0.45f, corre * 1.5f);
            if (primeiro) Voxel.bola(pilha, v, r * 1.15, g.cor, 0.5f, 0);
            if (g.tipo == Golpe.Tipo.ONDA) { // aneis quadrados que correm pelo feixe
                float espaco = Math.max(1.5f, r * 3);
                for (float z = idade % 8 / 8f * espaco; z < comp && z < 60; z += espaco) Voxel.caixa(pilha, v, -r * 1.3f, -r * 1.3f, z, r * 1.3f, r * 1.3f, z + 0.25f, g.cor, 0.4f, 0);
            }
        } else {
            Voxel.coluna(pilha, v, r * (g.tipo == Golpe.Tipo.ONDA ? 0.6f : 0.55f), comp, g.corNucleo(), 1, corre);
            if (g.tipo == Golpe.Tipo.ESPIRAL) { // cubinhos dando voltas no feixe
                float volta = r * 1.9f, cubo = Math.max(0.09f, r * 0.6f);
                for (float z = 0; z < comp && z < 60; z += cubo * 1.1f) {
                    double x = z * 2.6 / Math.max(0.4, r * 2) - idade / 2 * 0.785;
                    Voxel.cubo(pilha, v, (float) Math.cos(x) * volta, (float) Math.sin(x) * volta, z, cubo, g.cor, 1);
                }
            }
        }
        pilha.pop();
    }

    /** Pixels que vem de fora e somem na bola que carrega. */
    private static void particulas(MatrixStack pilha, IVertexBuilder v, int idade, float r, int cor) {
        for (int i = 0; i < 9; i++) {
            float f = 1 - (idade + i * 3) % 12 / 12f; // de longe para perto, em 12 passos
            double a = i * 2.4 + (idade + i * 3) / 12 * 1.3, h = Math.sin(i * 1.7 + (idade + i * 3) / 12) * 1.2;
            float d = r + f * (0.5f + r);
            Voxel.cubo(pilha, v, (float) (Math.cos(a) * Math.cos(h)) * d, (float) Math.sin(h) * d, (float) (Math.sin(a) * Math.cos(h)) * d, 0.0625f, cor, 1);
        }
    }

    @Override
    public ResourceLocation getEntityTexture(KiEntity e) { return textura(e.golpe(), e.ticksExisted); }
}
