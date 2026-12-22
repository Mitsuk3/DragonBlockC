package com.jinryuu.dragonblockc.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo original de um NPC, lido de geometria/npc/*.txt.
 * T largura altura | P posicao rotacao|filhos|cubos[|textura] | R peca tipo escala x y z
 * | A peca tipo: peca filha que tambem se mexe
 */
public class ModeloNpc<T extends LivingEntity> extends EntityModel<T> {
    private enum Tipo { cabeca, corpo, bracoD, bracoE, pernaD, pernaE }

    private static class Raiz {
        ModelRenderer peca;
        Tipo tipo;
        float x, y, z, escala, tx, ty, tz;
    }

    private final List<Raiz> raizes = new ArrayList<>(), mexem = new ArrayList<>();

    public ModeloNpc(String nome) {
        List<ModelRenderer> pecas = new ArrayList<>();
        List<String> filhos = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                ModeloNpc.class.getResourceAsStream("/assets/dragonblockc/geometria/npc/" + nome + ".txt"), StandardCharsets.UTF_8))) {
            for (String l; (l = r.readLine()) != null; ) {
                String[] q = l.split(" ");
                if (l.startsWith("T ")) {
                    textureWidth = Math.round(Float.parseFloat(q[1]));
                    textureHeight = Math.round(Float.parseFloat(q[2]));
                } else if (l.startsWith("P ")) {
                    String[] partes = l.substring(2).split("\\|", -1);
                    float[] t = numeros(partes[0]);
                    ModelRenderer m = new ModelRenderer(this);
                    if (partes.length > 3) { float[] d = numeros(partes[3]); m.setTextureSize((int) d[0], (int) d[1]); }
                    m.setRotationPoint(t[0], t[1], t[2]);
                    m.rotateAngleX = t[3]; m.rotateAngleY = t[4]; m.rotateAngleZ = t[5];
                    if (!partes[2].isEmpty()) {
                        for (String cubo : partes[2].split(";")) {
                            float[] c = numeros(cubo);
                            m.setTextureOffset((int) c[0], (int) c[1]);
                            m.mirror = c[9] != 0;
                            m.addBox(c[2], c[3], c[4], c[5], c[6], c[7], c[8]);
                        }
                    }
                    pecas.add(m);
                    filhos.add(partes[1]);
                } else if (l.startsWith("R ") || l.startsWith("A ")) {
                    Raiz z = new Raiz();
                    z.peca = pecas.get(Integer.parseInt(q[1]));
                    z.tipo = Tipo.valueOf(q[2]);
                    z.x = z.peca.rotateAngleX; z.y = z.peca.rotateAngleY; z.z = z.peca.rotateAngleZ;
                    mexem.add(z);
                    if (l.startsWith("A ")) continue;
                    z.escala = Float.parseFloat(q[3]);
                    z.tx = Float.parseFloat(q[4]); z.ty = Float.parseFloat(q[5]); z.tz = Float.parseFloat(q[6]);
                    raizes.add(z);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao ler o modelo de NPC " + nome, e);
        }
        for (int i = 0; i < pecas.size(); i++) {
            if (filhos.get(i).isEmpty()) continue;
            for (String f : filhos.get(i).split(" ")) pecas.get(i).addChild(pecas.get(Integer.parseInt(f)));
        }
    }

    private static float[] numeros(String s) {
        String[] p = s.trim().split(" ");
        float[] n = new float[p.length];
        for (int i = 0; i < n.length; i++) n[i] = Float.parseFloat(p[i]);
        return n;
    }

    @Override
    public void setRotationAngles(T e, float passo, float forca, float idade, float yaw, float pitch) {
        float a = MathHelper.cos(passo * 0.6662f) * forca, soco = MathHelper.sin(swingProgress * (float) Math.PI);
        float respira = MathHelper.cos(idade * 0.09f) * 0.04f + 0.04f;
        for (Raiz r : mexem) {
            float x = 0, y = 0, z = 0;
            switch (r.tipo) {
                case cabeca: x = (float) Math.toRadians(pitch); y = (float) Math.toRadians(yaw); break;
                case bracoD: x = -a - soco * 1.6f; z = respira; break;
                case bracoE: x = a; z = -respira; break;
                case pernaD: x = a * 1.4f; break;
                case pernaE: x = -a * 1.4f; break;
                default: break;
            }
            r.peca.rotateAngleX = r.x + x;
            r.peca.rotateAngleY = r.y + y;
            r.peca.rotateAngleZ = r.z + z;
        }
    }

    @Override
    public void render(MatrixStack pilha, IVertexBuilder v, int luz, int sobreposicao, float r, float g, float b, float a) {
        for (Raiz z : raizes) {
            boolean muda = z.escala != 1 || z.tx != 0 || z.ty != 0 || z.tz != 0;
            if (muda) { pilha.push(); pilha.translate(z.tx, z.ty, z.tz); pilha.scale(z.escala, z.escala, z.escala); }
            z.peca.render(pilha, v, luz, sobreposicao, r, g, b, a);
            if (muda) pilha.pop();
        }
    }
}
