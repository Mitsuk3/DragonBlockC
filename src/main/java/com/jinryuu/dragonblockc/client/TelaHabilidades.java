package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import net.minecraft.util.math.MathHelper;

/** Pagina de habilidades: nivel, preco em TP (T) e Mente (M), "+" para melhorar e a lixeira para esquecer. */
class TelaHabilidades extends TelaDbc {
    private static final int LINHAS = 12;
    private static int topo;
    /** Esquecer pede um segundo clique. */
    private int certeza = -1;

    TelaHabilidades() { super(HABILIDADES); }

    @Override
    protected void montar() {
        Habilidade[] h = Habilidade.values();
        for (int i = topo; i < Math.min(h.length, topo + LINHAS); i++) {
            int q = i, y = gt + 19 + (i - topo) * 10;
            addButton(Botao.sinal(gl + 5, y, '+', false, b -> PacoteComando.enviar(PacoteComando.Tipo.HABILIDADE, q, 0))).active = ClienteEstado.hab(h[i]) > 0;
            addButton(Botao.sinal(gl + 241, y, '-', false, b -> {
                if (certeza == q) { PacoteComando.enviar(PacoteComando.Tipo.ESQUECER, q, 0); certeza = -1; } else certeza = q;
            }).dica(t("dragonblockc.hab.esquecer")));
        }
        if (h.length > LINHAS) {
            addButton(Botao.sinal(gl + 225, gt + 143, '^', false, b -> rolar(-1)));
            addButton(Botao.sinal(gl + 237, gt + 143, 'v', false, b -> rolar(1)));
        }
    }

    /** Quem ensina o primeiro nivel. */
    private String mestres(Habilidade h) {
        String s = "";
        for (com.jinryuu.dragonblockc.core.Mestre m : com.jinryuu.dragonblockc.core.Mestre.values()) if (m.tem(h) && m.ensina(ficha().getInt("alin"))) s += (s.isEmpty() ? "" : ", ") + t("dragonblockc.npc." + m.npc);
        return s.isEmpty() ? "-" : s;
    }

    private void rolar(int d) { topo = MathHelper.clamp(topo + d, 0, Math.max(0, Habilidade.values().length - LINHAS)); refazer(); }
    @Override public boolean mouseScrolled(double x, double y, double d) { rolar(d > 0 ? -1 : 1); return true; }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(M + HABILIDADES), gl + 8, gt + 6);
        Habilidade[] h = Habilidade.values();
        long mente = ficha().getLong("mente");
        for (int i = topo; i < Math.min(h.length, topo + LINHAS); i++) {
            int y = gt + 20 + (i - topo) * 10, n = ClienteEstado.hab(h[i]);
            escrever(t("dragonblockc.hab." + h[i].id) + " \u00a78" + n + "/" + h[i].maximo, gl + 18, y);
            if (n >= h[i].maximo) direita("\u00a71MAX", gl + 238, y);
            else if (n == 0) direita("\u00a78" + font.trimStringToWidth(mestres(h[i]), 214 - font.getStringWidth(t("dragonblockc.hab." + h[i].id) + " 0/10")), gl + 238, y);
            else direita((h[i].custo(n) <= ClienteEstado.tp ? "\u00a78" : "\u00a74") + "TP: " + Efeitos.curto(h[i].custo(n)) + (h[i].mente(n) > 0 ? (h[i].mente(n) <= mente ? " \u00a78" : " \u00a74") + "M: " + h[i].mente(n) : ""), gl + 238, y);
            if (em(mx, my, gl + 18, y - 1, 220, 10)) dica = certeza == i ? t("dragonblockc.hab.certeza") : t("dragonblockc.hab." + h[i].id + ".ajuda") + (n == 0 ? "\n" + t("dragonblockc.hab.quem", mestres(h[i])) : "");
        }
        escrever("TP: \u00a78" + Efeitos.curto(ClienteEstado.tp) + "  \u00a70" + t("dragonblockc.status.atributo.4") + ": \u00a78" + Efeitos.curto(mente), gl + 10, gt + 146);
    }
}
