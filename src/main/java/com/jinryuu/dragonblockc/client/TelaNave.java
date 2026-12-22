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

    private static int aqui(World w) { return ModNamek.ehNamek(w) ? 1 : ModMundos.ehVegeta(w) ? 2 : w.getDimension().isSurfaceWorld() ? 0 : -1; }

    @Override
    protected void init() {
        int onde = aqui(Minecraft.getInstance().world);
        for (int i = 0; i < PLANETAS.length; i++) {
            int d = i;
            addButton(new Button(width / 2 - 100, height / 2 - 40 + i * 24, 200, 20, I18n.format("dragonblockc.lugar." + PLANETAS[i]), b -> {
                Rede.CANAL.sendToServer(new PacoteViagem(d));
                Minecraft.getInstance().displayGuiScreen(null);
            })).active = i != onde && onde >= 0;
        }
        addButton(new Button(width / 2 - 100, height / 2 + 40, 200, 20, I18n.format("gui.cancel"), b -> onClose()));
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        drawCenteredString(font, title.getFormattedText(), width / 2, height / 2 - 62, 0xFFDD55);
        super.render(mx, my, parcial);
    }

    @Override public boolean isPauseScreen() { return false; }
}
