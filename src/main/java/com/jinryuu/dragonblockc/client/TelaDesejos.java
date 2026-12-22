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
    private static final int LARGURA = 150, ALTURA = 20, ESPACO = 4, TOPO = 50;
    private final int entidade, restantes;
    private final boolean porunga, escolhendoCor;

    private TelaDesejos(int entidade, boolean porunga, int restantes, boolean escolhendoCor) {
        super(new StringTextComponent(porunga ? "Porunga" : "Shenron"));
        this.entidade = entidade; this.porunga = porunga; this.restantes = restantes; this.escolhendoCor = escolhendoCor;
    }

    public static void abrir(int entidade, boolean porunga, int restantes) {
        Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, false));
    }

    private int x(int i) { return width / 2 + (i % 2 == 0 ? -LARGURA - ESPACO / 2 : ESPACO / 2); }
    private int y(int i) { return TOPO + (i / 2) * (ALTURA + ESPACO); }

    @Override
    protected void init() {
        int linhas;
        if (escolhendoCor) {
            for (int i = 0; i < CORES.length; i++) {
                final int cor = CORES[i];
                addButton(new Button(x(i), y(i), LARGURA, ALTURA, I18n.format("dragonblockc.cor." + CORES_ID[i]), b -> pedir(Desejo.COR_AURA, cor)));
            }
            linhas = (CORES.length + 1) / 2;
        } else {
            List<Desejo> desejos = Desejo.lista(porunga);
            for (int i = 0; i < desejos.size(); i++) {
                final Desejo d = desejos.get(i);
                addButton(new Button(x(i), y(i), LARGURA, ALTURA, I18n.format("dragonblockc.desejo." + d.id), b -> escolher(d)));
            }
            linhas = (desejos.size() + 1) / 2;
        }
        addButton(new Button(width / 2 - LARGURA / 2, TOPO + linhas * (ALTURA + ESPACO) + 8, LARGURA, ALTURA,
                I18n.format(escolhendoCor ? "gui.back" : "dragonblockc.desejo.depois"), b -> voltar()));
    }

    private void escolher(Desejo d) {
        if (d == Desejo.COR_AURA) Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, true));
        else pedir(d, 0);
    }

    private void pedir(Desejo d, int cor) {
        Rede.CANAL.sendToServer(new PacoteDesejo(entidade, d.ordinal(), cor));
        Minecraft.getInstance().displayGuiScreen(null); // com desejos sobrando, o servidor reabre a tela
    }

    private void voltar() {
        if (escolhendoCor) abrir(entidade, porunga, restantes);
        else Minecraft.getInstance().displayGuiScreen(null);
    }

    @Override
    public void render(int mouseX, int mouseY, float parcial) {
        renderBackground();
        drawCenteredString(font, title.getFormattedText(), width / 2, 16, 0xFFDD55);
        drawCenteredString(font, I18n.format(escolhendoCor ? "dragonblockc.desejo.qual_cor" : "dragonblockc.desejo.restantes", restantes),
                width / 2, 30, 0xFFFFFF);
        super.render(mouseX, mouseY, parcial);
        if (escolhendoCor) {
            for (int i = 0; i < CORES.length; i++) fill(x(i) + 4, y(i) + 5, x(i) + 14, y(i) + 15, 0xFF000000 | CORES[i]);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
