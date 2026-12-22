package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteComando.Tipo;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundNBT;

/** Pagina de treino: nivel, limite do dia, recordes, os dois minijogos e o modo de teste de tecnicas. */
class TelaTreino extends TelaDbc {
    private static final String S = "dragonblockc.treino.";
    private long antes;

    TelaTreino() { super(TREINO); }
    private static CompoundNBT n() { return ficha().getCompound("treino"); }

    @Override
    protected void montar() {
        for (int i = 0; i < 2; i++) {
            int j = i, y = gt + 66 + i * 26;
            addButton(new Botao(gl + 128, y, 56, 18, t(S + "comecar"), b -> { PacoteComando.enviar(Tipo.TREINO, j, 0); Minecraft.getInstance().displayGuiScreen(j == 0 ? new TelaConcentracao() : new TelaBoxe()); }));
            addButton(new Botao(gl + 187, y, 62, 18, t(S + "receber"), b -> PacoteComando.enviar(Tipo.TREINO_PREMIO, j, 0))).active = n().getLong("pend" + i) > 0;
        }
        boolean teste = ClienteEstado.op(Ficha.TESTE);
        addButton(new Botao(gl + 128, gt + 120, 121, 18, t(teste ? S + "teste_sair" : S + "teste"), b -> { PacoteComando.enviar(Tipo.TESTE, teste ? 0 : 1, 0); onClose(); }).dica(t("dragonblockc.ajuste.teste.ajuda")));
        antes = n().getLong("pend0") + n().getLong("pend1");
    }

    @Override public void tick() { if (antes != n().getLong("pend0") + n().getLong("pend1")) refazer(); }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(M + TREINO), gl + 8, gt + 6);
        escrever(t(S + "nivel") + ": \u00a78" + n().getInt("nivel") + "  \u00a72+" + Math.min(50, n().getInt("nivel")) + "% TP", gl + 8, gt + 20);
        barra(gl + 8, gt + 31, 240, n().getInt("exp") / (double) Math.max(1, n().getInt("prox")), 0x40C040, n().getInt("exp") + " / " + n().getInt("prox"));
        escrever(t(S + "hoje") + " \u00a78" + t(S + "minutos", n().getInt("tempo")), gl + 8, gt + 43);
        barra(gl + 8, gt + 53, 240, n().getLong("hoje") / (double) Math.max(1, n().getLong("limite")), 0xF0C030, Efeitos.curto(n().getLong("hoje")) + " / " + Efeitos.curto(n().getLong("limite")) + " TP");
        for (int i = 0; i < 2; i++) {
            int y = gt + 66 + i * 26;
            escrever(t(S + "jogo." + i), gl + 8, y + 1);
            escrever("\u00a78" + t(S + "recorde", n().getInt("rec" + i)) + (n().getLong("pend" + i) > 0 ? "  \u00a72+" + Efeitos.curto(n().getLong("pend" + i)) + " TP" : ""), gl + 8, y + 11);
            if (em(mx, my, gl + 8, y, 118, 20)) dica = t(S + "jogo." + i + ".ajuda");
        }
        paragrafo("\u00a78" + t(S + "dica"), gl + 8, gt + 120, 116);
    }

    private void barra(int x, int y, int w, double q, int cor, String s) {
        fill(x, y, x + w, y + 9, 0xFF000000);
        fill(x + 1, y + 1, x + 1 + (int) ((w - 2) * Math.max(0, Math.min(1, q))), y + 8, 0xFF000000 | cor);
        font.drawStringWithShadow(s, x + (w - font.getStringWidth(s)) / 2f, y + 1, 0xFFFFFF);
    }
}
