package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.core.Visual;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Corpo da raca, rosto, cabelo, antenas, chifres, cauda e aura sobre o modelo normal do jogador. */
public class CamadaPersonagem extends LayerRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> {
    static final int LUZ_MAXIMA = 15728880;
    private static final ResourceLocation BRANCO = tex("branco"), AURA = tex("aura");
    private static final ResourceLocation CABELO = tex("jogador/cabelo"), CABELO_SUPER = tex("jogador/cabelo_super");
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();
    private static final int CHIFRE = 0x302838, CAUDA = 0x6B3A26;
    private final ModeloPecas pecas = new ModeloPecas("jogador.txt", 64, 32);
    private final ModeloPecas tronco = new ModeloPecas("feminino.txt", 64, 64);
    private final CabeloProprio mechas = new CabeloProprio();
    private final Vestes vestes = new Vestes();
    private final RoupasExtras extras = new RoupasExtras();
    /** O "M" do Babidi na testa: centro e meia largura de cada traco. */
    private static final float[][] SELO = {{-1.2f, -6.3f, 0.2f, 0.9f}, {1.2f, -6.3f, 0.2f, 0.9f}, {-0.7f, -6.8f, 0.35f, 0.2f}, {0.7f, -6.8f, 0.35f, 0.2f}, {0, -6.3f, 0.35f, 0.2f}};
    private static final float[] CINTURA = {0.92f, 0.75f, 0.85f, 0.95f};
    private final PlanoAura aura = new PlanoAura();

    public CamadaPersonagem(IEntityRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> pai) { super(pai); }

    private static ResourceLocation tex(String nome) { return new ResourceLocation(DragonBlockC.MODID, "textures/entity/" + nome + ".png"); }
    static ResourceLocation jogador(String nome) { return CACHE.computeIfAbsent(nome, n -> tex("jogador/" + n)); }

