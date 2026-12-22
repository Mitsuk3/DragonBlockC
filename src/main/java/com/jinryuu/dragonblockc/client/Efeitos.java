package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragaoEntity;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Tremor de camera, numeros de dano, legendas, titulos, musica de luta e ceu escuro durante a invocacao. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Efeitos {
    private static final Random SORTE = new Random();
    private static float tremor, escuro, escuroAntes;
    private static int tremorTicks, tremorTotal = 1, dragoes;

    private static class Numero {
        final double x, y, z; final String texto; final int cor; int idade;
        Numero(Entity e, String t, int c) {
            x = e.getPosX() + (SORTE.nextDouble() - 0.5) * 0.8; y = e.getPosY() + e.getHeight() + 0.1; z = e.getPosZ() + (SORTE.nextDouble() - 0.5) * 0.8;
            texto = t; cor = c;
        }
    }
    private static final List<Numero> NUMEROS = new ArrayList<>();

    private static class Texto { final String cima, baixo; int idade; Texto(String c, String b) { cima = c; baixo = b; } }
    private static final Deque<Texto> FALAS = new ArrayDeque<>(), TITULOS = new ArrayDeque<>();

    private static SimpleSound musica;
    private static int musicaDe = -1;
    /** Ticks ate a camera voltar a primeira pessoa, depois da danca. */
    private static int dancaVista;

    // ------------------------------------------------------------------ chegada dos pacotes

    public static void receber(int tipo, int id, float a, float b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null || mc.player == null) return;
        Entity e = mc.world.getEntityByID(id);
        switch (tipo) {
            case PacoteEfeito.TREMOR:
                if (a >= tremor * tremorTicks / tremorTotal) { tremor = Math.min(5, a); tremorTicks = tremorTotal = Math.max(1, (int) b); }
                break;
            case PacoteEfeito.DANO:
                if (e != null && NUMEROS.size() < 80 && a >= 0.5f) NUMEROS.add(new Numero(e, curto(a), b > 0 ? 0x70D0FF : e == mc.player ? 0xFF5050 : 0xFFE060));
                break;
            case PacoteEfeito.DASH:
                if (e == null) break;
                Anim d = Anim.de(e.getUniqueID());
                d.dash = 9; d.dashLado = (int) a; d.dashFrente = (int) b;
                if (e == mc.player && Voo.voando(mc.player)) {
                    double y = Math.toRadians(e.rotationYaw);
                    Vec3d v = new Vec3d(-Math.sin(y) * b - Math.cos(y) * a, 0, Math.cos(y) * b - Math.sin(y) * a);
                    Voo.impulso((v.lengthSquared() < 0.01 ? e.getLookVec() : v.normalize()).scale(1.5));
                }
                break;
            case PacoteEfeito.GOLPE:
                if (e == null) break;
                Anim g = Anim.de(e.getUniqueID());
                g.golpe = (int) a; g.golpeTicks = 8;
                break;
            case PacoteEfeito.CENA:
                if (e == null) break;
                Anim c = Anim.de(e.getUniqueID());
                c.cena = b > 0 ? (int) a : -1; c.cenaTicks = 0;
                if (e == mc.player) { if (b > 0) Cinema.comecar(Forma.porOrdinal((int) a)); else Cinema.acabar(); }
                break;
            case PacoteEfeito.DANCA:
                if (e == null) break;
                Anim n = Anim.de(e.getUniqueID());
                n.danca = 0; n.dancaLado = (int) a; n.dancaTotal = (int) b;
                if (e == mc.player && mc.gameSettings.thirdPersonView == 0) { mc.gameSettings.thirdPersonView = 2; dancaVista = (int) b; }
                break;
            case PacoteEfeito.MUSICA:
                if (a > 0) tocar(mc, id); else if (id == musicaDe) parar(mc);
                break;
            default: break;
        }
    }

    public static void texto(boolean fala, String cima, String baixo) {
        Deque<Texto> f = fala ? FALAS : TITULOS;
        if (f.size() < 4) f.add(new Texto(cima, baixo));
    }

    private static void tocar(Minecraft mc, int id) {
        musicaDe = id;
        if (musica != null && mc.getSoundHandler().isPlaying(musica)) return;
        mc.getMusicTicker().stop();
        musica = SimpleSound.music(ModSons.MUSICA_BATALHA.get());
        mc.getSoundHandler().play(musica);
    }

    private static void parar(Minecraft mc) {
        if (musica != null) mc.getSoundHandler().stop(musica);
        musica = null;
        musicaDe = -1;
    }

    static String curto(double v) {
        if (v < 1000) return String.valueOf(Math.round(v));
        if (v < 1e6) return String.format("%.1fk", v / 1e3);
        return v < 1e9 ? String.format("%.1fM", v / 1e6) : String.format("%.1fB", v / 1e9);
    }

    // ------------------------------------------------------------------ tempo

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null) {
            Cinema.acabar(); Mira.soltar(); NUMEROS.clear(); FALAS.clear(); TITULOS.clear();
            tremorTicks = 0; escuro = 0;
            if (musica != null) parar(mc);
            return;
        }
        if (mc.isGamePaused()) return;
        if (dancaVista > 0 && --dancaVista == 0) mc.gameSettings.thirdPersonView = 0;
        if (tremorTicks > 0) tremorTicks--;
        for (Iterator<Numero> i = NUMEROS.iterator(); i.hasNext(); ) if (++i.next().idade > 28) i.remove();
        if (!TITULOS.isEmpty() && ++TITULOS.peek().idade > 90) TITULOS.poll();
        if (!FALAS.isEmpty()) {
            Texto f = FALAS.peek();
            if (++f.idade > 60 + I18n.format(f.baixo).length() * 3 / 2) FALAS.poll();
        }
        if (mc.player != null && mc.player.ticksExisted % 10 == 0) {
            dragoes = mc.world.getEntitiesWithinAABB(DragaoEntity.class, mc.player.getBoundingBox().grow(160)).size();
            if (musica != null && mc.world.getEntityByID(musicaDe) == null) parar(mc);
        }
        escuroAntes = escuro;
        escuro += MathHelper.clamp((dragoes > 0 || Cinema.ativo() ? 1 : 0) - escuro, -0.02f, 0.02f);
        Mira.tick(mc);
        Cinema.tick(mc);
    }

    @SubscribeEvent
    public static void quadro(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.START) Mira.quadro(Minecraft.getInstance(), e.renderTickTime);
    }

    /** Parado durante a cena. */
    @SubscribeEvent
    public static void teclas(InputUpdateEvent e) {
        Anim a = Minecraft.getInstance().player == null ? null : Anim.olhar(Minecraft.getInstance().player.getUniqueID());
        if (!Cinema.ativo() && (a == null || a.danca < 0)) return;
        e.getMovementInput().moveForward = 0;
        e.getMovementInput().moveStrafe = 0;
        e.getMovementInput().jump = false;
    }

    // ------------------------------------------------------------------ camera e mundo

    @SubscribeEvent
    public static void camera(EntityViewRenderEvent.CameraSetup e) {
        Cinema.camera(e);
        Cinema.gigante(e);
        if (tremorTicks <= 0) return;
        float f = tremor * (tremorTicks - (float) e.getRenderPartialTicks()) / tremorTotal;
        if (f <= 0) return;
        e.setYaw(e.getYaw() + (SORTE.nextFloat() - 0.5f) * f);
        e.setPitch(e.getPitch() + (SORTE.nextFloat() - 0.5f) * f);
        e.setRoll(e.getRoll() + (SORTE.nextFloat() - 0.5f) * f * 1.5f);
    }

    @SubscribeEvent
    public static void ceu(EntityViewRenderEvent.FogColors e) {
        float s = 1 - 0.8f * MathHelper.lerp((float) e.getRenderPartialTicks(), escuroAntes, escuro);
        if (s >= 1) return;
        e.setRed(e.getRed() * s); e.setGreen(e.getGreen() * s); e.setBlue(e.getBlue() * s);
    }

    @SubscribeEvent
    public static void mao(RenderHandEvent e) { if (Cinema.ativo()) e.setCanceled(true); }

    @SubscribeEvent
    public static void mundo(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity alvo = Mira.alvo();
        if (NUMEROS.isEmpty() && alvo == null || mc.gameSettings.hideGUI) return;
        Vec3d cam = mc.gameRenderer.getActiveRenderInfo().getProjectedView();
        IRenderTypeBuffer.Impl buffer = mc.getRenderTypeBuffers().getBufferSource();
        MatrixStack pilha = e.getMatrixStack();
        float parcial = e.getPartialTicks();
        for (Numero n : NUMEROS) {
            float t = n.idade + parcial, some = Math.min(1, (28 - t) / 10f);
            if (some <= 0.05f) continue;
            letreiro(mc, pilha, buffer, n.x - cam.x, n.y + t * 0.035 - cam.y, n.z - cam.z, n.texto, (int) (some * 255) << 24 | n.cor, 0.035f + 0.02f * Math.max(0, 1 - t / 5f));
        }
        if (alvo != null && !Cinema.ativo()) {
            letreiro(mc, pilha, buffer, MathHelper.lerp(parcial, alvo.prevPosX, alvo.getPosX()) - cam.x,
                    MathHelper.lerp(parcial, alvo.prevPosY, alvo.getPosY()) + alvo.getHeight() * 0.5 + 0.35 - cam.y,
                    MathHelper.lerp(parcial, alvo.prevPosZ, alvo.getPosZ()) - cam.z, "[   ]", 0xFFFF4040, 0.075f);
        }
        buffer.finish();
    }

    private static void letreiro(Minecraft mc, MatrixStack pilha, IRenderTypeBuffer buffer, double x, double y, double z, String texto, int cor, float s) {
        pilha.push();
        pilha.translate(x, y, z);
        pilha.rotate(mc.getRenderManager().getCameraOrientation());
        pilha.scale(-s, -s, s);
        FontRenderer f = mc.fontRenderer;
        f.renderString(texto, -f.getStringWidth(texto) / 2f, 0, cor, false, pilha.getLast().getMatrix(), buffer, true, 0, CamadaPersonagem.LUZ_MAXIMA);
        pilha.pop();
    }

    // ------------------------------------------------------------------ tela

    /** Texto centrado com transparencia (0 a 1) e tamanho. */
    static void centro(FontRenderer f, String t, int x, int y, int cor, float opaco, float tamanho) {
        int a = (int) (MathHelper.clamp(opaco, 0, 1) * 255);
        if (a < 8) return; // o jogo desenha alfa muito baixo como opaco
        RenderSystem.enableBlend();
        RenderSystem.pushMatrix();
        RenderSystem.translatef(x, y, 0);
        RenderSystem.scalef(tamanho, tamanho, 1);
        f.drawStringWithShadow(t, -f.getStringWidth(t) / 2f, 0, a << 24 | cor & 0xFFFFFF);
        RenderSystem.popMatrix();
    }

    static void tela(FontRenderer f, int larg, int alt, float parcial) {
        Cinema.tela(f, larg, alt, parcial);
        if (Cinema.ativo()) return;
        Texto t = TITULOS.peek();
        if (t != null) {
            float i = t.idade + parcial, q = Math.min(1, Math.min(i / 12f, (90 - i) / 15f));
            int y = (int) (alt * 0.2f), meia = (int) (110 * Math.max(0, Math.min(1, i / 15f)));
            centro(f, I18n.format(t.cima), larg / 2, y, 0xFFD040, q, 1.8f);
            if (q > 0.1f) AbstractGui.fill(larg / 2 - meia, y + 19, larg / 2 + meia, y + 20, (int) (q * 255) << 24 | 0xFFD040);
            centro(f, I18n.format(t.baixo), larg / 2, y + 25, 0xFFFFFF, q, 1f);
        }
        Texto d = FALAS.peek();
        if (d != null) {
            String nome = I18n.format(d.cima), texto = I18n.format(d.baixo);
            texto = texto.substring(0, Math.min(texto.length(), d.idade * 2)); // letra por letra
            int w = Math.min(300, larg - 40), x = (larg - w) / 2;
            List<String> linhas = f.listFormattedStringToWidth(texto, w - 16);
            int h = 20 + Math.max(2, linhas.size()) * 10, y = alt - 62 - h;
            AbstractGui.fill(x, y, x + w, y + h, 0xC0101018);
            AbstractGui.fill(x, y, x + 2, y + h, 0xFFFF9020);
            f.drawStringWithShadow(nome, x + 8, y + 5, 0xFF9020);
            for (int i = 0; i < linhas.size(); i++) f.drawStringWithShadow(linhas.get(i), x + 8, y + 17 + i * 10, 0xFFFFFF);
        }
    }
}
