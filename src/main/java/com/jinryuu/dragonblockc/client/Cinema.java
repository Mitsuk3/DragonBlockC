package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.rede.PacoteAcao;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Camera e tela da cena de transformacao do proprio jogador: tres tomadas, clarao e nome da forma. */
public class Cinema {
    private static Forma forma;
    private static int ticks, visaoAntes, pulando;
    private static float giroBase;
    private static Method mover, virar;

    static boolean ativo() { return forma != null; }
    static Forma forma() { return forma; }

    static void comecar(Forma f) {
        Minecraft mc = Minecraft.getInstance();
        if (f == null || mc.player == null) return;
        if (!ativo()) visaoAntes = mc.gameSettings.thirdPersonView;
        forma = f;
        ticks = 0;
        pulando = 0;
        giroBase = mc.player.rotationYaw;
        mc.gameSettings.thirdPersonView = 1;
        mc.displayGuiScreen(null);
        Mira.soltar();
    }

    static void acabar() {
        if (!ativo()) return;
        forma = null;
        Minecraft.getInstance().gameSettings.thirdPersonView = visaoAntes;
    }

    static void tick(Minecraft mc) {
        if (!ativo()) return;
        if (mc.player == null || !mc.player.isAlive() || ++ticks > Cenas.FIM + 30) { acabar(); return; }
        mc.player.setMotion(0, Math.min(0, mc.player.getMotion().y), 0);
        if (mc.gameSettings.keyBindJump.isKeyDown()) {
            if (++pulando == 20) Rede.CANAL.sendToServer(new PacoteAcao(PacoteAcao.PULAR_CENA));
        } else pulando = 0;
    }

