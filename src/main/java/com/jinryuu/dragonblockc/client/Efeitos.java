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

    /** Titulos e falas que ja passaram, para a pagina de avisos. */
    static final List<String> HISTORICO = new ArrayList<>();
    private static int porLer;
    static void lidos() { porLer = 0; }
    static int porLer() { return porLer; }
    /** Parada curta e clarao nos golpes fortes. */
    private static float clarao, puxao;
    private static int corClarao;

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
                if (a >= tremor * tremorTicks / tremorTotal) { tremor = Math.min(5, a) * Ajustes.IMPACTO.get() / 100f; tremorTicks = tremorTotal = Math.max(1, (int) b); }
                break;
            case PacoteEfeito.DANO:
                if (e instanceof LivingEntity && Ajustes.IMPACTO.get() > 0) golpe(mc, (LivingEntity) e, a, b > 0);
                if (e != null && Ajustes.NUMEROS.get() && NUMEROS.size() < 80 && a >= 0.5f) NUMEROS.add(new Numero(e, curto(a), b > 0 ? 0x70D0FF : e == mc.player ? 0xFF5050 : 0xFFE060));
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
        if (f.size() < 5) f.add(new Texto(cima, baixo));
        String h = "\u00a79" + I18n.format(cima) + ": \u00a70" + I18n.format(baixo);
        if (HISTORICO.isEmpty() || !HISTORICO.get(HISTORICO.size() - 1).equals(h)) { HISTORICO.add(h); porLer++; }
        if (HISTORICO.size() > 60) HISTORICO.remove(0);
    }

    /** Quanto maior a fatia da vida arrancada, mais forte o impacto na tela de quem bate e de quem apanha. */
    private static void golpe(Minecraft mc, LivingEntity a, float dano, boolean ki) {
        float q = Math.min(1, dano / Math.max(1, a.getMaxHealth()) * 3) * Ajustes.IMPACTO.get() / 100f;
        double d = a.getDistance(mc.player);
        if (a == mc.player) { clarao = Math.max(clarao, 0.15f + q * 0.5f); corClarao = 0xE02020; sacudir(0.5f + q * 3, 8); }
        else if (d < 24) { sacudir(q * (ki ? 2.2f : 1.6f), 6); puxao = Math.max(puxao, q * 0.12f); if (q > 0.5f) { clarao = Math.max(clarao, 0.12f * q); corClarao = 0xFFFFFF; } }
        int n = d > 40 ? 0 : (int) (4 + q * 16);
        for (int i = 0; i < n; i++) // faiscas do impacto
            mc.world.addParticle(ki ? net.minecraft.particles.ParticleTypes.END_ROD : net.minecraft.particles.ParticleTypes.CRIT, a.getPosX() + (SORTE.nextDouble() - 0.5) * a.getWidth(), a.getPosY() + a.getHeight() * (0.4 + SORTE.nextDouble() * 0.4), a.getPosZ() + (SORTE.nextDouble() - 0.5) * a.getWidth(),
                    (SORTE.nextDouble() - 0.5) * (0.3 + q), SORTE.nextDouble() * 0.3 * (1 + q), (SORTE.nextDouble() - 0.5) * (0.3 + q));
    }

    static void sacudir(float f, int ticks) { if (f >= tremor * tremorTicks / tremorTotal) { tremor = Math.min(5, f); tremorTicks = tremorTotal = ticks; } }

    /** Campo de visao: fecha no impacto e abre no voo rapido. */
    @SubscribeEvent
    public static void visao(net.minecraftforge.client.event.EntityViewRenderEvent.FOVModifier e) {
        double f = e.getFOV() * (1 - puxao);
        if (Ajustes.CAMERA_VOO.get()) f *= 1 + Voo.abertura((float) e.getRenderPartialTicks());
        e.setFOV(Math.min(150, f));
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
        clarao *= 0.75f; puxao *= 0.6f;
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
        if (Ajustes.CAMERA_VOO.get() && !Cinema.ativo()) e.setRoll(e.getRoll() + Voo.inclinacao((float) e.getRenderPartialTicks()));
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
        if (clarao > 0.02f) borda(larg, alt, corClarao, clarao);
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
            int corte = d.baixo.startsWith("dbc.") ? texto.indexOf(": ") : -1; // no original o nome vem dentro da fala
            if (corte > 0 && corte < 28) { nome = texto.substring(0, corte); texto = texto.substring(corte + 2); }
            texto = texto.substring(0, Math.min(texto.length(), d.idade * 2)); // letra por letra
            int w = Math.min(300, larg - 40), x = (larg - w) / 2;
            List<String> linhas = f.listFormattedStringToWidth(texto, w - 16);
            int h = 20 + Math.max(2, linhas.size()) * 10, y = alt - 62 - h;
            Gui.janela("saa", x, y, w, h, 254, 157); // a janela creme dos dialogos do DBC
            f.drawString(nome, x + 8, y + 5, 0xA03000);
            for (int i = 0; i < linhas.size(); i++) f.drawString(linhas.get(i), x + 8, y + 17 + i * 10, 0x000000);
        }
    }

    /** Clarao que nasce nas bordas da tela. */
    private static void borda(int larg, int alt, int cor, float forca) {
        int n = 12;
        for (int i = 0; i < n; i++) {
            int a = (int) (255 * Math.min(0.5f, forca) * (1 - i / (float) n)) / 2, d = i * alt / 60, p = alt / 60 + 1;
            if (a < 3) break;
            int c = a << 24 | cor;
            AbstractGui.fill(d, d, larg - d, d + p, c); AbstractGui.fill(d, alt - d - p, larg - d, alt - d, c);
            AbstractGui.fill(d, d + p, d + p, alt - d - p, c); AbstractGui.fill(larg - d - p, d + p, larg - d, alt - d - p, c);
        }
    }
}
