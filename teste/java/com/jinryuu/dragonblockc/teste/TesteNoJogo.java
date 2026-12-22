package com.jinryuu.dragonblockc.teste;

import com.jinryuu.dragonblockc.DragonBlockC;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class TesteNoJogo {
    static final Minecraft mc = Minecraft.getInstance();
    interface Acao { void faz() throws Throwable; }
    static class Passo { int espera; String nome; Acao a; }
    static final List<Passo> PASSOS = new ArrayList<>();
    static int i, t, menu; static boolean criado, pronto;

    static void passo(int espera, String nome, Acao a) { Passo p = new Passo(); p.espera = espera; p.nome = nome; p.a = a; PASSOS.add(p); }
    static void diz(String s) { System.out.println("TESTE " + s); }
    static MinecraftServer sv() { return mc.getIntegratedServer(); }
    static void cmd(String c) { sv().execute(() -> sv().getCommandManager().handleCommand(sv().getCommandSource(), c)); }
    static String foto;
    static void foto(String n) { foto = n; }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.END || foto == null) return;
        try {
            NativeImage n = ScreenShotHelper.createScreenshot(mc.getMainWindow().getFramebufferWidth(), mc.getMainWindow().getFramebufferHeight(), mc.getFramebuffer());
            File d = new File("capturas"); d.mkdirs();
            n.write(new File(d, foto + ".png")); n.close();
        } catch (Throwable x) { diz("ERRO foto " + foto + " " + x); }
        foto = null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (!criado) {
            if (!(mc.currentScreen instanceof MainMenuScreen) || ++menu < 40) return;
            criado = true;
            diz("criando mundo");
            mc.launchIntegratedServer("teste", "teste", new WorldSettings(12345L, GameType.CREATIVE, true, false, WorldType.DEFAULT).enableCommands());
            return;
        }
        if (mc.world == null || mc.player == null || sv() == null) return;
        if (!pronto) { pronto = true; Roteiro.montar(); diz("mundo aberto; passos " + PASSOS.size()); }
        if (foto != null) return;
        if (i >= PASSOS.size()) { diz("FIM"); mc.shutdown(); i = Integer.MIN_VALUE; return; }
        if (i < 0) return;
        Passo p = PASSOS.get(i);
        if (t++ < p.espera) return;
        t = 0; i++;
        try { p.a.faz(); if (!p.nome.startsWith("espera")) diz("ok " + p.nome); } catch (Throwable x) { diz("ERRO em " + p.nome + ": " + x); x.printStackTrace(); }
    }
}