    /** Roda no evento de camera, depois de o jogo ja ter colocado a dele. */
    static void camera(EntityViewRenderEvent.CameraSetup e) {
        PlayerEntity p = Minecraft.getInstance().player;
        if (!ativo() || p == null) return;
        float t = ticks + (float) e.getRenderPartialTicks();
        float s;
        double giro, dist, alto, olhaAlto;
        com.jinryuu.dragonblockc.cena.Estilo estilo = com.jinryuu.dragonblockc.cena.Estilo.de(forma);
        float ate = MathHelper.clamp(t / Cenas.EXPLODE, 0, 1);
        double sobe = 0; // olhar para cima ou para baixo do corpo
        if (t >= Cenas.EXPLODE) {                       // a forma nova, vista de baixo
            s = suave((t - Cenas.EXPLODE) / (Cenas.FIM - Cenas.EXPLODE));
            giro = (estilo == com.jinryuu.dragonblockc.cena.Estilo.SOMBRIO ? -30 + 60 * s : 30 - 45 * s); dist = 3.2 + 1.6 * s; alto = 0.35 + 0.5 * s; olhaAlto = 1.25;
            if (estilo == com.jinryuu.dragonblockc.cena.Estilo.TERREMOTO) { dist = 2.2 + 5 * s; alto = 0.3 + 1.6 * s; }
            if (estilo == com.jinryuu.dragonblockc.cena.Estilo.DIVINO) { giro = 180 * s + 10; dist = 4; alto = 2.2 - 1.6 * s; }
        } else switch (estilo) {
            case TERREMOTO: // de longe e do alto, caindo ate o rosto
                if (t < 60) { s = suave(t / 60f); giro = 60 - 50 * s; dist = 14 - 6 * s; alto = 6 - 3 * s; olhaAlto = 1; }
                else { s = suave((t - 60) / 50f); giro = 10 - 30 * s; dist = 8 - 6.2 * s; alto = 3 - 1.9 * s; olhaAlto = 1 + 0.5 * s; }
                break;
            case DIVINO: // sobe devagar girando, sem cortes
                s = suave(ate); giro = -70 + 200 * s; dist = 3.6 - 0.6 * s; alto = 0.2 + 2.6 * s; olhaAlto = 1.1;
                break;
            case LUA: // costas do jogador olhando o ceu; depois o corpo, de baixo
                if (t < 50) { s = suave(t / 50f); giro = 180; dist = 2.6 + 0.6 * s; alto = 0.7; olhaAlto = 1.4; sobe = 3.2 * (1 - s * 0.3); }
                else { s = suave((t - 50) / 60f); giro = -25 + 40 * s; dist = 2.0 + 3.5 * s; alto = 0.3; olhaAlto = 1.4 + s; }
                break;
            case SOMBRIO: // quase parada nos olhos, com cortes secos
                if (t < 40) { giro = 0; dist = 1.3; alto = 1.58; olhaAlto = 1.62; }
                else if (t < 70) { s = (t - 40) / 30f; giro = 150 - 20 * s; dist = 4.5; alto = 0.4; olhaAlto = 1.2; }
                else { s = suave((t - 70) / 40f); giro = 8; dist = 3.4 - 2.2 * s; alto = 1.2 + 0.4 * s; olhaAlto = 1.3 + 0.32 * s; }
                break;
            case MAQUINA: // varredura dos pes a cabeca
                if (t < 70) { s = t / 70f; giro = 35 - 35 * s; dist = 1.9; alto = 0.1 + 1.5 * s; olhaAlto = 0.1 + 1.5 * s; }
                else { s = suave((t - 70) / 40f); giro = 180 * s; dist = 2.2 + 1.6 * s; alto = 1.6 - 0.6 * s; olhaAlto = 1.2; }
                break;
            case NATUREZA: // rente ao chao, contornando
                s = suave(ate); giro = 90 - 110 * s; dist = 4.5 - 1.8 * s; alto = 0.15 + 0.8 * s; olhaAlto = 0.6 + 0.7 * s;
                break;
            default:
                if (t < 45) { s = suave(t / 45f); giro = -50 + 40 * s; dist = 5.5 - 2.5 * s; alto = 0.5; olhaAlto = 1.1; } // de longe, chegando perto
                else if (t < 80) { s = suave((t - 45) / 35f); giro = 25 - 20 * s; dist = 2.0 - 0.5 * s; alto = 1.35; olhaAlto = 1.55; } // rosto
                else { s = (t - 80) / (Cenas.EXPLODE - 80f); giro = -40 + 300 * s * s; dist = 3.0 + 2.0 * s; alto = 0.4 + 2.2 * s; olhaAlto = 1.1; } // gira em volta, subindo
        }
        if (t >= Cenas.EXPLODE && forma.escala() > 1.5f) { dist *= forma.escala() * 0.9; olhaAlto *= forma.escala() * 0.9; }
        double ang = Math.toRadians(giroBase + giro);
        Vec3d pe = new Vec3d(MathHelper.lerp(t % 1, p.prevPosX, p.getPosX()), MathHelper.lerp(t % 1, p.prevPosY, p.getPosY()), MathHelper.lerp(t % 1, p.prevPosZ, p.getPosZ()));
        Vec3d centro = pe.add(0, olhaAlto, 0);
        Vec3d cam = pe.add(-Math.sin(ang) * dist, alto, Math.cos(ang) * dist);
        BlockRayTraceResult r = p.world.rayTraceBlocks(new RayTraceContext(centro, cam, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
        if (r.getType() != RayTraceResult.Type.MISS) cam = centro.add(r.getHitVec().subtract(centro).scale(0.88));
        Vec3d d = centro.add(0, sobe, 0).subtract(cam);
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        if (!colocar(e.getInfo(), cam, yaw, pitch)) return; // sem acesso a camera, fica a terceira pessoa normal
        e.setYaw(yaw);
        e.setPitch(pitch);
    }

    /** Nas formas gigantes a camera sobe e se afasta junto com o corpo. */
    static void gigante(EntityViewRenderEvent.CameraSetup e) {
        Minecraft mc = Minecraft.getInstance();
        PlayerEntity p = mc.player;
        if (ativo() || p == null || mc.getRenderViewEntity() != p) return;
        Visual v = ClienteEstado.VISUAIS.get(p.getUniqueID());
        Forma f = v == null || !v.corpo ? null : Forma.porOrdinal(v.forma);
        if (f == null || f.escala() < 1.5f) return;
        float t = (float) e.getRenderPartialTicks();
        Vec3d pe = new Vec3d(MathHelper.lerp(t, p.prevPosX, p.getPosX()), MathHelper.lerp(t, p.prevPosY, p.getPosY()), MathHelper.lerp(t, p.prevPosZ, p.getPosZ()));
        Vec3d olho = livre(p, pe.add(0, 1.5, 0), pe.add(0, 1.55 * f.escala(), 0)), cam = olho;
        if (mc.gameSettings.thirdPersonView > 0) {
            double yaw = Math.toRadians(e.getYaw()), pitch = Math.toRadians(e.getPitch());
            Vec3d frente = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
            cam = livre(p, olho, olho.subtract(frente.scale(3.2 * f.escala())));
        }
        colocar(e.getInfo(), cam, e.getYaw(), e.getPitch());
    }

    private static Vec3d livre(PlayerEntity p, Vec3d de, Vec3d ate) {
        BlockRayTraceResult r = p.world.rayTraceBlocks(new RayTraceContext(de, ate, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
        return r.getType() == RayTraceResult.Type.MISS ? ate : de.add(r.getHitVec().subtract(de).scale(0.88));
    }

    private static float suave(float x) { x = MathHelper.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

    /**
     * setPosition(Vec3d) e setDirection(float, float) sao protegidos. Sao achados pela assinatura, que e unica na classe,
     * porque os nomes mudam entre o ambiente de desenvolvimento e o jogo.
     */
    private static boolean colocar(ActiveRenderInfo info, Vec3d pos, float yaw, float pitch) {
        try {
            if (mover == null) {
                for (Method m : ActiveRenderInfo.class.getDeclaredMethods()) {
                    Class<?>[] t = m.getParameterTypes();
                    if (m.getReturnType() != void.class || Modifier.isStatic(m.getModifiers())) continue;
                    if (t.length == 1 && t[0] == Vec3d.class) { m.setAccessible(true); mover = m; }
                    if (t.length == 2 && t[0] == float.class && t[1] == float.class && !m.getName().equals("setAnglesInternal")) { m.setAccessible(true); virar = m; }
                }
                if (mover == null) return false;
            }
            if (virar != null) virar.invoke(info, yaw, pitch);
            mover.invoke(info, pos);
            return true;
        } catch (ReflectiveOperationException x) { return false; }
    }

    static void tela(FontRenderer f, int larg, int alt, float parcial) {
        if (!ativo()) return;
        float t = ticks + parcial;
        int faixa = (int) (alt * 0.12f * Math.min(1, Math.min(t / 12f, Math.max(0, (Cenas.FIM - t) / 10f))));
        AbstractGui.fill(0, 0, larg, faixa, 0xFF000000);
        AbstractGui.fill(0, alt - faixa, larg, alt, 0xFF000000);
        if (t > 60 && t < Cenas.EXPLODE) { // a tela vai tomando a cor da forma
            int a = (int) (60 * (t - 60) / (Cenas.EXPLODE - 60));
            boolean escuro = com.jinryuu.dragonblockc.cena.Estilo.de(forma) == com.jinryuu.dragonblockc.cena.Estilo.SOMBRIO;
            AbstractGui.fill(0, faixa, larg, alt - faixa, (escuro ? Math.min(150, a * 2) : a) << 24 | (escuro ? 0x080010 : forma.cor & 0xFFFFFF));
        }
        if (t < Cenas.EXPLODE && com.jinryuu.dragonblockc.cena.Estilo.de(forma) == com.jinryuu.dragonblockc.cena.Estilo.MAQUINA) { // linhas do visor
            for (int y = faixa + (int) t % 6; y < alt - faixa; y += 6) AbstractGui.fill(0, y, larg, y + 1, 0x18000000 | forma.cor);
            f.drawStringWithShadow("SYS " + (int) (t * 100 / Cenas.EXPLODE) + "%", 8, faixa + 8, forma.cor);
        }
        if (t < 50 && com.jinryuu.dragonblockc.cena.Estilo.de(forma) == com.jinryuu.dragonblockc.cena.Estilo.LUA) { // olhos fechando e abrindo
            int p = (int) (alt * 0.38f * Math.max(0, MathHelper.sin(t / 50f * (float) Math.PI * 2 - 1.2f)) * 0.6f);
            AbstractGui.fill(0, faixa, larg, faixa + p, 0xE0200000); AbstractGui.fill(0, alt - faixa - p, larg, alt - faixa, 0xE0200000);
        }
        float clarao = 1 - Math.abs(t - Cenas.EXPLODE) / (t < Cenas.EXPLODE ? 5f : 22f);
        if (clarao > 0) AbstractGui.fill(0, 0, larg, alt, (int) (clarao * 255) << 24 | 0xFFFFFF);

        int n = t < 50 ? 1 : t < Cenas.EXPLODE ? 2 : 0;
        if (n > 0) {
            String chave = "dragonblockc.cena." + forma.id + "." + n;
            if (!I18n.hasKey(chave)) chave = "dragonblockc.cena.padrao." + n;
            Efeitos.centro(f, I18n.format(chave), larg / 2, alt - faixa - 18, 0xFFFFFF, Math.min(1, (t - (n == 1 ? 0 : 50)) / 8f), 1f);
        }
        if (t > Cenas.EXPLODE + 14) {
            float q = Math.min(1, (t - Cenas.EXPLODE - 14) / 10f) * Math.min(1, Math.max(0, (Cenas.FIM - t) / 8f));
            Efeitos.centro(f, I18n.format("dragonblockc.forma." + forma.id), larg / 2, (int) (alt * 0.58f), forma.cor, q, 2.2f);
        }
        if (faixa > 10) f.drawStringWithShadow(I18n.format("dragonblockc.cena.pular"), 6, alt - faixa / 2 - 4, 0x777777);
    }
}
