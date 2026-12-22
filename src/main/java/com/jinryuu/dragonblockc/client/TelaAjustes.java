package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import net.minecraftforge.common.ForgeConfigSpec;

/** Ajustes: pagina do jogador (servidor) e pagina da tela (cliente). */
class TelaAjustes extends TelaDbc {
    private static final String S = "dragonblockc.ajuste.";
    private static int aba;
    private int linha;

    TelaAjustes() { super(AJUSTES); }

    private void opcao(int bit, boolean invertida) {
        boolean liga = ClienteEstado.op(bit);
        int y = gt + 22 + linha++ * 15;
        addButton(new Botao(gl + 188, y - 3, 60, 14, t(liga != invertida ? "options.on" : "options.off"), b -> {
            PacoteComando.enviar(PacoteComando.Tipo.OPCAO, bit, liga ? 0 : 1);
            ClienteEstado.ficha.putInt("op", ClienteEstado.ficha.getInt("op") ^ 1 << bit);
            refazer();
        }));
    }
    private void chave(ForgeConfigSpec.BooleanValue c) {
        int y = gt + 22 + linha++ * (aba == 1 ? 18 : 20);
        addButton(new Botao(gl + 188, y - 5, 60, 18, t(c.get() ? "options.on" : "options.off"), b -> { Ajustes.mudar(c, !c.get()); refazer(); }));
    }
    private void numero(ForgeConfigSpec.IntValue c, int passo, int min, int max) {
        int y = gt + 22 + linha++ * (aba == 1 ? 18 : 20);
        addButton(Botao.sinal(gl + 188, y - 1, '<', false, b -> { Ajustes.mudar(c, c.get() - passo < min ? max : c.get() - passo); refazer(); }));
        addButton(Botao.sinal(gl + 238, y - 1, '>', false, b -> { Ajustes.mudar(c, c.get() + passo > max ? min : c.get() + passo); refazer(); }));
    }

    @Override
    protected void montar() {
        linha = 0;
        addButton(Botao.aba(gl + 10, gt - 19, 76, t(S + "aba.0"), aba == 0, b -> { aba = 0; refazer(); }));
        addButton(Botao.aba(gl + 88, gt - 19, 76, t(S + "aba.1"), aba == 1, b -> { aba = 1; refazer(); }));
        addButton(Botao.aba(gl + 166, gt - 19, 76, t(S + "aba.2"), aba == 2, b -> { aba = 2; refazer(); }));
        if (aba == 0) {
            opcao(Ficha.SEM_PRESSAO, true); opcao(Ficha.SEM_DESTRUICAO, true); opcao(Ficha.PROTECAO, false); opcao(Ficha.PUNHO, false); opcao(Ficha.CENA_SEMPRE, false);
            int y = gt + 22 + linha++ * 15;
            boolean teste = ClienteEstado.op(Ficha.TESTE);
            addButton(new Botao(gl + 188, y - 3, 60, 14, t(teste ? "options.on" : "options.off"), b -> { PacoteComando.enviar(PacoteComando.Tipo.TESTE, teste ? 0 : 1, 0); onClose(); }));
        } else if (aba == 1) {
            numero(Ajustes.ENERGIA, 1, 0, 3); numero(Ajustes.CORPO, 1, 0, 3); numero(Ajustes.X, 10, 0, 300); numero(Ajustes.Y, 10, 0, 200); numero(Ajustes.TAMANHO, 10, 50, 200); numero(Ajustes.IMPACTO, 25, 0, 200); numero(Ajustes.MIRA, 1, 0, 6);
        } else {
            chave(Ajustes.TEXTOS); chave(Ajustes.TECNICAS); chave(Ajustes.ICONES); chave(Ajustes.SAGA); chave(Ajustes.CORACOES); chave(Ajustes.NUMEROS);
        }
    }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(M + AJUSTES), gl + 8, gt + 6);
        String[] n = aba == 0 ? new String[]{"pressao", "destruicao", "protecao", "punho", "cenas", "teste"}
                : aba == 1 ? new String[]{"energia", "corpo", "x", "y", "tamanho", "impacto", "mira"} : new String[]{"textos", "tecnicas", "icones", "saga", "coracoes", "numeros"};
        int[] v = {Ajustes.ENERGIA.get(), Ajustes.CORPO.get(), Ajustes.X.get(), Ajustes.Y.get(), Ajustes.TAMANHO.get(), Ajustes.IMPACTO.get(), Ajustes.MIRA.get()};
        for (int i = 0; i < n.length; i++) {
            int y = aba == 0 ? gt + 22 + i * 15 : gt + 22 + i * (aba == 1 ? 18 : 20);
            escrever(t(S + n[i]), gl + 8, y);
            if (aba == 1 && i < v.length) meio("\u00a78" + (i < 2 ? v[i] + 1 : v[i] + (i == 4 || i == 5 ? "%" : "")), gl + 218, y);
            if (em(mx, my, gl + 8, y - 2, 175, 12)) dica = t(S + n[i] + ".ajuda");
        }
    }
}
