package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.saga.Capitulo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ki, forma com maestria, tecnica, alvo travado e objetivo da saga. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Hud {
    private static float kiMostrado;

    /** Durante a cena, some tudo o que nao for a propria cena. */
    @SubscribeEvent
    public static void esconder(RenderGameOverlayEvent.Pre e) {
        if (Cinema.ativo() && e.getType() != RenderGameOverlayEvent.ElementType.ALL && e.getType() != RenderGameOverlayEvent.ElementType.CHAT) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void desenhar(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        FontRenderer f = mc.fontRenderer;
        int larg = mc.getMainWindow().getScaledWidth(), alt = mc.getMainWindow().getScaledHeight();
        if (!mc.gameSettings.hideGUI && !Cinema.ativo() && ClienteEstado.raca >= 0) {
            jogador(mc, f);
            alvo(f, larg);
            saga(f, larg, alt);
        }
        Efeitos.tela(f, larg, alt, e.getPartialTicks());
    }

    private static void barra(int x, int y, int w, int h, double frac, int cor) {
        AbstractGui.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xB0000000);
        AbstractGui.fill(x, y, x + (int) (w * MathHelper.clamp(frac, 0, 1)), y + h, 0xFF000000 | cor);
    }

    private static int clarear(int c, float q) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        return (int) (r + (255 - r) * q) << 16 | (int) (g + (255 - g) * q) << 8 | (int) (b + (255 - b) * q);
    }

    private static void jogador(Minecraft mc, FontRenderer f) {
        int x = 6, y = 6;
        float frac = ClienteEstado.kiMax > 0 ? Math.min(1f, (float) ((double) ClienteEstado.ki / ClienteEstado.kiMax)) : 0;
        kiMostrado += (frac - kiMostrado) * 0.15f; // a barra desliza em vez de pular
        float pulso = (MathHelper.sin(mc.player.ticksExisted * (ClienteEstado.carregando ? 0.5f : 0.15f)) + 1) / 2;
        int cor = frac < 0.15f ? 0xFF4040 : 0x2090FF;
        if (ClienteEstado.carregando || frac >= 0.999f || frac < 0.15f) cor = clarear(cor, pulso * 0.5f);
        barra(x, y, 110, 7, kiMostrado, cor);
        f.drawStringWithShadow("Ki " + Efeitos.curto(ClienteEstado.ki) + "/" + Efeitos.curto(ClienteEstado.kiMax) + "  " + ClienteEstado.lib + "%", x, y + 10, 0xFFFFFF);
        f.drawStringWithShadow("TP " + Efeitos.curto(ClienteEstado.tp), x, y + 20, 0xFFDD55);
        f.drawStringWithShadow(I18n.format("dragonblockc.tecnica." + Tecnica.porOrdinal(ClienteEstado.tecnica).id), x, y + 30, 0x80D8FF);
        int s = ClienteEstado.recargaRacial / 20;
        f.drawStringWithShadow(I18n.format("dragonblockc.racial." + ClienteEstado.raca) + (s > 0 ? " " + s + "s" : ""), x, y + 40, s > 0 ? 0x888888 : 0x90FF90);
        Forma forma = Forma.porOrdinal(ClienteEstado.forma);
        if (forma != null) {
            f.drawStringWithShadow(I18n.format("dragonblockc.forma." + forma.id), x, y + 50, forma.cor);
            barra(x, y + 61, 80, 2, ClienteEstado.maestria / 100, forma.cor); // maestria
        }
    }

    private static void alvo(FontRenderer f, int larg) {
        LivingEntity a = Mira.alvo();
        if (a == null) return;
        int w = 140, x = (larg - w) / 2, y = 34;
        Efeitos.centro(f, a.getDisplayName().getFormattedText(), larg / 2, y - 11, 0xFFFFFF, 1, 1);
        barra(x, y, w, 4, a.getHealth() / a.getMaxHealth(), 0xE03030);
    }

    private static void saga(FontRenderer f, int larg, int alt) {
        Capitulo c = SagaCliente.atual();
        if (c == null) return;
        String t = I18n.format("dragonblockc.saga." + c.id + ".titulo"), o = I18n.format("dragonblockc.saga." + c.id + ".objetivo");
        if (c.meta > 1 && c.tipo != Capitulo.Tipo.FORMA) o += "  " + SagaCliente.progresso + "/" + SagaCliente.meta;
        int y = alt / 2 - 30;
        f.drawStringWithShadow(t, larg - f.getStringWidth(t) - 5, y, 0xFFD040);
        for (String s : f.listFormattedStringToWidth(o, 130)) { y += 10; f.drawStringWithShadow(s, larg - f.getStringWidth(s) - 5, y, 0xFFFFFF); }
    }
}
