package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Barra de ki, liberacao de poder e TP. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Hud {
    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameSettings.hideGUI) return;
        FontRenderer f = mc.fontRenderer;
        int x = 6, y = 6, larg = 100;
        double frac = ClienteEstado.kiMax > 0 ? Math.min(1.0, (double) ClienteEstado.ki / ClienteEstado.kiMax) : 0;
        AbstractGui.fill(x - 1, y - 1, x + larg + 1, y + 7, 0xAA000000);
        AbstractGui.fill(x, y, x + (int) (larg * frac), y + 6, ClienteEstado.carregando ? 0xFF55FFFF : 0xFF2090FF);
        f.drawStringWithShadow("Ki " + ClienteEstado.ki + "/" + ClienteEstado.kiMax, x, y + 9, 0xFFFFFF);
        f.drawStringWithShadow("Liberação " + ClienteEstado.lib + "%   TP " + ClienteEstado.tp, x, y + 19, 0xFFDD55);
        if (ClienteEstado.raca >= 0) {
            f.drawStringWithShadow(I18n.format("dragonblockc.raca." + ClienteEstado.raca), x, y + 29, 0xAAAAAA);
        }
        f.drawStringWithShadow(I18n.format("dragonblockc.tecnica." + com.jinryuu.dragonblockc.ki.Tecnica.porOrdinal(ClienteEstado.tecnica).id), x, y + 39, 0x80D8FF);
        com.jinryuu.dragonblockc.core.Forma forma = com.jinryuu.dragonblockc.core.Forma.porOrdinal(ClienteEstado.forma);
        if (forma != null) {
            f.drawStringWithShadow(I18n.format("dragonblockc.forma." + forma.id), x, y + 49, forma.cor | 0xFF000000);
        }
    }
}
