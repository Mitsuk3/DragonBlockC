package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Pagina de habilidades nas medidas do JRMCoreGuiScreen: a racial em cima e, embaixo, so as que o jogador ja aprendeu.
 * "+" do lado de fora da janela, preco em TP e Mente a direita, lixeira na borda e a janelinha que confirma.
 */
class TelaHabilidades extends TelaDbc {
    private static final int LINHAS = 10, OURO = 0xFFD22A;
    private static int topo;
    private List<Habilidade> sei = new ArrayList<>();
    private Object vista;
    /** Habilidade que se quer esquecer, ou -1. */
    private int apagar = -1;

    TelaHabilidades() { super(HABILIDADES); }

    private static int nivel(Habilidade h) { return ClienteEstado.hab(h); }
    private static boolean cheia(Habilidade h) { return nivel(h) >= h.maximo(ClienteEstado.raca); }
    private int linha(int i) { return gt + 40 + i * 10; }

    @Override
    protected void montar() {
        vista = ficha();
        sei = new ArrayList<>();
        for (Habilidade h : Habilidade.values()) if (h != Habilidade.RACIAL && nivel(h) > 0) sei.add(h);
        topo = MathHelper.clamp(topo, 0, Math.max(0, sei.size() - LINHAS));
        if (ClienteEstado.raca < 0) return;
        mais(Habilidade.RACIAL, gt + 23);
        for (int i = topo; i < Math.min(sei.size(), topo + LINHAS); i++) {
            Habilidade h = sei.get(i);
            mais(h, linha(i - topo) - 2);
            if (nivel(h) > h.comeco(ClienteEstado.raca)) addButton(Botao.sinal(gl + 243, linha(i - topo) - 2, '-', false, b -> { apagar = h.ordinal(); refazer(); }).dica(t("dragonblockc.hab.esquecer")));
        }
        if (sei.size() > LINHAS) {
            addButton(Botao.sinal(gl + 229, gt + 146, '^', false, b -> rolar(-1))).active = topo > 0;
            addButton(Botao.sinal(gl + 241, gt + 146, 'v', false, b -> rolar(1))).active = topo < sei.size() - LINHAS;
        }
        if (apagar >= 0) {
            for (net.minecraft.client.gui.widget.Widget w : buttons) if (w.x > gl - 12 && w.x < gl + L && w.y < gt + A) w.active = false;
            addButton(new Botao(gl + 65, gt + 95, 40, 20, t("dragonblockc.hab.sim"), b -> { PacoteComando.enviar(PacoteComando.Tipo.ESQUECER, apagar, 0); apagar = -1; refazer(); }));
            addButton(new Botao(gl + 155, gt + 95, 40, 20, t("dragonblockc.hab.nao"), b -> { apagar = -1; refazer(); }));
        }
    }

    private void mais(Habilidade h, int y) {
        if (cheia(h)) return;
        int n = nivel(h);
        addButton(Botao.sinal(gl - 10, y, '+', false, b -> PacoteComando.enviar(PacoteComando.Tipo.HABILIDADE, h.ordinal(), 0)))
                .active = h.custo(ClienteEstado.raca, n) <= ClienteEstado.tp && h.mente(n) <= ClienteEstado.menteLivre();
    }

    private void rolar(int d) { topo += d; refazer(); }
    @Override public boolean mouseScrolled(double x, double y, double d) { rolar(d > 0 ? -1 : 1); return true; }
    @Override public void tick() { if (vista != ficha()) refazer(); }

    /** O que o proximo nivel da racial (ou da divina, ou da mistica) libera. */
    private static String libera(Habilidade h) {
        String s = "";
        for (Forma f : Forma.da(Raca.porIndice(ClienteEstado.raca)))
            if (h == Habilidade.RACIAL && f.racial() == nivel(h) + 1 || h == Habilidade.DIVINA && f.divina() == nivel(h) + 1 || h == Habilidade.MISTICA && f.mistica() == nivel(h) + 1)
                s += (s.isEmpty() ? "" : ", ") + t("dragonblockc.forma." + f.id);
        return s.isEmpty() ? "" : "\n\u00a7e" + t("dragonblockc.hab.libera", nivel(h) + 1, s);
    }

    private void habilidade(Habilidade h, int y, int fim, int mx, int my) {
        int n = nivel(h);
        long tp = h.custo(ClienteEstado.raca, n);
        String nome = t(h.chave(ClienteEstado.raca));
        escrever(nome + " \u00a78(" + t("dragonblockc.hab.nv") + ": " + n + ")", gl + 5, y);
        direita(cheia(h) ? t("dragonblockc.hab.max") : (tp <= ClienteEstado.tp ? "" : "\u00a74") + "TP: " + Efeitos.curto(tp) + (h.mente(n) <= ClienteEstado.menteLivre() ? " \u00a70" : " \u00a74") + "M: " + h.mente(n), fim, y);
        if (apagar < 0 && em(mx, my, gl + 5, y - 1, font.getStringWidth(nome) + 30, 10)) dica = t("dragonblockc.hab." + h.id + ".ajuda") + (cheia(h) ? "" : libera(h));
    }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        long livre = ClienteEstado.menteLivre();
        String s = t("dragonblockc.hab.custos");
        contorno(s, gl + 250 - font.getStringWidth(s), gt + 3);
        String m = t("dragonblockc.hab.mente_livre") + ": " + (livre < 0 ? "\u00a74" : "\u00a78") + Efeitos.curto(Math.abs(livre)).replaceFirst("^", livre < 0 ? "-" : "");
        escrever(m, gl + 5, gt + 5);
        if (em(mx, my, gl + 5, gt + 4, font.getStringWidth(m), 10)) dica = t("dragonblockc.hab.mente_livre.ajuda", ficha().getLong("mente"), sei.size());
        if (ClienteEstado.raca >= 0) habilidade(Habilidade.RACIAL, gt + 25, gl + 250, mx, my);
        for (int i = topo; i < Math.min(sei.size(), topo + LINHAS); i++) habilidade(sei.get(i), linha(i - topo), gl + 240, mx, my);
        if (sei.isEmpty()) paragrafo("\u00a78" + t("dragonblockc.hab.nenhuma"), gl + 5, gt + 44, 244);
        escrever(Efeitos.curto(ClienteEstado.tp) + " " + t("dragonblockc.hab.tp"), gl + 10, gt + 148);
        if (apagar >= 0) {
            Gui.usar(janela()); Gui.normal();
            Gui.parte(gl + 60, gt + 50, 0, 159, 140, 71);
            paragrafo("\u00a74" + t("dragonblockc.hab.certeza", t(Habilidade.values()[apagar].chave(ClienteEstado.raca))), gl + 65, gt + 55, 130);
        }
    }

    /** drawStringWithBorder do original. */
    private void contorno(String s, int x, int y) {
        for (int i = 0; i < 4; i++) font.drawString(s, x + (i == 0 ? 1 : i == 1 ? -1 : 0), y + (i == 2 ? 1 : i == 3 ? -1 : 0), 0);
        font.drawString(s, x, y, OURO);
    }
}
