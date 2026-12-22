package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Mechas;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.Random;

/** Editor de cabelo mecha a mecha: escolha a face, a mecha e mexa nos cinco ajustes. Arrastar a previa gira a cabeca. */
public class TelaCabelo extends Screen {
    private static final int LARG = 180, CELULA = 17;
    private static final String C = "dragonblockc.cabelo.";
    /** Giro da previa em graus, lido por EventosRender. */
    static float giro;
    private final TelaPersonagem pai;
    private final Visual v;
    private final int[][] m;
    private int face = Mechas.TOPO, mecha = Mechas.inicio(Mechas.TOPO);
    private boolean espelhar = true;
    private String aviso = "";

    TelaCabelo(TelaPersonagem pai, Visual v) {
        super(new TranslationTextComponent(C + "titulo"));
        this.pai = pai;
        this.v = v;
        m = Mechas.ler(v.mechas);
        giro = 25;
    }

    private int esquerda() { return Math.max(100, width / 2 - 40); }
    private int topo() { return Math.max(14, height / 2 - 106); }
    private int gradeY() { return topo() + 20; }
    private int ajusteY(int i) { return gradeY() + 4 * CELULA + 4 + i * 17; }

    @Override
    protected void init() {
        ClienteEstado.VISUAIS.put(Minecraft.getInstance().player.getUniqueID(), v);
        v.cabelo = Visual.CABELO_PROPRIO;
        int x = esquerda(), y = topo();
        for (int f = 0; f < Mechas.FACES; f++) {
            int qual = f;
            botao(x + f * 36, y, 35, 16, C + "face." + f, () -> { face = qual; mecha = Mechas.inicio(qual); }).active = f != face;
        }
        int ox = x + 4 * CELULA + 6, ol = LARG - 4 * CELULA - 6;
        botao(ox, gradeY(), ol, 16, espelhar ? C + "espelho.sim" : C + "espelho.nao", () -> espelhar = !espelhar);
        botao(ox, gradeY() + 17, ol, 16, C + "copiar_face", this::copiarFace);
        botao(ox, gradeY() + 34, ol, 16, C + "limpar_face", () -> { for (int i = 0; i < quantas(); i++) m[Mechas.inicio(face) + i][Mechas.COMPRIMENTO] = 0; });
        botao(ox, gradeY() + 51, ol, 16, C + "acaso", () -> trocar(Mechas.modelo(4, new Random())));
        for (int i = 0; i < Mechas.CAMPOS; i++) {
            int campo = i;
            botao(x + LARG - 42, ajusteY(i), 20, 16, "-", () -> mexer(campo, -1));
            botao(x + LARG - 20, ajusteY(i), 20, 16, "+", () -> mexer(campo, 1));
        }
        int py = ajusteY(5) + 3;
        for (int i = 0; i < 4; i++) {
            int qual = i;
            botao(x + i * 45, py, 44, 16, C + "modelo." + i, () -> trocar(Mechas.modelo(qual, null)));
        }
        botao(x, py + 18, 89, 16, C + "copiar", () -> {
            Minecraft.getInstance().keyboardListener.setClipboardString(Mechas.escrever(m));
            aviso = C + "copiado";
        });
        botao(x + 91, py + 18, 89, 16, C + "colar", () -> {
            String s = Minecraft.getInstance().keyboardListener.getClipboardString().trim();
            boolean ok = Mechas.valido(s);
            if (ok) trocar(Mechas.ler(s));
            aviso = ok ? C + "colado" : C + "invalido";
        });
        botao(x, py + 37, LARG, 18, "gui.done", this::onClose);
    }

    private Button botao(int x, int y, int l, int a, String chave, Runnable acao) {
        return addButton(new Botao(x, y, l, a, I18n.format(chave), b -> { aviso = ""; acao.run(); guardar(); init(Minecraft.getInstance(), width, height); }));
    }

    private int quantas() { return Mechas.COLUNAS[face] * Mechas.LINHAS[face]; }
    private void guardar() { v.mechas = Mechas.escrever(m); }
    private void trocar(int[][] novo) { for (int i = 0; i < m.length; i++) m[i] = novo[i].clone(); }

