package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.saga.Missao;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** As barras do JRMCore: energia (quatro estilos), vida e vigor (quatro desenhos), tecnicas, estados, scouter, radar e objetivo da saga. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Hud {
    private static float kiMostrado, vidaMostrada, vigorMostrado;

    /** Durante a cena, some tudo o que nao for a propria cena. */
    @SubscribeEvent
    public static void esconder(RenderGameOverlayEvent.Pre e) {
        RenderGameOverlayEvent.ElementType t = e.getType();
        if (Cinema.ativo() && t != RenderGameOverlayEvent.ElementType.ALL && t != RenderGameOverlayEvent.ElementType.CHAT) e.setCanceled(true);
        // A vida aparece na barra original; os coracoes podem voltar nos ajustes.
        if (t == RenderGameOverlayEvent.ElementType.HEALTH && ClienteEstado.raca >= 0 && !Ajustes.CORACOES.get()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        FontRenderer f = mc.fontRenderer;
        int larg = mc.getMainWindow().getScaledWidth(), alt = mc.getMainWindow().getScaledHeight();
        if (!mc.gameSettings.hideGUI && !Cinema.ativo() && ClienteEstado.raca >= 0) {
            rapido(mc, larg, alt);
            Scouter.desenhar(mc, f, larg, alt);
            float s = Ajustes.TAMANHO.get() / 100f;
            RenderSystem.pushMatrix();
            RenderSystem.scalef(s, s, 1);
            boolean bate = !(mc.currentScreen instanceof TelaDbc);
            if (bate) energia(mc, f);
            RenderSystem.popMatrix();
            if (bate) {
                if (Ajustes.ENERGIA.get() != 3) corpo(mc, f, larg, alt);
                if (Ajustes.TECNICAS.get()) tecnicas(f, larg, alt);
                if (Ajustes.SAGA.get()) saga(f, larg, alt);
                Scouter.radar(mc, f, larg, alt);
            }
            alvo(mc, f, larg);
        }
        Gui.normal();
        Efeitos.tela(f, larg, alt, e.getPartialTicks());
    }

    static void barra(int x, int y, int w, int h, double frac, int cor) {
        AbstractGui.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xB0000000);
        AbstractGui.fill(x, y, x + (int) (w * MathHelper.clamp(frac, 0, 1)), y + h, 0xFF000000 | cor);
    }

    /** Riscos de velocidade do voo rapido, em primeira pessoa. */
    private static void rapido(Minecraft mc, int larg, int alt) {
        Visual v = ClienteEstado.VISUAIS.get(mc.player.getUniqueID());
        double q = mc.player.getMotion().length();
        if (v == null || !v.voando || q < 1.1 || mc.gameSettings.thirdPersonView != 0) return;
        Gui.usar("sw" + mc.player.ticksExisted / 2 % 4);
        Gui.cor(0xFFFFFF, (float) Math.min(0.55, (q - 1) * 0.25));
        Gui.inteira(0, 0, larg, alt);
        Gui.normal();
    }

    // ------------------------------------------------------------------ energia

    /** Cor da aura escolhida; sem escolha, a do alinhamento, como no original. */
    private static int corEnergia(Minecraft mc) {
        Forma f = Forma.porOrdinal(ClienteEstado.forma);
        if (f != null) return f.cor;
        Visual v = ClienteEstado.VISUAIS.get(mc.player.getUniqueID());
        if (v != null && v.corAura >= 0) return v.corAura;
        int a = TelaDbc.ficha().getInt("alin");
        return a > 66 ? 654591 : a < 34 ? 16522030 : 13478142;
    }

    private static void energia(Minecraft mc, FontRenderer f) {
        int x = Ajustes.X.get(), y = Ajustes.Y.get(), estilo = Ajustes.ENERGIA.get();
        float frac = ClienteEstado.kiMax > 0 ? Math.min(1f, (float) ((double) ClienteEstado.ki / ClienteEstado.kiMax)) : 0;
        kiMostrado += (frac - kiMostrado) * 0.12f; // a barra desliza em vez de pular
        int cor = corEnergia(mc), lib = ClienteEstado.lib;
        String ki = Efeitos.curto(ClienteEstado.ki) + "/" + Efeitos.curto(ClienteEstado.kiMax);
        int baixo;
        if (estilo == 3) { redonda(mc, f, x, y, ki); baixo = y + 58; }
        else {
            int w = estilo == 0 ? 182 : estilo == 1 ? 242 : 143, h = estilo == 0 ? 10 : estilo == 1 ? 25 : 12;
            int bx = x, by = y;
            Gui.usar("energy");
            Gui.normal();
            if (estilo == 2) {
                Gui.parte(x, y, 0, 105, 50, 50);
                bx = x + 48; by = y + 19;
                Gui.parte(bx, by - 3, 51, 107, w, 17);
            } else Gui.parte(x, y, 0, estilo == 0 ? 0 : 30, w, h);
            float brilho = ClienteEstado.carregando || frac < 0.15f ? 0.75f + 0.25f * MathHelper.sin(mc.player.ticksExisted * 0.4f) : 1;
            Gui.cor(cor, brilho);
            Gui.parte(bx, by, estilo == 2 ? 51 : 0, estilo == 0 ? 10 : estilo == 1 ? 55 : 160, (int) (w * kiMostrado), h);
            Gui.normal();
            int marca = bx + (int) ((w - 4) * Math.min(100, lib) / 100f); // quanto poder esta liberado
            Gui.parte(marca, by, estilo == 2 ? 54 : 0, estilo == 0 ? 20 : estilo == 1 ? 80 : 204, 3, h);
            if (Ajustes.TEXTOS.get()) Gui.contorno(f, ki, bx + (w - f.getStringWidth(ki)) / 2f, by + (h - 8) / 2f + (estilo == 1 ? -3 : 0), 0xFFFFFF, 0x102040);
            baixo = estilo == 2 ? y + 52 : y + h + 2;
            if (estilo == 2 && Ajustes.TEXTOS.get()) { String l = lib + "%"; Gui.contorno(f, l, x + 25 - f.getStringWidth(l) / 2f, y + 21, 0xFFFFFF, 0x603000); }
        }
        if (Ajustes.TEXTOS.get()) {
            f.drawStringWithShadow("BP " + Efeitos.curto(TelaDbc.ficha().getLong("poder")) + " \u00a77" + I18n.format("dragonblockc.ficha.dificuldade." + TelaDbc.ficha().getInt("dif")) + (estilo == 2 || estilo == 3 ? "" : " \u00a7f" + lib + "%")
                    + "  \u00a7eTP " + Efeitos.curto(ClienteEstado.tp), x + 2, baixo, 0xFFFFFF);
            baixo += 10;
        }
        Forma fo = Forma.porOrdinal(ClienteEstado.forma);
        if (fo != null) {
            f.drawStringWithShadow(I18n.format("dragonblockc.forma." + fo.id) + " \u00a77" + (int) ClienteEstado.maestria + "%", x + 2, baixo, fo.cor);
            baixo += 10;
        }
        if (Ajustes.ICONES.get()) baixo = icones(mc, x, baixo + 1, fo);
        ListNBT g = TelaDbc.ficha().getCompound("grupo").getList("membros", 10);
        for (int i = 0; i < g.size(); i++) {
            CompoundNBT m = g.getCompound(i);
            if (m.getInt("id") == mc.player.getEntityId()) continue;
            f.drawStringWithShadow(m.getString("nome"), x + 2, baixo + 2, 0x80FF80);
            barra(x + 3, baixo + 12, 60, 2, m.getInt("vida") / 100.0, 0xE03030);
            baixo += 16;
        }
    }

    /** Estados ligados, em fila, como no original (icons4.png). */
    private static int icones(Minecraft mc, int x, int y, Forma f) {
        Visual v = ClienteEstado.VISUAIS.get(mc.player.getUniqueID());
        int[] qual = {ClienteEstado.carregando ? 2 : -1, f == Forma.KAIOKEN ? 3 : f != null ? 18 : -1, ClienteEstado.op(Ficha.TURBO) ? 4 : -1, ClienteEstado.op(Ficha.PROTECAO) ? 0 : -1, ClienteEstado.op(Ficha.PUNHO) ? 1 : -1,
                v != null && v.voando ? 21 : -1, v != null && v.fusao > 0 ? 23 : -1, ClienteEstado.lib > 100 ? 16 : -1, ClienteEstado.op(Ficha.TESTE) ? 12 : -1, TelaDbc.ficha().getBoolean("morto") ? 20 : -1};
        int n = 0;
        Gui.usar("icons4");
        Gui.normal();
        for (int q : qual) if (q >= 0) { Gui.parte(x + n * 18, y, q % 16 * 16, q / 16 * 16, 16, 16); n++; }
        return n > 0 ? y + 18 : y;
    }

    /** O estilo redondo: cada peca da textura tem a parte vazia em cima e a cheia embaixo. */
    private static void redonda(Minecraft mc, FontRenderer f, int x, int y, String ki) {
        Gui.usar("hud_background"); Gui.normal(); Gui.parte(x, y, 0, 0, 154, 55);
        float vida = mc.player.getHealth() / mc.player.getMaxHealth(), vig = TelaDbc.ficha().getInt("vig") / (float) Math.max(1, TelaDbc.ficha().getInt("vigM"));
        vidaMostrada += (vida - vidaMostrada) * 0.15f; vigorMostrado += (vig - vigorMostrado) * 0.15f;
        peca("hud_health", x + 45, y + 12, 104, 8, vidaMostrada, 0xFFFFFF, false);
        peca("hud_energy", x + 49, y + 23, 85, 11, kiMostrado, corEnergia(mc), false);
        peca("hud_stamina", x + 44, y + 37, 59, 7, vigorMostrado, 0xFFC800, false);
        peca("hud_transform", x + 1, y + 8, 10, 39, ClienteEstado.forma >= 0 ? Math.max(0.1f, ClienteEstado.maestria / 100f) : 0, 0xFF60FF, true);
        peca("hud_release", x + 6, y + 6, 43, 43, Math.min(1, ClienteEstado.lib / 100f), 0xFF5050, true);
        if (!Ajustes.TEXTOS.get()) return;
        String l = String.valueOf(ClienteEstado.lib);
        Gui.contorno(f, l, x + 28 - f.getStringWidth(l) / 2f, y + 24, 0xFFFFFF, 0x401010);
        Gui.contorno(f, Efeitos.curto(mc.player.getHealth()) + "/" + Efeitos.curto(mc.player.getMaxHealth()), x + 56, y + 12, 0xFFFFFF, 0x103010);
        Gui.contorno(f, ki, x + 56, y + 25, 0xFFFFFF, 0x102040);
    }

    private static void peca(String t, int x, int y, int w, int h, float q, int cor, boolean pe) {
        q = MathHelper.clamp(q, 0, 1);
        Gui.usar(t); Gui.normal(); Gui.parte(x, y, 0, 0, w, h);
        Gui.cor(cor, 1);
        if (pe) { int c = (int) (h * q); Gui.parte(x, y + h - c, 0, h + h - c, w, c); } else Gui.parte(x, y, 0, h, (int) (w * q), h);
        Gui.normal();
    }

    // ------------------------------------------------------------------ vida e vigor

    private static final int[] FUNDO = {0, 33, 78, 117}, VERMELHO = {11, 48, 91, 130}, AMARELO = {17, 56, 98, 137}, CONTORNO = {22, 63, 104, 143};
    private static final int[] LARGURA = {11, 15, 13, 13}, ALTURA = {41, 133, 105, 105}, LV = {6, 7, 6, 6}, LG = {4, 6, 5, 5};

    private static void corpo(Minecraft mc, FontRenderer f, int larg, int alt) {
        int e = Ajustes.CORPO.get(), h = ALTURA[e], x = larg - LARGURA[e] - 3, y = e == 0 ? alt / 2 + 25 : alt / 2 - h / 2 + 20;
        float vida = mc.player.getHealth() / mc.player.getMaxHealth(), vig = TelaDbc.ficha().getInt("vig") / (float) Math.max(1, TelaDbc.ficha().getInt("vigM"));
        vidaMostrada += (vida - vidaMostrada) * 0.15f; vigorMostrado += (vig - vigorMostrado) * 0.15f;
        Gui.usar("health");
        Gui.normal();
        Gui.parte(x, y, FUNDO[e], 0, LARGURA[e], h);
        int c = (int) Math.ceil(h * MathHelper.clamp(vidaMostrada, 0, 1)), g = (int) Math.ceil(h * MathHelper.clamp(vigorMostrado, 0, 1));
        if (vida < 0.2f) Gui.cor(0xFFFFFF, 0.6f + 0.4f * MathHelper.sin(mc.player.ticksExisted * 0.5f));
        Gui.parte(x, y + h - c, VERMELHO[e], h - c, LV[e], c);
        Gui.normal();
        Gui.parte(x + LV[e] + (e == 1 ? 1 : 0), y + h - g, AMARELO[e], h - g, LG[e], g);
        if (vida < 0.35f) Gui.parte(x, y, CONTORNO[e], 0, LARGURA[e], h);
        if (!Ajustes.TEXTOS.get()) return;
        String a = Efeitos.curto(mc.player.getHealth()), b = Efeitos.curto(TelaDbc.ficha().getInt("vig"));
        Gui.contorno(f, a, x - 3 - f.getStringWidth(a), y + h - 19, 0xFF6060, 0x200000);
        Gui.contorno(f, b, x - 3 - f.getStringWidth(b), y + h - 9, 0xFFE060, 0x202000);
    }

    // ------------------------------------------------------------------ tecnicas

    private static int espera;
    private static List<Integer> lista = new java.util.ArrayList<>();

    /** Quatro casas a direita, com a escolhida no quadro amarelo. */
    private static void tecnicas(FontRenderer f, int larg, int alt) {
        if (--espera <= 0) { espera = 40; lista = TelaTecnicas.liberadas(); }
        if (lista.isEmpty()) return;
        int x = larg - 14, y = alt / 2 - 28, sel = Math.max(0, lista.indexOf(ClienteEstado.tecnica)), topo = MathHelper.clamp(sel - 1, 0, Math.max(0, lista.size() - 4));
        Gui.usar("icons5"); Gui.normal();
        Gui.parte(x, y, 245, 0, 11, 41);
        for (int i = 0; i < 4 && topo + i < lista.size(); i++) TelaTecnicas.icone(TelaTecnicas.golpe(lista.get(topo + i)), x + 1, y + 1 + i * 10);
        Gui.usar("icons5"); Gui.normal();
        Gui.parte(x - 1, y - 1 + (sel - topo) * 10, 232, 0, 13, 13);
        int r = TelaDbc.ficha().getInt("recTec");
        String n = TelaTecnicas.nome(ClienteEstado.tecnica);
        f.drawStringWithShadow(n, x - 4 - f.getStringWidth(n), y + 1 + (sel - topo) * 10, r > 0 ? 0x909090 : 0xFFFFFF);
        if (r > 5) { String s = String.format("%.1f", r / 20f); f.drawStringWithShadow(s, x - 4 - f.getStringWidth(s), y + 11 + (sel - topo) * 10, 0xFF6060); }
        int s = ClienteEstado.recargaRacial / 20;
        String q = I18n.format("dragonblockc.racial." + ClienteEstado.raca) + (s > 0 ? " " + s + "s" : "");
        f.drawStringWithShadow(q, larg - 4 - f.getStringWidth(q), y - 12, s > 0 ? 0x808080 : 0x90FF90);
    }

    // ------------------------------------------------------------------ alvo e saga

    private static void alvo(Minecraft mc, FontRenderer f, int larg) {
        LivingEntity a = Mira.alvo();
        if (a == null) return;
        if (Ajustes.MIRA.get() > 0 && mc.currentScreen == null) { // cresce conforme o alvo se aproxima, como no original
            int lado = MathHelper.clamp((int) (640 / Math.max(1, a.getDistance(mc.player))), 24, 256), alto = mc.getMainWindow().getScaledHeight();
            Gui.usar("mira" + Ajustes.MIRA.get()); Gui.normal();
            Gui.inteira((larg - lado) / 2, (alto - lado) / 2, lado, lado);
        }
        int w = 140, x = (larg - w) / 2, y = 34;
        Efeitos.centro(f, a.getDisplayName().getFormattedText(), larg / 2, y - 11, 0xFFFFFF, 1, 1);
        barra(x, y, w, 4, a.getHealth() / a.getMaxHealth(), 0xE03030);
        int n = ClienteEstado.hab(Habilidade.SENTIR_KI);
        if (n > 1) Efeitos.centro(f, "BP " + (Scouter.poder(a) > 2000L * n * n * n ? "???" : Efeitos.curto(Scouter.poder(a))), larg / 2, y + 7, 0xFFE040, 1, 1);
    }

    private static void saga(FontRenderer f, int larg, int alt) {
        int t = TelaDbc.ficha().getCompound("saga").getInt("atual");
        Missao m = TelaSaga.atual(t);
        CompoundNBT s = TelaSaga.estado(t);
        if (m == null) return;
        List<Missao.Objetivo> o = TelaSaga.objetivos(m);
        boolean pronto = s.getBoolean("pronto");
        int passo = Math.max(1, s.getInt("passo"));
        if (!pronto && !s.getBoolean("ativo") && !(o.get(0).tipo == Missao.Tipo.NEXT && o.size() > 1)) return;
        String linha = pronto ? "\u00a7a" + I18n.format("dragonblockc.saga.pegue_premio") : passo < o.size() ? TelaSaga.frase(o.get(passo), s.getInt("conta"), false).replace("\u00a78", "\u00a7e") : "";
        // Onde se deve estar aparece junto, para ninguem ficar esperando no lugar errado.
        int y = 6 + (Minecraft.getInstance().player.getActivePotionEffects().isEmpty() ? 0 : 26);
        for (String l : f.listFormattedStringToWidth(I18n.format(m.titulo), Math.max(120, larg / 3))) { f.drawStringWithShadow(l, larg - f.getStringWidth(l) - 5, y, 0xFFD040); y += 10; }
        y -= 10;
        for (String l : f.listFormattedStringToWidth(linha, Math.max(110, larg / 4))) { y += 10; f.drawStringWithShadow(l, larg - f.getStringWidth(l) - 5, y, 0xFFFFFF); }
    }
}
