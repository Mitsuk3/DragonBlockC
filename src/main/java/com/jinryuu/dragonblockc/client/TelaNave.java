package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.PacoteViagem;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/** Destinos da Nave Espacial. */
public class TelaNave extends Screen {
    private static final String[] PLANETAS = {"terra", "namek", "vegeta"};

    private TelaNave() { super(new TranslationTextComponent("dragonblockc.nave.destino")); }

    public static void abrir() { Minecraft.getInstance().displayGuiScreen(new TelaNave()); }

    private int meioY() { return (int) (height * 0.69) - 4; }
    private static int aqui(World w) { return ModNamek.ehNamek(w) ? 1 : ModMundos.ehVegeta(w) ? 2 : w.getDimension().isSurfaceWorld() ? 0 : -1; }

    @Override
    protected void init() {
        int onde = aqui(Minecraft.getInstance().world);
        for (int i = 0; i < PLANETAS.length; i++) {
            int d = i;
            addButton(Botao.dbc(width / 2 - 75, meioY() - 26 + i * 21, 150, 20, I18n.format("dragonblockc.lugar." + PLANETAS[i]), b -> {
                Rede.CANAL.sendToServer(new PacoteViagem(d));
                Minecraft.getInstance().displayGuiScreen(null);
            })).active = i != onde && onde >= 0;
        }
        addButton(Botao.dbc(width / 2 - 75, meioY() + 38, 150, 20, I18n.format("gui.cancel"), b -> onClose()));
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        // O painel de dentro da nave: 400 x 300 no original, aqui do tamanho da tela.
        int h = height, w = h * 4 / 3;
        Gui.usar("spacepodgui01"); Gui.normal();
        Gui.inteira((width - w) / 2, 0, w, h);
        String t = title.getFormattedText();
        font.drawStringWithShadow(t, (width - w) / 2f + w * 0.27f, h * 0.36f, 0xA0FFA0);
        World m = Minecraft.getInstance().world;
        String aqui = aqui(m) < 0 ? "-" : I18n.format("dragonblockc.lugar." + PLANETAS[aqui(m)]);
        com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
        com.mojang.blaze3d.systems.RenderSystem.translatef((width - w) / 2f + w * 0.65f, h * 0.45f, 0);
        com.mojang.blaze3d.systems.RenderSystem.scalef(h / 380f, h / 380f, 1);
        font.drawStringWithShadow(aqui, 0, 0, 0x40FF60);
        com.mojang.blaze3d.systems.RenderSystem.popMatrix();
        super.render(mx, my, parcial);
    }

    @Override public boolean isPauseScreen() { return false; }
}
