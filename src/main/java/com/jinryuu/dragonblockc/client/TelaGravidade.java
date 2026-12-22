package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.Recipientes;
import com.jinryuu.dragonblockc.mundo.GravidadeTile;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/** Aparelho de gravidade: combustivel, gravidade escolhida e o botao de atualizar, nas posicoes do original. */
class TelaGravidade extends ContainerScreen<Recipientes.Gravidade> {
    private static final int[] SALTOS = {1, 2, 5, 10, 20, 50, 100, 150, 200, 300, 500, 1000};
    private TextFieldWidget campo;
    private int visto = -1;

    TelaGravidade(Recipientes.Gravidade c, PlayerInventory inv, ITextComponent t) { super(c, inv, t); }

    private static String t(String k, Object... a) { return I18n.format("dragonblockc.gravidade." + k, a); }
    private int valor() { try { return Math.max(1, Math.min(GravidadeTile.MAXIMO, Integer.parseInt(campo.getText()))); } catch (NumberFormatException e) { return 1; } }

    @Override
    protected void init() {
        super.init();
        int w = font.getStringWidth(t("escolher") + ":") + 8;
        campo = new TextFieldWidget(font, guiLeft + 37 + w, guiTop + 18, 34, 12, "");
        campo.setMaxStringLength(4);
        campo.setText(String.valueOf(Math.max(1, container.numeros.get(2))));
        campo.setValidator(q -> q.matches("[0-9]*"));
        children.add(campo);
        addButton(Botao.sinal(guiLeft + 25 + w, guiTop + 19, '<', false, b -> saltar(-1)));
        addButton(Botao.sinal(guiLeft + 74 + w, guiTop + 19, '>', false, b -> saltar(1)));
        String s = t("atualizar");
        int l = font.getStringWidth(s) + 8;
        addButton(Botao.dbc(guiLeft + 165 - l, guiTop + 46, l, 20, s, b -> { PacoteComando.enviar(PacoteComando.Tipo.GRAVIDADE, valor(), 0); onClose(); }));
    }

    /** No celular da para escolher sem abrir o teclado. */
    private void saltar(int d) {
        int v = valor(), i = 0;
        if (d > 0) { while (i < SALTOS.length - 1 && SALTOS[i] <= v) i++; } else { i = SALTOS.length - 1; while (i > 0 && SALTOS[i] >= v) i--; }
        campo.setText(String.valueOf(SALTOS[i]));
    }

    @Override
    public void tick() {
        super.tick();
        campo.tick();
        if (container.numeros.get(2) != visto) { visto = container.numeros.get(2); if (!campo.isFocused()) campo.setText(String.valueOf(Math.max(1, visto))); }
    }

    @Override
    public void render(int x, int y, float parcial) {
        renderBackground();
        super.render(x, y, parcial);
        campo.render(x, y, parcial);
        renderHoveredToolTip(x, y);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int x, int y) {
        String n = title.getFormattedText();
        font.drawString(n, (xSize - font.getStringWidth(n)) / 2f, 6, 0x404040);
        font.drawString(playerInventory.getDisplayName().getFormattedText(), 8, ySize - 94, 0x404040);
        font.drawString(t("escolher") + ":", 25, 21, 0);
        boolean queima = container.numeros.get(0) > 0;
        font.drawString(t("atual") + ": " + (queima ? Math.max(1, container.numeros.get(2)) : 1) + (queima || !container.combustivel.getStackInSlot(0).isEmpty() ? "" : " (" + t("sem_combustivel") + ")"), 25, 32, 0);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float parcial, int x, int y) {
        Gui.usar("gravidade"); Gui.normal();
        Gui.parte(guiLeft, guiTop, 0, 0, xSize, ySize);
        int q = container.numeros.get(0);
        if (q <= 0) return;
        int h = Math.min(13, q * 13 / Math.max(1, container.numeros.get(1)));
        Gui.parte(guiLeft + 5, guiTop + 48 - h, 176, 12 - h, 14, h + 1);
    }

    @Override public boolean keyPressed(int k, int scan, int m) { return campo.isFocused() && k != 256 ? campo.keyPressed(k, scan, m) || k != 257 : super.keyPressed(k, scan, m); }
}
