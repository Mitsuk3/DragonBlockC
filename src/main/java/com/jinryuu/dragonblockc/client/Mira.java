package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.Racas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** Trava a camera num inimigo (tecla Z). */
public class Mira {
    private static final double ALCANCE = 40;
    private static LivingEntity alvo;
    private static int escondido;

    static LivingEntity alvo() { return alvo; }
    static void soltar() { alvo = null; }

    static void alternar(ClientPlayerEntity p) {
        if (alvo != null) { alvo = null; return; }
        alvo = Racas.naMira(p, ALCANCE);
        escondido = 0;
        if (alvo != null) p.playSound(ModSons.MOV_MIRA.get(), 0.7f, 1.0f);
    }

    static void tick(Minecraft mc) {
        if (alvo == null) return;
        if (mc.player == null || alvo.world != mc.world || !alvo.isAlive() || alvo.getDistance(mc.player) > ALCANCE + 16) { alvo = null; return; }
        escondido = mc.player.canEntityBeSeen(alvo) ? 0 : escondido + 1;
        if (escondido > 40) alvo = null;
    }

    /** A cada quadro, vira aos poucos para o alvo. */
    static void quadro(Minecraft mc, float parcial) {
        ClientPlayerEntity p = mc.player;
        if (alvo == null || p == null || mc.isGamePaused() || mc.currentScreen != null || Cinema.ativo()) return;
        double x = MathHelper.lerp(parcial, alvo.prevPosX, alvo.getPosX()) - MathHelper.lerp(parcial, p.prevPosX, p.getPosX());
        double z = MathHelper.lerp(parcial, alvo.prevPosZ, alvo.getPosZ()) - MathHelper.lerp(parcial, p.prevPosZ, p.getPosZ());
        double y = MathHelper.lerp(parcial, alvo.prevPosY, alvo.getPosY()) + alvo.getHeight() * 0.6 - MathHelper.lerp(parcial, p.prevPosY, p.getPosY()) - p.getEyeHeight();
        double plano = Math.sqrt(x * x + z * z);
        if (plano < 0.6) return;
        float yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(y, plano));
        float dy = MathHelper.wrapDegrees(yaw - p.rotationYaw) * 0.16f, dp = (pitch - p.rotationPitch) * 0.16f;
        p.rotationYaw += dy; p.prevRotationYaw += dy;
        p.rotationPitch = MathHelper.clamp(p.rotationPitch + dp, -90, 90); p.prevRotationPitch += dp;
    }
}
