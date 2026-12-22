package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/** Paginas so de leitura: Novidades, Servidor, Ajuda (os guias do original e o do criador de tecnicas) e Avisos. */
class TelaTexto extends TelaDbc {
    static final int GUIAS = 18, CRIADOR = 14, ESPACOS = 18;
    /** 0 = a primeira tela, com Guias e Receitas. */
    private static int guia;
    private final int qual;
    private int rola, alto;

    TelaTexto(int qual) { super(qual); this.qual = qual; }

    /** Abre a ajuda num guia. */
    static void inicio() { ajuda(0); }
    static void ajuda(int g) { guia = g; Minecraft.getInstance().displayGuiScreen(new TelaTexto(AJUDA)); }

    @Override protected String janela() { return qual == AJUDA ? "gui_pc" : "gui"; }

    @Override
    protected void montar() {
        if (qual == NOVIDADES) Ajustes.mudar(Ajustes.AVISO_LIDO, 10);
        if (qual == AVISOS) Efeitos.lidos();
        if (qual != AJUDA) return;
        if (guia == 0) {
            addButton(new Botao(gl + 78, gt + 35, 150, 20, t("dragonblockc.ajuda.guias"), b -> { guia = 1; rola = 0; refazer(); }));
            addButton(new Botao(gl + 78, gt + 103, 150, 20, t("dragonblockc.receitas.titulo"), b -> Minecraft.getInstance().displayGuiScreen(new TelaReceitas())));
            return;
        }
        addButton(new Botao(gl + 62, gt + 134, 44, 18, t("dragonblockc.ajuda.menu"), b -> { guia = 0; refazer(); }).cor(0xC8C8C8));
        addButton(new Botao(gl + 8, gt + 134, 50, 18, t("dragonblockc.ajuda.voltar"), b -> passar(-1)).cor(0xC8C8C8));
        addButton(new Botao(gl + 198, gt + 134, 50, 18, t("dragonblockc.ajuda.proximo"), b -> passar(1)).cor(0xC8C8C8));
    }

    private void passar(int d) { guia = (guia - 1 + d + GUIAS) % GUIAS + 1; rola = 0; refazer(); }
    @Override public boolean mouseScrolled(double x, double y, double d) { rola = MathHelper.clamp(rola - (int) Math.signum(d) * 2, 0, Math.max(0, alto - linhas())); return true; }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        acumulado -= dy;
        int q = (int) (acumulado / 9);
        if (q != 0) { acumulado -= q * 9; rola = MathHelper.clamp(rola + q, 0, Math.max(0, alto - linhas())); }
        return true;
    }
    private double acumulado;
    private int linhas() { return qual == AJUDA ? guia == ESPACOS ? 3 : 12 : 14; }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        List<String> l = new ArrayList<>();
        String titulo = t(M + qual);
        if (qual == AJUDA && guia == 0) {
            escrever("\u00a71" + titulo, gl + 8, gt + 3);
            Gui.usar("ajuda_abas"); Gui.normal();
            Gui.parte(gl + 12, gt + 11, 12, 0, 232, 138);
            return;
        }
        if (qual == AJUDA) {
            titulo = guia + ". " + t("dragonblockc.guia." + guia);
            quebrar(l, t("dragonblockc.guia." + guia + ".texto"));
            meio(guia + "/" + GUIAS, gl + 150, gt + 139);
        } else if (qual == NOVIDADES) for (int i = 1; I18n.hasKey("dragonblockc.novidades." + i); i++) quebrar(l, "- " + t("dragonblockc.novidades." + i));
        else if (qual == AVISOS) {
            for (int i = Efeitos.HISTORICO.size() - 1; i >= 0; i--) quebrar(l, Efeitos.HISTORICO.get(i));
            if (l.isEmpty()) l.add(t("dragonblockc.avisos.vazio"));
        } else {
            quebrar(l, t("dragonblockc.servidor.texto"));
            l.add("");
            Object[] v = {"tp", Config.GANHO_TP.get(), "dano_ki", Config.DANO_KI.get(), "custo_ki", Config.CUSTO_KI.get(), "recarga", Config.RECARGA_KI.get(), "vida_chefes", Config.VIDA_CHEFES.get(), "dano_chefes", Config.DANO_CHEFES.get(), "voo", Config.VOO_MAXIMO.get()};
            for (int i = 0; i < v.length; i += 2) l.add(t("dragonblockc.servidor." + v[i]) + ": \u00a78x" + v[i + 1]);
            for (Object[] o : new Object[][]{{"destruicao", Config.DESTRUICAO.get()}, {"cenas", Config.CENAS.get()}, {"alem", Config.OUTRO_MUNDO.get()}, {"construcoes", Config.CONSTRUCOES.get()}}) l.add(t("dragonblockc.servidor." + o[0]) + ": \u00a78" + t((Boolean) o[1] ? "options.on" : "options.off"));
        }
        escrever("\u00a71" + titulo, gl + 8, gt + (qual == AJUDA ? 3 : 6));
        boolean foto = qual == AJUDA && guia == ESPACOS;
        if (foto) { Gui.usar("ajuda_inv"); Gui.normal(); Gui.parte(gl + 44, gt + 52, 0, 0, 168, 78); }
        alto = l.size();
        rola = MathHelper.clamp(rola, 0, Math.max(0, alto - linhas()));
        for (int i = rola; i < Math.min(alto, rola + linhas()); i++) escrever(l.get(i), gl + 8, gt + 19 + (i - rola) * 9);
        if (alto > linhas()) { int h = 110 * linhas() / Math.max(1, alto), y = gt + 18 + (110 - h) * rola / Math.max(1, alto - linhas()); fill(gl + 249, y, gl + 251, y + h, 0xFF203060); }
    }

    private void quebrar(List<String> l, String s) { for (String p : s.split("\n")) l.addAll(p.isEmpty() ? lista("") : font.listFormattedStringToWidth(p, 238)); }
}
