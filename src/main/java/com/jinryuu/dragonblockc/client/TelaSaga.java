package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.rede.PacoteSaga;
import com.jinryuu.dragonblockc.rede.Rede;
import com.jinryuu.dragonblockc.saga.Capitulo;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.List;

/** Diario da saga (tecla J): duas trilhas, capitulos feitos, atual e proximos, e o botao de comecar. */
public class TelaSaga extends Screen {
    private static final int LINHA = 14, FEITO = 0x60D060, ATUAL = 0xFFD040, TRANCADO = 0x777777;
    private int trilha = SagaCliente.trilha == 1 ? 1 : 0, escolhido, topoLista;

    public TelaSaga() { super(new TranslationTextComponent("dragonblockc.saga.diario")); }

    private List<Capitulo> lista() { return SagaCliente.lista(trilha); }
    private int feitos() { return SagaCliente.indice(trilha); }
    private int larg() { return Math.min(380, width - 20); }
    private int esq() { return (width - larg()) / 2; }
    private int topo() { return 44; }
    private int visiveis() { return Math.max(3, (height - topo() - 40) / LINHA); }
    private int meio() { return esq() + larg() * 2 / 5; }

    @Override
    protected void init() {
        int w = larg() / 2 - 2;
        Button a = addButton(new Button(esq(), 20, w, 20, I18n.format("dragonblockc.saga.principal"), b -> trocar(0)));
        Button r = addButton(new Button(esq() + w + 4, 20, w, 20, I18n.format("dragonblockc.saga.raca"), b -> trocar(1)));
        a.active = trilha != 0;
        r.active = trilha != 1;
        escolhido = MathHelper.clamp(feitos(), 0, lista().size() - 1);
        topoLista = MathHelper.clamp(escolhido - visiveis() / 2, 0, Math.max(0, lista().size() - visiveis()));

        boolean fim = feitos() >= lista().size(), rodando = SagaCliente.ativo && SagaCliente.trilha == trilha;
        String chave = fim ? "dragonblockc.saga.repetir" : rodando ? "dragonblockc.saga.reiniciar" : "dragonblockc.saga.comecar";
        Button c = addButton(new Button(meio() + 6, height - 32, larg() * 3 / 5 - 6, 20, I18n.format(chave), b -> {
            Rede.CANAL.sendToServer(PacoteSaga.comecar(fim ? -1 : trilha));
            onClose();
        }));
        c.active = !fim || trilha == 0; // o Caminho da Raca nao se repete
    }

    private void trocar(int t) { trilha = t; init(minecraft, width, height); }

    @Override
    public boolean mouseScrolled(double x, double y, double d) {
        topoLista = MathHelper.clamp(topoLista - (int) Math.signum(d) * 2, 0, Math.max(0, lista().size() - visiveis()));
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int botao) {
        int i = topoLista + (int) Math.floor((y - topo()) / LINHA);
        if (x >= esq() && x < meio() && y >= topo() && i < Math.min(lista().size(), topoLista + visiveis())) { escolhido = i; return true; }
        return super.mouseClicked(x, y, botao);
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        drawCenteredString(font, title.getFormattedText(), width / 2, 7, ATUAL);
        int fundo = topo() + visiveis() * LINHA;
        fill(esq(), topo() - 2, meio(), fundo, 0xA0000000);
        fill(meio() + 6, topo() - 2, esq() + larg(), fundo, 0xA0000000);

        List<Capitulo> l = lista();
        for (int i = topoLista; i < Math.min(l.size(), topoLista + visiveis()); i++) {
            int y = topo() + (i - topoLista) * LINHA;
            if (i == escolhido) fill(esq(), y - 1, meio(), y + LINHA - 2, 0x50FFFFFF);
            String t = i > feitos() ? (i + 1) + ". ???" : (i + 1) + ". " + I18n.format("dragonblockc.saga." + l.get(i).id + ".titulo");
            font.drawStringWithShadow(font.trimStringToWidth(t, meio() - esq() - 8), esq() + 4, y + 1, i < feitos() ? FEITO : i == feitos() ? ATUAL : TRANCADO);
        }

        int x = meio() + 12, y = topo() + 4, w = esq() + larg() - x - 6;
        if (escolhido > feitos()) {
            texto(I18n.format("dragonblockc.saga.trancado"), x, y, w, TRANCADO);
        } else {
            Capitulo c = l.get(escolhido);
            y = texto(I18n.format("dragonblockc.saga." + c.id + ".titulo"), x, y, w, ATUAL) + 4;
            y = texto(I18n.format("dragonblockc.saga." + c.id + ".texto"), x, y, w, 0xFFFFFF) + 6;
            y = texto(I18n.format("dragonblockc.saga.objetivo", I18n.format("dragonblockc.saga." + c.id + ".objetivo")), x, y, w, 0x80D8FF) + 4;
            y = texto(I18n.format("dragonblockc.saga.premio", c.premio), x, y, w, 0xFFDD55);
            if (escolhido < feitos()) texto(I18n.format("dragonblockc.saga.completo"), x, y + 4, w, FEITO);
            else if (SagaCliente.ativo && SagaCliente.trilha == trilha && c.meta > 1 && c.tipo != Capitulo.Tipo.FORMA) {
                texto(SagaCliente.progresso + " / " + SagaCliente.meta, x, y + 4, w, ATUAL);
            }
        }
        super.render(mx, my, parcial);
    }

    private int texto(String t, int x, int y, int w, int cor) {
        for (String s : font.listFormattedStringToWidth(t, w)) { font.drawStringWithShadow(s, x, y, cor); y += 10; }
        return y;
    }

    @Override public boolean isPauseScreen() { return false; }
}
