package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.Recipientes;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/** Espacos extras (Ctrl + inventario), com o desenho e as posicoes do original. */
class TelaEspacos extends ContainerScreen<Recipientes.Extras> {
    private int mx, my;

    TelaEspacos(Recipientes.Extras c, PlayerInventory inv, ITextComponent t) { super(c, inv, t); }

    @Override
    public void render(int x, int y, float parcial) {
        mx = x; my = y;
        renderBackground();
        super.render(x, y, parcial);
        renderHoveredToolTip(x, y);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int x, int y) {
        String[] n = {I18n.format("dragonblockc.espacos.peso"), I18n.format("dragonblockc.espacos.corpo"), I18n.format("dragonblockc.espacos.cabeca")};
        font.drawString(font.trimStringToWidth(title.getFormattedText(), 53), 82, 12, 0x404040);
        for (int i = 0; i < 3; i++) font.drawString(font.trimStringToWidth(n[i], 35), 100, 66 - i * 18, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float parcial, int x, int y) {
        Gui.usar("ci"); Gui.normal();
        Gui.parte(guiLeft, guiTop, 0, 0, xSize, ySize);
        InventoryScreen.drawEntityOnScreen(guiLeft + 51, guiTop + 75, 30, guiLeft + 51 - mx, guiTop + 25 - my, minecraft.player);
    }

    /** As mesmas teclas que abrem o menu do mod fecham a tela, como no original. */
    @Override
    public boolean keyPressed(int k, int scan, int m) {
        if (Teclas.doMenu(k, scan)) { onClose(); return true; }
        return super.keyPressed(k, scan, m);
    }
}
