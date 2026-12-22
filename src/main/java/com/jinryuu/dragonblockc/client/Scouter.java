package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.ScouterItem;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** DBC ScouterOS 1.0: o visor do original, com as quatro funcoes (F4): procurar, distancia, poder de luta e radar das esferas. */
class Scouter {
    private static final String[] LETRA = {"r", "b", "g", "pi", "p", "y"};
    private static int funcao, ligado, rachado;
    private static LivingEntity lido;
    private static float contando;

    static void trocar(Minecraft mc) {
        if (!(mc.player.getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() instanceof ScouterItem)) return;
        funcao = (funcao + 1) % 4;
        contando = 0;
        mc.player.playSound(ModSons.SCOUTER_LIGAR.get(), 0.4f, 1.4f);
    }

    static long poder(LivingEntity a) {
        Visual v = ClienteEstado.VISUAIS.get(a.getUniqueID());
        return v != null && v.raca >= 0 ? v.poder : (long) (a.getMaxHealth() * 4 + a.getMaxHealth() * a.getMaxHealth() / 60.0);
    }

    private static void camada(String n, int cor, float a, int larg, int alt) { Gui.usar("scouter/" + n); Gui.cor(cor, a); Gui.inteira(0, 0, larg, alt); Gui.normal(); }

    static void desenhar(Minecraft mc, FontRenderer f, int larg, int alt) {
        ItemStack i = mc.player.getItemStackFromSlot(EquipmentSlotType.HEAD);
        if (!(i.getItem() instanceof ScouterItem) || mc.gameSettings.thirdPersonView != 0) { lido = null; ligado = 0; rachado = 0; return; }
        ScouterItem s = (ScouterItem) i.getItem();
        int qual = 5;
        for (int k = 0; k < 6; k++) if (ScouterItem.CORES[k] == s.cor) qual = k;
        camada("scouter" + LETRA[qual] + "0", 0xFFFFFF, 1, larg, alt);
        if (rachado > 0) { camada("crack" + Math.min(3, 1 + rachado / 60), 0xFFFFFF, 1, larg, alt); rachado--; }
        int cx = larg / 7, cy = alt * 2 / 5;
        if (++ligado < 100) { camada("intro", 0xFFFFFF, Math.min(1, ligado / 20f), larg, alt); return; }
        camada("func" + (funcao + 1), 0xFFFFFF, 1, larg, alt);
        LivingEntity a = Mira.alvo() != null ? Mira.alvo() : funcao == 0 ? maisForte(mc, s) : Racas.naMira(mc.player, s.alcance());
        if (a != lido) { lido = a; contando = 0; if (a != null) mc.player.playSound(ModSons.SCOUTER_LIGAR.get(), 0.3f, 1.2f); }
        contando = Math.min(1, contando + 0.02f);
        int cor = 0xFFE040;
        if (funcao == 3) { esferas(mc, f, cx, cy, larg, alt); return; }
        if (a == null) { centro(f, "---", cx, cy, cor); return; }
        centro(f, f.trimStringToWidth(a.getDisplayName().getString(), larg / 4), cx, alt / 4 - 2, 0xFFFFFF);
        double dx = a.getPosX() - mc.player.getPosX(), dz = a.getPosZ() - mc.player.getPosZ();
        if (funcao == 0) { seta(mc, dx, dz, a.getPosY() - mc.player.getPosY(), larg, alt); centro(f, Math.round(a.getDistance(mc.player)) + " m", cx, cy + 14, cor); return; }
        if (funcao == 1) { camada("tavolsag", 0xFFFFFF, 1, larg, alt); centro(f, String.format("%.1f m", a.getDistance(mc.player)), cx + larg / 24, cy, cor); return; }
        long poder = poder(a);
        boolean demais = poder > s.maximo();
        camada("battlepower", 0xFFFFFF, 1, larg, alt);
        centro(f, demais ? net.minecraft.client.resources.I18n.format("dragonblockc.scouter.demais", Efeitos.curto(s.maximo())) : String.valueOf((long) (poder * (double) contando)), larg / 5, alt * 44 / 100, demais ? 0xFF4040 : cor);
        centro(f, Math.round(a.getHealth() / a.getMaxHealth() * 100) + "%", larg / 5, alt * 44 / 100 + 11, 0xFFFFFF);
        if (demais && contando >= 1 && rachado == 0) { rachado = 200; mc.player.playSound(net.minecraft.util.SoundEvents.BLOCK_GLASS_BREAK, 0.6f, 1); }
    }

