package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.StringTextComponent;

import java.util.Arrays;
import java.util.List;

/** Janela do JRMCore: 256 x 159 no meio da tela, com a barra de paginas embaixo e os botoes de apoio ao lado. */
abstract class TelaDbc extends Screen {
    static final int L = 256, A = 159, PRETO = 0x000000;
    static final int NOVIDADES = 0, FICHA = 1, HABILIDADES = 2, TECNICAS = 3, GRUPO = 4, SERVIDOR = 5, TREINO = 6, SAGA = 7, AJUDA = 8, AJUSTES = 9, AVISOS = 10;
    private static final int[] EMBAIXO = {FICHA, HABILIDADES, TECNICAS, GRUPO, SERVIDOR, TREINO, SAGA}, LADO = {NOVIDADES, AVISOS, AJUDA, AJUSTES};
    static final String M = "dragonblockc.menu.";
    private static int ultima = FICHA;
    /** Canto da janela. */
    protected int gl, gt;
    private final int pagina;

    TelaDbc(int pagina) { super(new StringTextComponent("")); this.pagina = pagina; }

    static void abrir(int p) {
        Minecraft mc = Minecraft.getInstance();
        ultima = p;
        switch (p) {
            case NOVIDADES: mc.displayGuiScreen(new TelaTexto(NOVIDADES)); break;
            case HABILIDADES: mc.displayGuiScreen(new TelaHabilidades()); break;
            case TECNICAS: mc.displayGuiScreen(new TelaTecnicas()); break;
            case GRUPO: mc.displayGuiScreen(new TelaGrupo()); break;
            case SERVIDOR: mc.displayGuiScreen(new TelaTexto(SERVIDOR)); break;
            case TREINO: mc.displayGuiScreen(new TelaTreino()); break;
            case SAGA: mc.displayGuiScreen(new TelaSaga()); break;
            case AJUDA: mc.displayGuiScreen(new TelaTexto(AJUDA)); break;
            case AJUSTES: mc.displayGuiScreen(new TelaAjustes()); break;
            case AVISOS: mc.displayGuiScreen(new TelaTexto(AVISOS)); break;
            default: mc.displayGuiScreen(new TelaFicha());
        }
    }
    static void abrirUltima() { abrir(ultima); }

    static CompoundNBT ficha() { return ClienteEstado.ficha; }
    static String t(String chave, Object... x) { return I18n.format(chave, x); }

    /** Botoes da pagina; a barra do menu entra sozinha. */
    protected abstract void montar();
    /** Conteudo por cima da janela e por baixo dos botoes. */
    protected abstract void pintar(int mx, int my, float parcial);
    protected String janela() { return "gui"; }

    @Override
    protected void init() {
        gl = (width - L) / 2;
        gt = Math.max(4, (height - A - 22) / 2);
        if (pagina >= 0) {
            for (int i = 0; i < EMBAIXO.length; i++) { int p = EMBAIXO[i]; addButton(Botao.menu(gl + 21 * i, gt + 161, p, p == pagina, t(M + p), b -> abrir(p))); }
            int x = Math.min(width - 20, gl + L + 2);
            for (int i = 0; i < LADO.length; i++) { int p = LADO[i]; addButton(Botao.menu(x, gt + 74 + 21 * i, p, p == pagina, t(M + p), b -> abrir(p))); }
        }
        addButton(Botao.sinal(gl + L - 15, gt + 163, 'x', true, b -> onClose()));
        montar();
    }

    protected void refazer() { init(Minecraft.getInstance(), width, height); }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        Gui.usar(janela());
        Gui.normal();
        Gui.parte(gl, gt, 0, 0, L, A);
        dica = null;
        pintar(mx, my, parcial);
        Gui.normal();
        super.render(mx, my, parcial);
        for (Widget w : buttons) if (w instanceof Botao && ((Botao) w).dica != null && w.isHovered()) dica = ((Botao) w).dica;
        if (dica != null) { renderTooltip(font.listFormattedStringToWidth(dica, 190), mx, my); com.mojang.blaze3d.systems.RenderSystem.disableLighting(); }
    }

    protected String dica;
    protected int escrever(String s, int x, int y) { return font.drawString(s, x, y, PRETO); }
    protected void direita(String s, int x, int y) { font.drawString(s, x - font.getStringWidth(s), y, PRETO); }
    protected void meio(String s, int x, int y) { font.drawString(s, x - font.getStringWidth(s) / 2f, y, PRETO); }
    protected static boolean em(int mx, int my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    /** Texto em varias linhas; devolve o y seguinte. */
    protected int paragrafo(String s, int x, int y, int w) { for (String l : font.listFormattedStringToWidth(s, w)) { font.drawString(l, x, y, PRETO); y += 9; } return y; }
    static List<String> lista(String... s) { return Arrays.asList(s); }

    @Override public boolean isPauseScreen() { return false; }

    /** As teclas que abrem o menu tambem fecham. */
    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (super.keyPressed(tecla, scan, mods)) return true;
        if (getFocused() instanceof net.minecraft.client.gui.widget.TextFieldWidget) return false;
        if (Teclas.doMenu(tecla, scan)) { onClose(); return true; }
        return false;
    }
}
