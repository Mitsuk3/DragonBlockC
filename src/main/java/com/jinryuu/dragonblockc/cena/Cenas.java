package com.jinryuu.dragonblockc.cena;

import com.jinryuu.dragonblockc.Config;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.movimento.Movimento;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Cena da primeira transformacao em cada forma. O servidor manda no tempo; o cliente cuida da camera, das poses e dos textos. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Cenas {
    /** Momento da explosao e fim da cena, em ticks. */
    public static final int EXPLODE = 110, FIM = 170;
    private static final Map<UUID, Cena> ATIVAS = new ConcurrentHashMap<>();

    private static class Cena {
        final Forma forma;
        final double x, y, z;
        int ticks;
        Cena(Forma f, PlayerEntity p) { forma = f; x = p.getPosX(); y = p.getPosY(); z = p.getPosZ(); }
    }

    public static boolean emCena(PlayerEntity p) { return ATIVAS.containsKey(p.getUniqueID()); }

    public static void iniciar(ServerPlayerEntity p, Forma f) {
        if (!Config.CENAS.get()) { CoreRegras.transformar(p, f); return; }
        Movimento.voar(p, false);
        Movimento.bloquear(p, false);
        CoreRegras.CARREGANDO.remove(p.getUniqueID());
        p.stopRiding();
        ATIVAS.put(p.getUniqueID(), new Cena(f, p));
        PacoteEfeito.paraTodos(p, PacoteEfeito.CENA, f.ordinal(), FIM);
        ModSons.tocar(p, ModSons.FORMA_CARGA.get(), 1.2f);
    }

    /** Pular leva direto para depois da explosao; a forma nunca se perde. */
    public static void pular(ServerPlayerEntity p) {
        Cena c = ATIVAS.get(p.getUniqueID());
        if (c != null && c.ticks > 10) terminar(p, c);
    }

    private static void terminar(ServerPlayerEntity p, Cena c) {
        ATIVAS.remove(p.getUniqueID());
        if (c.ticks < EXPLODE) CoreRegras.transformar(p, c.forma);
        PacoteEfeito.paraTodos(p, PacoteEfeito.CENA, c.forma.ordinal(), 0);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Cena c = ATIVAS.get(p.getUniqueID());
        if (c == null) return;
        if (!p.isAlive()) { ATIVAS.remove(p.getUniqueID()); return; }
        int t = ++c.ticks;
        ServerWorld m = (ServerWorld) p.world;
        p.fallDistance = 0;
        if (p.getDistanceSq(c.x, p.getPosY(), c.z) > 0.25) p.setPositionAndUpdate(c.x, p.getPosY(), c.z);

        if (t < EXPLODE) {
            float forca = t / (float) EXPLODE;
            Estilo es = Estilo.de(c.forma);
            poeira(m, p, (1.5 + forca * 3) * (es == Estilo.TERREMOTO ? 2 : 1), (int) ((2 + forca * 10) * es.poeira()));
            if (t % 4 == 0) PacoteEfeito.tremor(p, p.getPosX(), p.getPosY(), p.getPosZ(), 40, forca * es.tremor(), 6);
            if (t % 6 == 0) brilho(m, p, c.forma.cor, 4 + (int) (forca * 14), 0.5 + forca);
            es.antes(m, p, c.forma, t, forca);
            if (es != Estilo.DIVINO && es != Estilo.MAQUINA && t > 50 && t % 14 == 0) ModSons.tocar(p, ModSons.FORMA_RAIO.get(), 0.6f + forca);
            if (t == 60) ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.4f);
        } else if (t == EXPLODE) {
            CoreRegras.transformar(p, c.forma);
            CoreDados.setKi(p, CoreRegras.kiMax(p));
            p.setHealth(p.getMaxHealth());
            Estilo.de(c.forma).explodir(m, p, c.forma);
            m.spawnParticle(ParticleTypes.EXPLOSION, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 12, 2, 1, 2, 0);
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20;
                m.spawnParticle(ParticleTypes.CLOUD, p.getPosX() + Math.cos(a) * 2, p.getPosY() + 0.2, p.getPosZ() + Math.sin(a) * 2, 0, Math.cos(a), 0.05, Math.sin(a), 0.9);
            }
        } else {
            if (t % 5 == 0) brilho(m, p, c.forma.cor, 12, 0.9);
            if (t >= FIM) terminar(p, c);
        }
    }

    /** Pedacos do chao subindo em volta do jogador. */
    private static void poeira(ServerWorld m, PlayerEntity p, double raio, int quantos) {
        BlockState chao = m.getBlockState(new BlockPos(p.getPosX(), p.getPosY() - 0.5, p.getPosZ()));
        if (chao.getMaterial().isLiquid() || chao.isAir()) return;
        for (int i = 0; i < quantos; i++) {
            double a = m.rand.nextDouble() * Math.PI * 2, r = 0.8 + m.rand.nextDouble() * raio;
            m.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, chao), p.getPosX() + Math.cos(a) * r, p.getPosY() + 0.1, p.getPosZ() + Math.sin(a) * r, 0, 0, 1, 0, 0.6);
        }
    }

    private static void brilho(ServerWorld m, PlayerEntity p, int cor, int n, double abre) {
        m.spawnParticle(new RedstoneParticleData(((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 1.8f),
                p.getPosX(), p.getPosY() + 1.1, p.getPosZ(), n, abre, 1.0, abre, 0);
    }

    /** Rajada de ar de qualquer transformacao: empurra quem esta perto. */
    public static void onda(ServerPlayerEntity p, Forma f) {
        ServerWorld m = (ServerWorld) p.world;
        ModSons.tocar(p, ModSons.FORMA_SUBIR.get(), 1.4f);
        ModSons.tocar(p, ModSons.FORMA_EXPLOSAO.get(), 1.0f);
        brilho(m, p, f.cor, 40, 1.0);
        poeira(m, p, 3, 30);
        PacoteEfeito.tremor(p, p.getPosX(), p.getPosY(), p.getPosZ(), 48, 2.5f, 14);
        for (LivingEntity a : m.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(7))) {
            if (a == p || a.isPassenger(p) || a.isSpectator()) continue;
            Vec3d d = a.getPositionVec().subtract(p.getPositionVec());
            double dist = Math.max(0.5, d.length());
            a.setMotion(a.getMotion().add(new Vec3d(d.x, 0, d.z).normalize().scale(1.6 * (1 - dist / 12))).add(0, 0.35, 0));
            a.velocityChanged = true;
        }
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) {
        Cena c = ATIVAS.remove(e.getPlayer().getUniqueID());
        // Saiu antes da explosao: a forma ja e dele, e a cena nao se repete.
        if (c != null && c.ticks < EXPLODE) CoreDados.marcarUsada(e.getPlayer(), c.forma);
    }
}