    /** A mesma mecha do outro lado da cabeca, ou -1 se for ela mesma. */
    private int outra(int i) {
        int n = i - Mechas.inicio(face), col = n % Mechas.COLUNAS[face], lin = n / Mechas.COLUNAS[face];
        if (face == Mechas.ESQUERDA) return Mechas.indice(Mechas.DIREITA, col, lin);
        if (face == Mechas.DIREITA) return Mechas.indice(Mechas.ESQUERDA, col, lin);
        return Mechas.indice(face, Mechas.COLUNAS[face] - 1 - col, lin);
    }

    private void refletir(int i) {
        if (!espelhar) return;
        int[] a = m[i].clone();
        if (face < Mechas.ESQUERDA) a[Mechas.LADO] = 16 - a[Mechas.LADO];
        m[outra(i)] = a;
    }

    private void mexer(int campo, int quanto) {
        if (hasShiftDown()) quanto *= 4;
        m[mecha][campo] = Math.max(0, Math.min(Mechas.MAXIMO[campo], m[mecha][campo] + quanto));
        refletir(mecha);
    }

    private void copiarFace() {
        int[] a = m[mecha].clone();
        for (int i = 0; i < quantas(); i++) { m[Mechas.inicio(face) + i] = a.clone(); if (i % Mechas.COLUNAS[face] < Mechas.COLUNAS[face] / 2 || face >= Mechas.ESQUERDA) refletir(Mechas.inicio(face) + i); }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        for (int i = 0; i < quantas(); i++) {
            int x = esquerda() + i % Mechas.COLUNAS[face] * CELULA, y = gradeY() + i / Mechas.COLUNAS[face] * CELULA;
            if (mx >= x && mx < x + CELULA - 1 && my >= y && my < y + CELULA - 1) { mecha = Mechas.inicio(face) + i; return true; }
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int botao, double dx, double dy) {
        if (mx < esquerda() - 6) { giro += (float) dx * 1.6f; return true; }
        return super.mouseDragged(mx, my, botao, dx, dy);
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        int px = Math.max(48, esquerda() - 78), tam = Math.min(95, height / 3);
        CabeloProprio.destaque = mecha;
        InventoryScreen.drawEntityOnScreen(px, topo() + 60 + tam * 3 / 2, tam, 0, 0, Minecraft.getInstance().player);
        CabeloProprio.destaque = -1;
        int x = esquerda();
        Gui.janela("gui", x - 7, topo() - 6, LARG + 14, Math.min(height, ajusteY(5) + 66) - topo(), 256, 159);
        drawCenteredString(font, title.getFormattedText(), px, 6, 0xFFDD55);
        for (int i = 0; i < quantas(); i++) {
            int n = Mechas.inicio(face) + i, cx = x + i % Mechas.COLUNAS[face] * CELULA, cy = gradeY() + i / Mechas.COLUNAS[face] * CELULA;
            fill(cx, cy, cx + CELULA - 1, cy + CELULA - 1, n == mecha ? 0xFFFF40FF : 0xFF000000);
            int g = 40 + m[n][Mechas.COMPRIMENTO] * 13; // mais claro = mais comprida
            fill(cx + 1, cy + 1, cx + CELULA - 2, cy + CELULA - 2, 0xFF000000 | g << 16 | g << 8 | g / 2);
        }
        for (int i = 0; i < Mechas.CAMPOS; i++) {
            int valor = m[mecha][i] - (i >= Mechas.INCLINA ? 8 : 0);
            font.drawString(I18n.format(C + "campo." + i), x, ajusteY(i) + 4, 0);
            font.drawString(String.valueOf(valor), x + LARG - 58 - font.getStringWidth(String.valueOf(valor)) / 2f, ajusteY(i) + 4, 0x0000A0);
        }
        drawCenteredString(font, I18n.format(aviso.isEmpty() ? C + "girar" : aviso), px, height - 14, aviso.isEmpty() ? 0x999999 : 0xFFDD55);
        super.render(mx, my, parcial);
    }

    @Override
    public void removed() {
        pai.restaurar(); // se a tela anterior reabrir, ela recoloca a previa
        super.removed();
    }

    @Override public void onClose() { Minecraft.getInstance().displayGuiScreen(pai); }
    @Override public boolean isPauseScreen() { return false; }
}