    @Override
    public void render(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, AbstractClientPlayerEntity j, float passo, float forcaPasso,
                       float parcial, float idade, float yawCabeca, float pitchCabeca) {
        Visual v = ClienteEstado.VISUAIS.get(j.getUniqueID());
        if (v == null || v.raca < 0 || j.isInvisible()) return;
        Raca raca = Raca.porIndice(v.raca);
        Forma forma = Forma.porOrdinal(v.forma);
        int camada = j.hurtTime > 0 || j.deathTime > 0 ? 3 << 16 : OverlayTexture.NO_OVERLAY; // linha 3 = vermelho de dano
        Anim a = Anim.olhar(j.getUniqueID());
        if (a != null && a.cena >= 0 && a.cenaTicks > 45 && a.cenaTicks < Cenas.EXPLODE) {
            // Durante a cena a forma nova "pisca", cada vez mais rapido.
            int ritmo = a.cenaTicks < 75 ? 14 : a.cenaTicks < 95 ? 8 : 4;
            if (a.cenaTicks % ritmo < Math.max(2, ritmo / 3)) forma = Forma.porOrdinal(a.cena);
        }
        boolean ssj = forma != null && forma.corCabelo() >= 0; // cabelo arrepiado
        int corCabelo = ssj ? forma.corCabelo() : v.idade == com.jinryuu.dragonblockc.core.Idade.VELHO && Visual.temCabelo(v.raca) ? grisalho(v.corCabelo) : v.corCabelo;
        int pele = corPele(v, forma);

        if (v.corpo) corpo(pilha, buffer, luz, camada, v, raca, forma, pele, ssj, corCabelo);

        pilha.push();
        getEntityModel().bipedHead.translateRotate(pilha);
        cabeca(pilha, buffer, luz, camada, j, v, raca, forma, pele, ssj, corCabelo);
        if (raca == Raca.KAIOSHIN && v.corpo) orelhas(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), luz, camada, pele);
        if (raca == Raca.ANDROIDE && v.corpo) brincos(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), camada, forma != null ? forma.cor : 0xE0C040, forma != null);
        if (v.majin) for (float[] q : SELO) caixinha(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), LUZ_MAXIMA, camada, q[0], q[1], -4.12f, q[2], q[3], 0.15f, 0x501040);
        if (v.morto) mechas.aureola(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), OverlayTexture.NO_OVERLAY, idade);
        pilha.pop();

        pilha.push();
        getEntityModel().bipedBody.translateRotate(pilha);
        cauda(pilha, buffer, luz, camada, v, raca, forma, pele, ssj, corCabelo, idade, forcaPasso);
        pilha.pop();

        vestes.desenhar(pilha, buffer, luz, camada, j, getEntityModel());
        if (v.espacos != null) extras.desenhar(pilha, buffer, luz, camada, j, v, getEntityModel(), vestes, passo, forcaPasso, idade, yawCabeca, pitchCabeca);

        if (v.carregando || forma != null || a != null && a.cena >= 0) aura(pilha, buffer, forma != null ? forma.cor : v.corAura >= 0 ? v.corAura : 0x80C8FF, idade, v.carregando || a != null && a.cena >= 0);
    }

    /** Uma textura do corpo e a cor que a tinge. */
    static class Pintura { final String tex; final int cor; Pintura(String t, int c) { tex = t; cor = c; } }

    static boolean feminino(Visual v) { return v.corpo && v.feminino > 0 && Visual.temFeminino(v.raca); }
    static int corPele(Visual v, Forma forma) { return forma != null && forma.corPele() >= 0 ? forma.corPele() : v.corPele; }
    static int corPelo(Forma forma) { return forma == Forma.SSJ4 ? 0xC02840 : forma == Forma.OOZARU_DOURADO ? 0xE8B830 : CAUDA; }

    /** Pele da raca, sem o rosto. O braco em primeira pessoa usa a mesma lista. */
    static List<Pintura> pinturas(Visual v, Forma forma) {
        List<Pintura> l = new ArrayList<>();
        int pele = corPele(v, forma);
        switch (Raca.porIndice(v.raca)) {
            case NAMEKUSEIJIN:
                l.add(new Pintura("namek_0", pele));
                l.add(new Pintura("namek_1", 0xE8A0A0));
                l.add(new Pintura("namek_2", 0xC04040));
                l.add(new Pintura("namek_3", 0xFFFFFF));
                break;
            case MAJIN: l.add(new Pintura("majin_0", pele)); break;
            case ARCOSIANO:
                int f = forma == Forma.ARCO_FINAL || forma == Forma.ARCO_100 || forma == Forma.ARCO_DOURADA || forma == Forma.ARCO_NEGRA ? 1 : forma == Forma.ARCO_3 ? 2 : 0;
                l.add(new Pintura("arco" + f + "_0", pele));
                if (f == 0) l.add(new Pintura("arco0_1", 0xE88A8A));
                l.add(new Pintura("arco" + f + "_2", v.corCabelo));
                if (f == 0) l.add(new Pintura("arco0_3", 0xC8A8D8));
                l.add(new Pintura("arco" + f + "_4", 0xFFFFFF));
                break;
            default:
                l.add(new Pintura(feminino(v) ? "humana_0" : "humano_0", pele));
                if (forma == Forma.SSJ4) l.add(new Pintura("ssj4_pelo", corPelo(forma)));
                if (forma != null && forma.oozaru()) {
                    l.add(new Pintura("oozaru_pelo", corPelo(forma)));
                    l.add(new Pintura("oozaru_pele", pele));
                }
        }
        return l;
    }

    private void corpo(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, Visual v, Raca raca, Forma forma, int pele, boolean ssj, int corCabelo) {
        int busto = feminino(v) && (forma == null || !forma.oozaru()) ? v.feminino : 0;
        for (Pintura p : pinturas(v, forma)) pintar(pilha, buffer, luz, camada, p.tex, p.cor, busto);
        String rosto = raca == Raca.NAMEKUSEIJIN ? "namek" : raca == Raca.MAJIN ? "majin" : raca == Raca.ARCOSIANO ? "arco" : busto > 0 ? "humana" : "humano";
        rosto = "rosto_" + rosto + "_" + v.rosto + "_";
        int olhos = forma != null && forma.corOlhos() >= 0 ? forma.corOlhos() : v.corOlhos;
        pintar(pilha, buffer, luz, camada, rosto + "branco", 0xFFFFFF, 0);
        pintar(pilha, buffer, luz, camada, rosto + "iris", olhos, 0);
        if (Visual.temCabelo(v.raca)) pintar(pilha, buffer, luz, camada, rosto + "sobrancelha", corCabelo, 0);
        else if (raca == Raca.NAMEKUSEIJIN) pintar(pilha, buffer, luz, camada, rosto + "sobrancelha", escurecer(pele), 0);
        pintar(pilha, buffer, luz, camada, rosto + "pele", pele, 0);
    }

    /** Orelhas pontudas e brincos dos Kaioshins: cubos pequenos em degraus, no estilo do resto do corpo. */
    private static void orelhas(MatrixStack p, IVertexBuilder v, int luz, int camada, int pele) {
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 4; i++) caixinha(p, v, luz, camada, s * (4.4f + i * 0.45f), -4.2f - i * 0.75f, 0.4f + i * 0.35f, 0.5f, 1.1f - i * 0.18f, 0.8f - i * 0.12f, pele);
            caixinha(p, v, luz, camada, s * 4.6f, -2.4f, 0.4f, 0.4f, 0.5f, 0.4f, 0xFFD040);
        }
    }
    /** Brincos de argola e as linhas de energia dos androides, que acendem com a forma. */
    private static void brincos(MatrixStack p, IVertexBuilder v, int camada, int cor, boolean aceso) {
        for (int s = -1; s <= 1; s += 2) {
            caixinha(p, v, LUZ_MAXIMA, camada, s * 4.3f, -2.2f, 0.2f, 0.3f, 0.55f, 0.55f, cor);
            if (aceso) for (int i = 0; i < 3; i++) caixinha(p, v, LUZ_MAXIMA, camada, s * 4.15f, -6.2f + i * 1.2f, -2.6f + i, 0.12f, 0.6f, 0.35f, cor);
        }
    }
    /** Centro e meia largura em pixels do modelo. */
    private static void caixinha(MatrixStack p, IVertexBuilder v, int luz, int camada, float x, float y, float z, float w, float h, float d, int cor) {
        p.push();
        p.translate(x / 16f, y / 16f, z / 16f);
        p.scale(w / 8f, h / 8f, d / 8f);
        CUBO.render(p, v, luz, camada, (cor >> 16 & 255) / 255f, (cor >> 8 & 255) / 255f, (cor & 255) / 255f, 1);
        p.pop();
    }
    private static final ModelRenderer CUBO = new ModelRenderer(16, 16, 0, 0);
    static { CUBO.addBox(-8, -8, -8, 16, 16, 16); }

    private static int escurecer(int c) { return ((c >> 1) & 0x7F7F7F) + ((c >> 3) & 0x1F1F1F); }

    /** Redesenha o proprio modelo do jogador (ja na pose certa) com outra textura. busto > 0 = tronco feminino no lugar do normal. */
    private void pintar(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, String textura, int cor, int busto) {
        IVertexBuilder v = buffer.getBuffer(RenderType.getEntityCutoutNoCull(jogador(textura)));
        getEntityModel().render(pilha, v, luz, camada, ((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 1.0f);
        if (busto == 0) return;
        pilha.push();
        getEntityModel().bipedBody.translateRotate(pilha);
        for (int i = 0; i < 4; i++) {
            pilha.push();
            pilha.scale(CINTURA[i], 1, i == 1 ? 0.88f : 0.97f);
            tronco.desenhar("t" + i, pilha, v, luz, camada, cor);
            pilha.pop();
        }
        pilha.scale(0.9f, 1, 1);
        for (ModelRenderer m : tronco.grupo("busto")) m.rotateAngleX = inclinaBusto(busto);
        tronco.desenhar("busto", pilha, v, luz, camada, cor);
        pilha.pop();
    }

    private static int grisalho(int c) { return ((c >> 2) & 0x3F3F3F) + 0x949494; }

    static float inclinaBusto(int tamanho) { return -0.36f - 0.07f * tamanho; }

    private void cabeca(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, AbstractClientPlayerEntity j, Visual v, Raca raca,
                        Forma forma, int pele, boolean ssj, int corCabelo) {
        if (!j.getItemStackFromSlot(EquipmentSlotType.HEAD).isEmpty()) return; // nao atravessa capacetes
        if (Visual.temCabelo(v.raca)) {
            if (v.cabelo <= 0) return;
            if (v.cabelo == Visual.CABELO_PROPRIO) {
                int estilo = forma == Forma.SSJ3 || forma == Forma.SSJ4 ? 2 : ssj ? 1 : 0;
                mechas.cabelo(v.mechas, estilo, pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), luz, camada, corCabelo);
                return;
            }
            String estado = forma == Forma.SSJ || forma == Forma.SSJ_G2 || forma == Forma.SSJ_TOTAL || forma == Forma.SSJ_BLUE || forma == Forma.DIVINO_HUMANO ? "B" : forma == Forma.SSJ2 || forma == Forma.SSJ_G3 || forma == Forma.FERA ? "C" : forma == Forma.SSJ3 || forma == Forma.SSJ4 ? "D" : "A";
            IVertexBuilder b = buffer.getBuffer(RenderType.getEntityCutoutNoCull(ssj ? CABELO_SUPER : CABELO));
            pecas.desenhar(estado + v.cabelo, pilha, b, luz, camada, corCabelo);
            return;
        }
        IVertexBuilder b = buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO));
        if (raca == Raca.NAMEKUSEIJIN) pecas.desenhar("antenas", pilha, b, luz, camada, pele);
        if (raca == Raca.ARCOSIANO) {
            pecas.desenhar("orelhas", pilha, b, luz, camada, CHIFRE);
            if (forma == null) pecas.desenhar("chifres1", pilha, b, luz, camada, CHIFRE);
            else if (forma == Forma.ARCO_3) pecas.desenhar("chifres3", pilha, b, luz, camada, CHIFRE);
            else if (forma == Forma.ARCO_2) {
                pilha.push();
                pilha.translate(0.0, 0.25, 0.0); // no original a cabeca desta forma e mais alta
                pecas.desenhar("chifres2", pilha, b, luz, camada, CHIFRE);
                pilha.pop();
            }
        }
    }

    private void cauda(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, Visual v, Raca raca, Forma forma, int pele, boolean ssj,
                       int corCabelo, float idade, float forcaPasso) {
        String grupo;
        int cor;
        if (Visual.temCaudaSaiyajin(v.raca) && v.semCauda) return;
        if (Visual.temCaudaSaiyajin(v.raca)) { grupo = v.caudaEnrolada ? "cauda_enrolada" : "cauda"; cor = forma == Forma.SSJ4 || forma != null && forma.oozaru() ? corPelo(forma) : ssj ? corCabelo : CAUDA; }
        else if (raca == Raca.ARCOSIANO) { grupo = "cauda_arco"; cor = pele; }
        else return;
        if (!v.caudaEnrolada || raca == Raca.ARCOSIANO) {
            float s = MathHelper.sin(idade * 0.08f) * 0.35f;
            for (ModelRenderer m : pecas.grupo(grupo)) { m.rotateAngleY = s; m.rotateAngleX = forcaPasso * 0.3f + MathHelper.cos(idade * 0.05f) * 0.08f; }
        }
        pecas.desenhar(grupo, pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(BRANCO)), luz, camada, cor);
    }

    /** Seis chamas em volta do corpo, somadas a luz da cena. */
    private void aura(MatrixStack pilha, IRenderTypeBuffer buffer, int cor, float idade, boolean forte) {
        float forca = (forte ? 0.24f : 0.13f) + MathHelper.sin(idade * 0.6f) * 0.03f;
        float r = ((cor >> 16) & 255) / 255f * forca, g = ((cor >> 8) & 255) / 255f * forca, b = (cor & 255) / 255f * forca;
        IVertexBuilder v = buffer.getBuffer(RenderType.getEyes(AURA));
        for (int i = 0; i < 6; i++) {
            float pulso = 1.0f + MathHelper.sin(idade * 0.45f + i * 1.7f) * 0.08f;
            pilha.push();
            pilha.rotate(Vector3f.YP.rotationDegrees(i * 60 + idade * 1.5f));
            pilha.translate(0.0, 1.5, 0.0);          // chao, no espaco do modelo (y para baixo)
            pilha.scale(1.0f, 2.0f * pulso, 1.0f);
            aura.render(pilha, v, LUZ_MAXIMA, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
            pilha.pop();
        }
    }
}