    private static void centro(FontRenderer f, String t, int x, int y, int cor) { f.drawStringWithShadow(t, x - f.getStringWidth(t) / 2f, y, cor); }

    private static int espera;
    private static LivingEntity forte;
    private static LivingEntity maisForte(Minecraft mc, ScouterItem s) {
        if (--espera > 0 && (forte == null || forte.isAlive())) return forte;
        espera = 30; forte = null;
        long m = 0;
        for (LivingEntity a : mc.world.getEntitiesWithinAABB(LivingEntity.class, mc.player.getBoundingBox().grow(s.alcance()), x -> x != mc.player && x.isAlive() && !x.isInvisible())) if (poder(a) > m) { m = poder(a); forte = a; }
        return forte;
    }

    /** eszak = na frente, jobb = direita, bal = esquerda, del = atras; fent e lent = acima e abaixo. */
    private static void seta(Minecraft mc, double dx, double dz, double dy, int larg, int alt) {
        float d = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(dz, dx)) - 90 - mc.player.rotationYaw);
        camada(Math.abs(d) < 25 ? "eszak" : Math.abs(d) > 135 ? "del" : d > 0 ? "jobb" : "bal", 0xFFFFFF, 1, larg, alt);
        if (Math.abs(dy) > 6) camada(dy > 0 ? "scouterfent" : "scouterlent", 0xFFFFFF, 1, larg, alt);
    }

    private static void esferas(Minecraft mc, FontRenderer f, int cx, int cy, int larg, int alt) {
        long[] e = ClienteEstado.ficha.getLongArray("esferas");
        double melhor = 1e9, mx = 0, mz = 0;
        int estrelas = 0;
        for (int k = 0; k + 2 < e.length; k += 3) {
            double dx = e[k] - mc.player.getPosX(), dz = e[k + 1] - mc.player.getPosZ(), d = Math.sqrt(dx * dx + dz * dz);
            if (d < melhor) { melhor = d; mx = dx; mz = dz; estrelas = (int) e[k + 2]; }
        }
        if (estrelas == 0) { centro(f, "---", cx, cy, 0xFFE040); return; }
        seta(mc, mx, mz, 0, larg, alt);
        centro(f, estrelas + "\u2605  " + Math.round(melhor) + " m", cx, cy + 14, 0xFFE040);
    }

    /** Tela do Radar do Dragao, enquanto ele esta na mao. */
    static void radar(Minecraft mc, FontRenderer f, int larg, int alt) {
        if (!(mc.player.getHeldItemMainhand().getItem() instanceof com.jinryuu.dragonblockc.RadarItem) && !(mc.player.getHeldItemOffhand().getItem() instanceof com.jinryuu.dragonblockc.RadarItem)) return;
        int x = larg - 118, y = alt - 172, r = 50;
        com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
        com.mojang.blaze3d.systems.RenderSystem.translatef(x, y, 0);
        com.mojang.blaze3d.systems.RenderSystem.scalef(0.75f, 0.75f, 1);
        Gui.usar("radar"); Gui.normal();
        Gui.parte(0, 0, 0, 12, 146, 171);
        com.mojang.blaze3d.systems.RenderSystem.popMatrix();
        int cx = x + 55, cy = y + 61;
        long[] e = ClienteEstado.ficha.getLongArray("esferas");
        double perto = 1e9;
        for (int k = 0; k + 2 < e.length; k += 3) perto = Math.min(perto, Math.hypot(e[k] - mc.player.getPosX(), e[k + 1] - mc.player.getPosZ()));
        double escala = perto < 60 ? 80 : perto < 220 ? 250 : 1000;
        for (int k = 0; k + 2 < e.length; k += 3) {
            double dx = e[k] - mc.player.getPosX(), dz = e[k + 1] - mc.player.getPosZ(), d = Math.hypot(dx, dz);
            double a = Math.atan2(dz, dx) - Math.toRadians(mc.player.rotationYaw) - Math.PI / 2, q = Math.min(1, d / escala) * (r - 6);
            int px = (int) (cx + Math.sin(a) * q), py = (int) (cy - Math.cos(a) * q);
            if (mc.player.ticksExisted / 8 % 3 < 2 || d > escala) net.minecraft.client.gui.AbstractGui.fill(px - 2, py - 2, px + 2, py + 2, d > escala ? 0xFF90A020 : 0xFFFFE020);
        }
        Gui.normal();
        String t = e.length == 0 ? "---" : Math.round(perto) + " m";
        f.drawStringWithShadow(t, cx - f.getStringWidth(t) / 2f, y + 118, 0xFFFFFF);
    }
}
