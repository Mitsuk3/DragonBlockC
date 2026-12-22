package com.jinryuu.dragonblockc.movimento;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Grupo;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Racas;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;

/** Teletransporte (Alt + botao direito): ate onde se olha, para tras de um alvo, ou para junto de alguem do grupo. */
public class Teleporte {
    public static void usar(ServerPlayerEntity p, int id) {
        int n = Habilidade.TELEPORTE.nivel(p);
        if (n == 0) { aviso(p, "dragonblockc.teleporte.falta"); return; }
        if (CoreDados.emRecarga(p, "teleporte")) { aviso(p, "dragonblockc.tecnica.recarga", CoreDados.restaRecarga(p, "teleporte") / 20 + 1); return; }
        long custo = CoreRegras.kiMax(p) / (12 + n * 2);
        if (CoreDados.ki(p) < custo && !p.isCreative()) { aviso(p, "dragonblockc.sem_ki"); return; }
        if (!ir(p, id, 16 + n * 12)) return;
        if (!p.isCreative()) CoreDados.setKi(p, CoreDados.ki(p) - custo);
        CoreDados.iniciarRecarga(p, "teleporte", 80 - n * 6);
    }

    private static boolean ir(ServerPlayerEntity p, int id, double alcance) {
        Entity e = id == 0 ? null : p.world.getEntityByID(id);
        if (e instanceof PlayerEntity && Grupo.juntos(p, (PlayerEntity) e)) return Movimento.aparecerAtras(p, (LivingEntity) e, 1.5);
        LivingEntity alvo = Racas.naMira(p, alcance);
        if (alvo != null) return Movimento.aparecerAtras(p, alvo, 1.6 + alvo.getWidth() / 2);
        Vec3d olho = p.getEyePosition(1), longe = olho.add(p.getLookVec().scale(alcance));
        BlockRayTraceResult r = p.world.rayTraceBlocks(new RayTraceContext(olho, longe, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
        Vec3d v = r.getType() == RayTraceResult.Type.MISS ? longe : r.getHitVec().add(new Vec3d(r.getFace().getDirectionVec()).scale(0.6));
        for (int i = 0; i < 4; i++) {
            BlockPos b = new BlockPos(v.x, v.y + i, v.z);
            if (p.world.getBlockState(b).getMaterial().blocksMovement() || p.world.getBlockState(b.up()).getMaterial().blocksMovement()) continue;
            Movimento.sumir(p, b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
            return true;
        }
        aviso(p, "dragonblockc.teleporte.sem_espaco");
        return false;
    }

    private static void aviso(ServerPlayerEntity p, String chave, Object... x) { p.sendStatusMessage(new TranslationTextComponent(chave, x), true); }
}
