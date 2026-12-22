package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.Config;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Pressao do ki: quem passa de 1000 pontos de atributo racha e arranca o chao em volta ao carregar o ki ou se transformar.
 * A cratera abre aos poucos, em forma de bacia, e o tamanho cresce com os pontos (10x mais pontos = 2,5 blocos a mais de raio).
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Pressao {
    private static class Foco { double x, y, z; int ticks, sobra; }
    private static final Map<UUID, Foco> FOCOS = new HashMap<>();

    /** Solta a pressao toda de uma vez (transformacao). */
    public static void estouro(ServerPlayerEntity p) {
        if (!vale(p)) return;
        Foco f = foco(p);
        f.ticks = 60;
        f.sobra = 24;
    }

    private static boolean vale(ServerPlayerEntity p) {
        return Config.PRESSAO.get() && !com.jinryuu.dragonblockc.core.Ficha.op(p, com.jinryuu.dragonblockc.core.Ficha.SEM_PRESSAO) && !com.jinryuu.dragonblockc.core.Ficha.op(p, com.jinryuu.dragonblockc.core.Ficha.TESTE) && CoreDados.totalPontos(p) > Config.PRESSAO_PONTOS.get() && !p.isSpectator() && Destruicao.permitida((ServerWorld) p.world, p);
    }

    private static Foco foco(ServerPlayerEntity p) {
        Foco f = FOCOS.computeIfAbsent(p.getUniqueID(), i -> new Foco());
        // Andou para outro lugar: comeca outra cratera. Afundar na propria cratera nao conta, senao ela nunca pararia.
        double dx = p.getPosX() - f.x, dz = p.getPosZ() - f.z;
        if (f.ticks == 0 || dx * dx + dz * dz > 9 || p.getPosY() > f.y + 3) { f.x = p.getPosX(); f.y = p.getPosY(); f.z = p.getPosZ(); f.ticks = 0; }
        return f;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 2 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Foco f = FOCOS.get(p.getUniqueID());
        boolean carrega = CoreRegras.CARREGANDO.contains(p.getUniqueID());
        if (!carrega && (f == null || f.sobra <= 0)) { if (f != null) FOCOS.remove(p.getUniqueID()); return; }
        if (!p.isAlive() || !vale(p)) return;
        f = foco(p);
        f.ticks += 2;
        if (f.sobra > 0) f.sobra--;
        double poder = Math.log10(CoreDados.totalPontos(p) / (double) Config.PRESSAO_PONTOS.get());
        double raio = Math.min(Config.PRESSAO_RAIO.get(), 2.5 + poder * 2.5) * Math.min(1, f.ticks / 60.0) * CoreDados.lib(p) / 100.0;
        if (raio < 0.8) return;
        double fundo = Math.min(raio * 0.7, 1 + poder * 0.9);
        ServerWorld m = (ServerWorld) p.world;
        BlockState pedaco = null;
        int n = 6 + (int) (raio * (f.sobra > 0 ? 8 : 3));
        for (int i = 0; i < n; i++) {
            double a = m.rand.nextDouble() * Math.PI * 2, d = Math.sqrt(m.rand.nextDouble()) * raio;
            int x = (int) Math.floor(f.x + Math.cos(a) * d), z = (int) Math.floor(f.z + Math.sin(a) * d);
            int chao = (int) Math.floor(f.y - 0.01) - (int) Math.floor(fundo * (1 - d * d / (raio * raio))), topo = (int) Math.ceil(f.y + raio * 0.8);
            // Tira sempre o bloco mais alto da coluna: paredes e arvores caem de cima para baixo.
            for (int y = topo; y > chao; y--) {
                BlockPos b = new BlockPos(x, y, z);
                BlockState s = m.getBlockState(b);
                if (s.isAir(m, b) || !Destruicao.remover(m, b)) continue;
                pedaco = s;
                m.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, s), x + 0.5, y + 1, z + 0.5, 3, 0.3, 0.2, 0.3, 0.1);
                m.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, s), x + 0.5, y + 1, z + 0.5, 0, 0, 1, 0, 0.9); // pedrinhas subindo
                break;
            }
        }
        if (pedaco == null) return;
        if (f.ticks % 8 == 0) {
            PacoteEfeito.tremor(p, p.getPosX(), p.getPosY(), p.getPosZ(), 16 + raio * 3, (float) (0.5 + poder * 0.4), 8);
            m.playSound(null, p.getPosition(), pedaco.getSoundType().getPlaceSound(), net.minecraft.util.SoundCategory.BLOCKS, 1.2f, 0.6f);
        }
        if (f.ticks % 40 == 0) ModSons.tocar(p, ModSons.FORMA_RAIO.get(), 0.6f);
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) { FOCOS.remove(e.getPlayer().getUniqueID()); }
}
