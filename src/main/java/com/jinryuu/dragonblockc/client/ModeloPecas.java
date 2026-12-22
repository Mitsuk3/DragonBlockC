package com.jinryuu.dragonblockc.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Conjunto de pecas lido de assets/dragonblockc/geometria/*.txt. Cada grupo (penteado, cauda, chifres...) e desenhado pelo nome. */
public class ModeloPecas extends Model {
    private final Map<String, ModelRenderer[]> grupos = new HashMap<>();

    public ModeloPecas(String arquivo, int larguraTex, int alturaTex) {
        super(RenderType::getEntityCutoutNoCull);
        textureWidth = larguraTex;
        textureHeight = alturaTex;
        List<ModelRenderer> pecas = new ArrayList<>();
        List<String> filhos = new ArrayList<>();
        List<String> linhasGrupo = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                ModeloPecas.class.getResourceAsStream("/assets/dragonblockc/geometria/" + arquivo), StandardCharsets.UTF_8))) {
            for (String l; (l = r.readLine()) != null; ) {
                if (l.startsWith("G ")) linhasGrupo.add(l);
                if (!l.startsWith("P ")) continue;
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
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao ler a geometria " + arquivo, e);
        }
        for (int i = 0; i < pecas.size(); i++) {
            if (filhos.get(i).isEmpty()) continue;
            for (String f : filhos.get(i).split(" ")) pecas.get(i).addChild(pecas.get(Integer.parseInt(f)));
        }
        for (String l : linhasGrupo) {
            String[] p = l.split(" ");
            ModelRenderer[] raizes = new ModelRenderer[p.length - 2];
            for (int i = 0; i < raizes.length; i++) raizes[i] = pecas.get(Integer.parseInt(p[i + 2]));
            grupos.put(p[1], raizes);
        }
    }

    private static float[] numeros(String s) {
        String[] p = s.trim().split(" ");
        float[] n = new float[p.length];
        for (int i = 0; i < n.length; i++) n[i] = Float.parseFloat(p[i]);
        return n;
    }

    public ModelRenderer[] grupo(String nome) { return grupos.get(nome); }

    public void desenhar(String nome, MatrixStack pilha, IVertexBuilder buffer, int luz, int sobreposicao, int cor) {
        ModelRenderer[] g = grupos.get(nome);
        if (g == null) return;
        float r = ((cor >> 16) & 255) / 255f, gr = ((cor >> 8) & 255) / 255f, b = (cor & 255) / 255f;
        for (ModelRenderer m : g) m.render(pilha, buffer, luz, sobreposicao, r, gr, b, 1.0f);
    }

    @Override
    public void render(MatrixStack pilha, IVertexBuilder buffer, int luz, int sobreposicao, float r, float g, float b, float a) {
        for (ModelRenderer[] grupo : grupos.values()) for (ModelRenderer m : grupo) m.render(pilha, buffer, luz, sobreposicao, r, g, b, a);
    }
}
