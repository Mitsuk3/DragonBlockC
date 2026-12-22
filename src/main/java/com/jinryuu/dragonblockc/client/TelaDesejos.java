package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.Desejo;
import com.jinryuu.dragonblockc.rede.PacoteDesejo;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.StringTextComponent;

import java.util.List;

/** Lista de desejos do Shenron/Porunga; o desejo de cor da aura abre uma paleta. */
public class TelaDesejos extends Screen {
    private static final String[] CORES_ID = {"branca", "azul", "vermelha", "amarela", "verde", "roxa", "rosa", "laranja"};
    private static final int[] CORES = {0xFFFFFF, 0x30A0FF, 0xFF3030, 0xFFE030, 0x40FF50, 0xA040FF, 0xFF80C0, 0xFF9020};
    private static final int LARGURA = 150, ALTURA = 17, ESPACO = 1, TOPO = 34;
    private final int entidade, restantes;
    private final boolean porunga;
    /** 0 lista de desejos, 1 cores, 2 mortos, 3 planetas. */
    private final int etapa;
    private final boolean escolhendoCor;
    private final List<String> mortos;
    private static final String[] PLANETAS = {"terra", "namek", "vegeta"};

    private TelaDesejos(int entidade, boolean porunga, int restantes, int etapa, List<String> mortos) {
        super(new StringTextComponent(porunga ? "Porunga" : "Shenron"));
        this.entidade = entidade; this.porunga = porunga; this.restantes = restantes; this.etapa = etapa; this.escolhendoCor = etapa == 1; this.mortos = mortos;
    }

    public static void abrir(int entidade, boolean porunga, int restantes, List<String> mortos) {
        Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, 0, mortos));
    }

    private int fundo;
    private int x(int i) { return width / 2 + (i % 2 == 0 ? -LARGURA - ESPACO / 2 : ESPACO / 2); }
    private int y(int i) { return TOPO + (i / 2) * (ALTURA + ESPACO); }

    @Override
    protected void init() {
        int linhas;
        if (escolhendoCor) {
            for (int i = 0; i < CORES.length; i++) {
                final int cor = CORES[i];
                addButton(Botao.dbc(x(i), y(i), LARGURA, ALTURA, I18n.format("dragonblockc.cor." + CORES_ID[i]), b -> pedir(Desejo.COR_AURA, cor, "")));
            }
            linhas = (CORES.length + 1) / 2;
        } else if (etapa == 2) {
            int n = Math.min(14, mortos.size() / 2);
            for (int i = 0; i < n; i++) {
                final String id = mortos.get(i * 2);
                addButton(Botao.dbc(x(i), y(i), LARGURA, ALTURA, mortos.get(i * 2 + 1), b -> pedir(Desejo.REVIVER_OUTRO, 0, id)));
            }
            linhas = (n + 1) / 2;
        } else if (etapa == 3) {
            for (int i = 0; i < PLANETAS.length; i++) {
                final int p = i;
                addButton(Botao.dbc(x(i), y(i), LARGURA, ALTURA, I18n.format("dragonblockc.lugar." + PLANETAS[i]), b -> pedir(Desejo.PLANETA, p, "")));
            }
            linhas = 2;
        } else {
            List<Desejo> desejos = Desejo.lista(porunga);
            for (int i = 0; i < desejos.size(); i++) {
                final Desejo d = desejos.get(i);
                addButton(Botao.dbc(x(i), y(i), LARGURA, ALTURA, I18n.format("dragonblockc.desejo." + d.id), b -> escolher(d))).active = d != Desejo.REVIVER_OUTRO && d != Desejo.REVIVER_TODOS || !mortos.isEmpty();
            }
            linhas = (desejos.size() + 1) / 2;
        }
        fundo = linhas;
        addButton(Botao.dbc(width / 2 - LARGURA / 2, TOPO + linhas * (ALTURA + ESPACO) + 4, LARGURA, ALTURA,
                I18n.format(etapa > 0 ? "gui.back" : "dragonblockc.desejo.depois"), b -> voltar()));
    }

    private void escolher(Desejo d) {
        int e = d == Desejo.COR_AURA ? 1 : d == Desejo.REVIVER_OUTRO ? 2 : d == Desejo.PLANETA ? 3 : 0;
        if (e > 0) Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, e, mortos));
        else pedir(d, 0, "");
    }

    private void pedir(Desejo d, int cor, String quem) {
        Rede.CANAL.sendToServer(new PacoteDesejo(entidade, d.ordinal(), cor, quem));
        Minecraft.getInstance().displayGuiScreen(null); // com desejos sobrando, o servidor reabre a tela
    }

    private void voltar() {
        if (etapa > 0) abrir(entidade, porunga, restantes, mortos);
        else Minecraft.getInstance().displayGuiScreen(null);
    }

    @Override
    public void render(int mouseX, int mouseY, float parcial) {
        renderBackground();
        Gui.janela("wish", width / 2 - LARGURA - 10, 4, LARGURA * 2 + 20, TOPO + fundo * (ALTURA + ESPACO) + 26, 180, 189);
        font.drawString(title.getFormattedText(), width / 2f - font.getStringWidth(title.getFormattedText()) / 2f, 10, 0x702000);
        meio(I18n.format(escolhendoCor ? "dragonblockc.desejo.qual_cor" : etapa == 2 ? "dragonblockc.desejo.quem" : etapa == 3 ? "dragonblockc.nave.destino" : "dragonblockc.desejo.restantes", restantes));
        super.render(mouseX, mouseY, parcial);
        if (escolhendoCor) {
            for (int i = 0; i < CORES.length; i++) fill(x(i) + 4, y(i) + 5, x(i) + 14, y(i) + 15, 0xFF000000 | CORES[i]);
        }
    }

    private void meio(String s) { font.drawString(s, width / 2f - font.getStringWidth(s) / 2f, 21, 0); }

    @Override
    public boolean isPauseScreen() { return false; }
}
