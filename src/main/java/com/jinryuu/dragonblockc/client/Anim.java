package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Estado de animacao de cada jogador visivel; os valores vao de 0 a 1 aos poucos, para as poses emendarem umas nas outras. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Anim {
    private static final Map<UUID, Anim> TODOS = new HashMap<>();

    /** [0] = valor atual, [1] = do tick anterior. */
    final float[] voo = new float[2], rapido = new float[2], carga = new float[2], bloqueio = new float[2], frente = new float[2], lado = new float[2], inclina = new float[2], rugido = new float[2];
    int dash, dashLado, dashFrente, golpe, golpeTicks, disparo, preparo = -1, ultimoPreparo = -1;
    /** Forma da cena em andamento (-1 = nenhuma) e ticks passados. */
    int cena = -1, cenaTicks;
    /** Danca da fusao: ticks passados (-1 = nao), duracao e de que lado esta o parceiro (1 = esquerda). */
    int danca = -1, dancaTotal, dancaLado;
    private float yawAntes;
    private int visto;

    static Anim de(UUID id) { return TODOS.computeIfAbsent(id, i -> new Anim()); }
    static Anim olhar(UUID id) { return TODOS.get(id); }

    static float v(float[] a) { return MathHelper.lerp(Minecraft.getInstance().getRenderPartialTicks(), a[1], a[0]); }
    private static void ir(float[] a, float alvo, float passo) { a[1] = a[0]; a[0] += MathHelper.clamp(alvo - a[0], -passo, passo); }
    static float parcial() { return Minecraft.getInstance().getRenderPartialTicks(); }

    /** Inclinacao do corpo no fim da danca, em graus. */
    float tombo() {
        if (danca < 0 || dancaTotal <= 40) return 0;
        return dancaLado * 24 * MathHelper.clamp(((danca + parcial()) / dancaTotal - 0.7f) / 0.12f, 0, 1);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null) { TODOS.clear(); return; }
        if (mc.isGamePaused()) return;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            Visual v = ClienteEstado.VISUAIS.get(p.getUniqueID());
            if (v != null) de(p.getUniqueID()).atualizar(p, v);
        }
        int agora = mc.player == null ? 0 : mc.player.ticksExisted;
        TODOS.values().removeIf(a -> Math.abs(agora - a.visto) > 1200 && a.cena < 0);
    }

    private void atualizar(AbstractClientPlayerEntity p, Visual v) {
        int prep = p == Minecraft.getInstance().player && TelaEditorTecnica.pose >= 0 ? TelaEditorTecnica.pose : v.preparo;
        visto = Minecraft.getInstance().player.ticksExisted;
        Vec3d m = new Vec3d(p.getPosX() - p.prevPosX, p.getPosY() - p.prevPosY, p.getPosZ() - p.prevPosZ);
        double vel = m.length();
        if (vel > 16) { vel = 0; m = Vec3d.ZERO; } // teleporte
        boolean voa = v.voando && !p.onGround;
        boolean veloz = voa && vel > (rapido[0] > 0.5f ? 0.38 : 0.52);
        ir(voo, voa ? 1 : 0, 0.15f);
        ir(rapido, veloz ? 1 : 0, 0.12f);
        ir(carga, v.carregando ? 1 : 0, 0.2f);
        ir(rugido, v.carregando || prep >= 0 || disparo > 0 ? 1 : 0, 0.25f);
        ir(bloqueio, v.bloqueando ? 1 : 0, 0.34f);
        double yaw = Math.toRadians(p.rotationYaw);
        double f = -Math.sin(yaw) * m.x + Math.cos(yaw) * m.z, l = -Math.cos(yaw) * m.x - Math.sin(yaw) * m.z;
        ir(frente, voa ? (float) MathHelper.clamp(f * 2, -1, 1) : 0, 0.12f);
        ir(lado, voa ? (float) MathHelper.clamp(l * 2, -1, 1) : 0, 0.12f);
        ir(inclina, veloz ? MathHelper.clamp(MathHelper.wrapDegrees(p.rotationYaw - yawAntes) * 4, -50, 50) : 0, 6f);
        yawAntes = p.rotationYaw;
        if (veloz) { p.renderYawOffset = p.rotationYawHead; p.prevRenderYawOffset = p.prevRotationYawHead; }
        com.jinryuu.dragonblockc.core.Forma f2 = com.jinryuu.dragonblockc.core.Forma.porOrdinal(v.forma);
        p.ignoreFrustumCheck = f2 != null && f2.escala() > 1.5f; // o corpo gigante sai da caixa normal
        if (danca >= 0 && ++danca >= dancaTotal) danca = -1;
        if (dash > 0) dash--;
        if (golpeTicks > 0) golpeTicks--;
        if (disparo > 0) disparo--;
        if (preparo >= 0 && prep < 0) { ultimoPreparo = preparo; disparo = 12; }
        preparo = prep;
        if (cena >= 0 && ++cenaTicks > Cenas.FIM + 20) cena = -1;
    }
}
