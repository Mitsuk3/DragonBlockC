package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.Config;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.EsferaBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/**
 * Destruicao do terreno pelos poderes. Como no Dragon Mine Z: crateras esfericas, raios que abrem tunel e discos que fatiam,
 * tudo numa fila com limite por tick para nao travar o servidor. Nada cai como item.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Destruicao {
    /** Obsidiana e rocha-matriz aguentam. */
    private static final float RESISTENCIA_MAXIMA = 1000f;
    private static final Map<World, ArrayDeque<Obra>> FILAS = new HashMap<>();

    /** Esfera a remover, percorrida de fora em fora por camadas de y (de cima para baixo). */
    private static class Obra {
        final int cx, cy, cz, r;
        final double raio;
        int x, y, z, pedacos;
        Obra(BlockPos c, double raio) { cx = c.getX(); cy = c.getY(); cz = c.getZ(); this.raio = raio; r = MathHelper.ceil(raio); x = -r; z = -r; y = r; }
        boolean avancar() {
            if (++x > r) { x = -r; if (++z > r) { z = -r; y--; } }
            return y >= -r;
        }
    }

    /** Raio da cratera a partir do dano: cresce rapido no comeco e devagar depois. */
    public static double raio(double base, double dano) {
        if (base <= 0) return 0;
        return Math.min(Config.RAIO_MAXIMO.get(), base * (0.55 + Math.log10(1 + Math.max(0, dano)) * 0.45));
    }

    public static boolean permitida(ServerWorld mundo, LivingEntity dono) {
        if (!Config.DESTRUICAO.get()) return false;
        if (dono instanceof PlayerEntity) return ((PlayerEntity) dono).isAllowEdit();
        return Config.CHEFES_DESTROEM.get() && mundo.getGameRules().getBoolean(GameRules.MOB_GRIEFING);
    }

    /** Cratera. Protecoes de terreno que ouvem explosoes podem impedir. */
    public static void cratera(ServerWorld mundo, Vec3d centro, double raio, LivingEntity dono) {
        if (raio < 0.5 || !permitida(mundo, dono)) return;
        Explosion ex = new Explosion(mundo, dono, centro.x, centro.y, centro.z, (float) raio, false, Explosion.Mode.DESTROY);
        if (ForgeEventFactory.onExplosionStart(mundo, ex)) return;
        FILAS.computeIfAbsent(mundo, m -> new ArrayDeque<>()).add(new Obra(new BlockPos(centro), raio));
    }

    /** Abre passagem na hora em volta de um ponto (raios e discos). Devolve quantos blocos sairam. */
    public static int abrir(ServerWorld mundo, Vec3d c, double raio, boolean plano, LivingEntity dono) {
        if (!permitida(mundo, dono)) return 0;
        int r = MathHelper.ceil(raio), n = 0;
        BlockPos b = new BlockPos(c);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = plano ? 0 : -r; y <= (plano ? 0 : r); y++) {
            if (x * x + y * y + z * z > raio * raio + 0.3) continue;
            if (remover(mundo, b.add(x, y, z))) n++;
        }
        if (n > 0) estilhacos(mundo, b, 6);
        return n;
    }

    static boolean remover(ServerWorld m, BlockPos p) {
        if (com.jinryuu.dragonblockc.mundo.Lugares.protegido(m, p)) return false;
        if (p.getY() < 1 || p.getY() > 255 || !m.isBlockLoaded(p)) return false;
        BlockState s = m.getBlockState(p);
        if (s.isAir(m, p) || s.getMaterial().isLiquid() || s.getBlock() instanceof EsferaBlock) return false;
        if (s.getBlockHardness(m, p) < 0 || s.getBlock().getExplosionResistance() >= RESISTENCIA_MAXIMA) return false;
        if (m.getTileEntity(p) instanceof net.minecraft.inventory.IInventory) return false; // nao apaga o que esta guardado
        return m.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
    }

    private static void estilhacos(ServerWorld m, BlockPos p, int n) {
        BlockState s = m.getBlockState(p.down());
        if (s.isAir(m, p.down())) s = Blocks.STONE.getDefaultState();
        m.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, n, 0.8, 0.8, 0.8, 0.3);
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.world instanceof ServerWorld)) return;
        ArrayDeque<Obra> fila = FILAS.get(e.world);
        if (fila == null) return;
        ServerWorld m = (ServerWorld) e.world;
        int resta = Config.BLOCOS_POR_TICK.get(), olhar = 60000;
        while (!fila.isEmpty() && resta > 0 && olhar > 0) {
            Obra o = fila.peek();
            boolean acabou = false;
            while (resta > 0 && olhar-- > 0) {
                double d = Math.sqrt(o.x * o.x + o.y * o.y + o.z * o.z);
                // Borda irregular, para nao parecer uma bola perfeita.
                if (d <= o.raio - (d > o.raio - 1 ? m.rand.nextDouble() * 0.9 : 0)) {
                    BlockPos p = new BlockPos(o.cx + o.x, o.cy + o.y, o.cz + o.z);
                    if (remover(m, p)) {
                        resta--;
                        if (++o.pedacos % 60 == 0) {
                            estilhacos(m, p, 10);
                            m.spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 1, 0.5, 0.5, 0.5, 0.02);
                        }
                    }
                }
                if (!o.avancar()) { acabou = true; break; }
            }
            if (acabou) fila.poll();
        }
        if (fila.isEmpty()) FILAS.remove(e.world);
    }

    @SubscribeEvent
    public static void descarregou(WorldEvent.Unload e) { FILAS.remove(e.getWorld()); }
}
