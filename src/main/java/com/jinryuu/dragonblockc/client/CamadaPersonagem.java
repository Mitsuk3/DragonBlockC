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

import java.util.HashMap;
import java.util.Map;

/** Corpo da raca, rosto, cabelo, antenas, chifres, cauda e aura sobre o modelo normal do jogador. */
public class CamadaPersonagem extends LayerRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> {
    static final int LUZ_MAXIMA = 15728880;
    private static final ResourceLocation BRANCO = tex("branco"), AURA = tex("aura");
    private static final ResourceLocation CABELO = tex("jogador/cabelo"), CABELO_SUPER = tex("jogador/cabelo_super");
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();
    private static final int CHIFRE = 0x302838, CAUDA = 0x6B3A26;
    private final ModeloPecas pecas = new ModeloPecas("jogador.txt", 64, 32);
    private final PlanoAura aura = new PlanoAura();

    public CamadaPersonagem(IEntityRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> pai) { super(pai); }

    private static ResourceLocation tex(String nome) { return new ResourceLocation(DragonBlockC.MODID, "textures/entity/" + nome + ".png"); }
    private static ResourceLocation jogador(String nome) { return CACHE.computeIfAbsent(nome, n -> tex("jogador/" + n)); }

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
        int corCabelo = ssj ? forma.corCabelo() : v.corCabelo;
        int pele = forma != null && forma.corPele() >= 0 ? forma.corPele() : v.corPele;

        if (v.corpo) corpo(pilha, buffer, luz, camada, v, raca, forma, pele, ssj, corCabelo);

        pilha.push();
        getEntityModel().bipedHead.translateRotate(pilha);
        cabeca(pilha, buffer, luz, camada, j, v, raca, forma, pele, ssj, corCabelo);
        pilha.pop();

        pilha.push();
        getEntityModel().bipedBody.translateRotate(pilha);
        cauda(pilha, buffer, luz, camada, v, raca, pele, ssj, corCabelo, idade, forcaPasso);
        pilha.pop();

        if (v.carregando || forma != null || a != null && a.cena >= 0) aura(pilha, buffer, forma != null ? forma.cor : v.corAura >= 0 ? v.corAura : 0x80C8FF, idade, v.carregando || a != null && a.cena >= 0);
    }

    private void corpo(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, Visual v, Raca raca, Forma forma, int pele, boolean ssj, int corCabelo) {
        String rosto;
        switch (raca) {
            case NAMEKUSEIJIN:
                pintar(pilha, buffer, luz, camada, "namek_0", pele);
                pintar(pilha, buffer, luz, camada, "namek_1", 0xE8A0A0);
                pintar(pilha, buffer, luz, camada, "namek_2", 0xC04040);
                pintar(pilha, buffer, luz, camada, "namek_3", 0xFFFFFF);
                rosto = "namek";
                break;
            case MAJIN:
                pintar(pilha, buffer, luz, camada, "majin_0", pele);
                rosto = "majin";
                break;
            case ARCOSIANO:
                int f = forma == Forma.ARCO_FINAL || forma == Forma.ARCO_100 || forma == Forma.ARCO_DOURADA || forma == Forma.ARCO_NEGRA ? 1 : forma == Forma.ARCO_3 ? 2 : 0;
                pintar(pilha, buffer, luz, camada, "arco" + f + "_0", pele);
                if (f == 0) pintar(pilha, buffer, luz, camada, "arco0_1", 0xE88A8A);
                pintar(pilha, buffer, luz, camada, "arco" + f + "_2", v.corCabelo);
                if (f == 0) pintar(pilha, buffer, luz, camada, "arco0_3", 0xC8A8D8);
                pintar(pilha, buffer, luz, camada, "arco" + f + "_4", 0xFFFFFF);
                rosto = "arco";
                break;
            default:
                pintar(pilha, buffer, luz, camada, "humano_0", pele);
                rosto = "humano";
        }
        rosto = "rosto_" + rosto + "_" + v.rosto + "_";
        int olhos = forma != null && forma.corOlhos() >= 0 ? forma.corOlhos() : v.corOlhos;
        pintar(pilha, buffer, luz, camada, rosto + "branco", 0xFFFFFF);
        pintar(pilha, buffer, luz, camada, rosto + "iris", olhos);
        if (Visual.temCabelo(v.raca)) pintar(pilha, buffer, luz, camada, rosto + "sobrancelha", corCabelo);
        else if (raca == Raca.NAMEKUSEIJIN) pintar(pilha, buffer, luz, camada, rosto + "sobrancelha", escurecer(pele));
        pintar(pilha, buffer, luz, camada, rosto + "pele", pele);
    }

    private static int escurecer(int c) { return ((c >> 1) & 0x7F7F7F) + ((c >> 3) & 0x1F1F1F); }

    /** Redesenha o proprio modelo do jogador (ja na pose certa) com outra textura. */
    private void pintar(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, String textura, int cor) {
        getEntityModel().render(pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(jogador(textura))), luz, camada,
                ((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 1.0f);
    }

    private void cabeca(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, AbstractClientPlayerEntity j, Visual v, Raca raca,
                        Forma forma, int pele, boolean ssj, int corCabelo) {
        if (!j.getItemStackFromSlot(EquipmentSlotType.HEAD).isEmpty()) return; // nao atravessa capacetes
        if (Visual.temCabelo(v.raca)) {
            if (v.cabelo <= 0) return;
            String estado = forma == Forma.SSJ || forma == Forma.SSJ_BLUE || forma == Forma.DIVINO_HUMANO ? "B" : forma == Forma.SSJ2 || forma == Forma.FERA ? "C" : forma == Forma.SSJ3 ? "D" : "A";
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

    private void cauda(MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada, Visual v, Raca raca, int pele, boolean ssj,
                       int corCabelo, float idade, float forcaPasso) {
        String grupo;
        int cor;
        if (Visual.temCaudaSaiyajin(v.raca)) { grupo = v.caudaEnrolada ? "cauda_enrolada" : "cauda"; cor = ssj ? corCabelo : CAUDA; }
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
