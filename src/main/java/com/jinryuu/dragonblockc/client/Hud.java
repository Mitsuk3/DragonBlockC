package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.ScouterItem;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.saga.Capitulo;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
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
            scouter(mc, f, larg, alt);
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
        f.drawStringWithShadow(tecnica(), x, y + 30, 0x80D8FF);
        int s = ClienteEstado.recargaRacial / 20;
        f.drawStringWithShadow(I18n.format("dragonblockc.racial." + ClienteEstado.raca) + (s > 0 ? " " + s + "s" : ""), x, y + 40, s > 0 ? 0x888888 : 0x90FF90);
        Forma forma = Forma.porOrdinal(ClienteEstado.forma);
        if (forma != null) {
            f.drawStringWithShadow(I18n.format("dragonblockc.forma." + forma.id), x, y + 50, forma.cor);
            barra(x, y + 61, 80, 2, ClienteEstado.maestria / 100, forma.cor); // maestria
        }
    }

    private static String tecnica() {
        int i = ClienteEstado.tecnica - TecnicasKi.PROPRIA;
        if (i < 0) return I18n.format("dragonblockc.tecnica." + Tecnica.porOrdinal(ClienteEstado.tecnica).id);
        return i < ClienteEstado.tecnicas.size() ? ClienteEstado.tecnicas.get(i).nome : "";
    }

    /** Com muita vida, as fileiras de coracoes cobririam a tela: vira uma barra com numeros no mesmo lugar. */
    @SubscribeEvent
    public static void vida(RenderGameOverlayEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getType() != RenderGameOverlayEvent.ElementType.HEALTH || e.isCanceled() || mc.player == null || mc.player.getMaxHealth() <= 40) return;
        e.setCanceled(true);
        int x = mc.getMainWindow().getScaledWidth() / 2 - 91, y = mc.getMainWindow().getScaledHeight() - ForgeIngameGui.left_height;
        ForgeIngameGui.left_height += 11;
        float vida = mc.player.getHealth(), max = mc.player.getMaxHealth();
        barra(x + 1, y + 1, 79, 7, vida / max, vida < max * 0.2f ? 0xFF4040 : 0xC02020);
        String t = Efeitos.curto(vida) + "/" + Efeitos.curto(max);
        mc.fontRenderer.drawStringWithShadow(t, x + 40 - mc.fontRenderer.getStringWidth(t) / 2f, y + 1, 0xFFFFFF);
        RenderSystem.color4f(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(AbstractGui.GUI_ICONS_LOCATION); // a armadura vem a seguir e conta com esta textura
    }

    /** Leitura do scouter: nome, poder de luta e distancia de quem esta na frente. */
    private static void scouter(Minecraft mc, FontRenderer f, int larg, int alt) {
        ItemStack i = mc.player.getItemStackFromSlot(EquipmentSlotType.HEAD);
        if (!(i.getItem() instanceof ScouterItem)) { lido = null; return; }
        ScouterItem s = (ScouterItem) i.getItem();
        AbstractGui.fill(0, 0, larg, alt, 0x10000000 | s.cor); // vidro colorido
        LivingEntity a = Mira.alvo() != null ? Mira.alvo() : Racas.naMira(mc.player, s.alcance());
        if (a != lido) {
            lido = a;
            contando = 0;
            if (a != null) mc.player.playSound(ModSons.SCOUTER_LIGAR.get(), 0.4f, 1.2f);
        }
        int x = larg / 2 + 34, y = alt / 2 - 30, cor = 0xFF000000 | s.cor;
        if (a == null) { f.drawStringWithShadow("---", x, y, cor); return; }
        contando = Math.min(1, contando + 0.025f);
        long poder = poder(a);
        boolean demais = poder > s.maximo();
        String n = demais ? I18n.format("dragonblockc.scouter.demais", Efeitos.curto(s.maximo())) : Efeitos.curto(poder * (double) contando);
        AbstractGui.fill(x - 3, y - 3, x + Math.max(76, f.getStringWidth(n) + 6), y + 33, 0x70000000);
        f.drawStringWithShadow(a.getDisplayName().getFormattedText(), x, y, 0xFFFFFF);
        f.drawStringWithShadow(n, x, y + 11, demais ? 0xFF4040 : cor);
        f.drawStringWithShadow(Math.round(a.getHealth() / a.getMaxHealth() * 100) + "%  " + Math.round(a.getDistance(mc.player)) + " m", x, y + 22, 0xC0C0C0);
    }
    private static LivingEntity lido;
    private static float contando;

    private static long poder(LivingEntity a) {
        Visual v = ClienteEstado.VISUAIS.get(a.getUniqueID());
        return v != null && v.raca >= 0 ? v.poder : (long) (a.getMaxHealth() * 4 + a.getMaxHealth() * a.getMaxHealth() / 60.0);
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
