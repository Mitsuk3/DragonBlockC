package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class CoreEventos {
    /** Resumo da ultima aparencia enviada de cada jogador: so reenvia quando muda. */
    private static final Map<UUID, Integer> ENVIADOS = new HashMap<>();

    @SubscribeEvent
    public static void comecouAVer(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayerEntity && e.getPlayer() instanceof ServerPlayerEntity) {
            Rede.enviarVisual((ServerPlayerEntity) e.getTarget(), (ServerPlayerEntity) e.getPlayer());
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
            CoreRegras.CARREGANDO.remove(p.getUniqueID());
            CoreRegras.aplicarVida(p);
            ENVIADOS.remove(p.getUniqueID()); // forca o envio da aparencia no proximo tick
            com.jinryuu.dragonblockc.ki.TecnicasProprias.enviar(p);
            Rede.sincronizar(p);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        CoreRegras.CARREGANDO.remove(e.getPlayer().getUniqueID());
        ENVIADOS.remove(e.getPlayer().getUniqueID());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
            CoreDados.setForma(p, -1);
            CoreRegras.aplicarVida(p);
            p.setHealth(p.getMaxHealth());
            CoreDados.setKi(p, CoreRegras.kiMax(p));
            Rede.sincronizar(p);
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        e.getPlayer().getPersistentData().put("jrmc", e.getOriginal().getPersistentData().getCompound("jrmc").copy());
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.world.isRemote) return;
        if (!(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 10 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        ServerWorld mundo = (ServerWorld) p.world;
        long max = CoreRegras.kiMax(p);
        long ki = CoreDados.ki(p);
        boolean carregando = CoreRegras.CARREGANDO.contains(p.getUniqueID());
        Forma forma = CoreRegras.forma(p);

        if (carregando) {
            double taxa = 0.025 * (1 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.MEN) - 5) * 0.01);
            ki = Math.min(max, ki + Math.max(1, (long) (max * taxa)));
            int cor = CoreDados.corAura(p);
            if (cor >= 0) aura(mundo, p, cor);
            else mundo.spawnParticle(ParticleTypes.END_ROD, p.getPosX(), p.getPosY() + 1.0, p.getPosZ(), 6, 0.4, 0.8, 0.4, 0.02);
        } else if (forma != null) {
            long gasto = Math.max(1, (long) (max * CoreRegras.consumo(p, forma) / 100.0 * 0.5));
            if (ki <= gasto) {
                ki = 0;
                CoreDados.setForma(p, -1);
                CoreRegras.aplicarVida(p);
                p.sendStatusMessage(new StringTextComponent("Seu ki acabou: transformação desfeita."), true);
            } else {
                ki -= gasto;
                CoreDados.somarMaestria(p, forma, 0.05); // 100% em cerca de 17 minutos de uso
            }
        } else if (ki < max) {
            ki = Math.min(max, ki + Math.max(1, (long) (max * 0.005)));
        }
        ki -= com.jinryuu.dragonblockc.movimento.Movimento.gastoVoo(p, max);
        if (ki > max) ki = max;
        CoreDados.setKi(p, ki);

        forma = CoreRegras.forma(p);
        if (forma != null) aura(mundo, p, forma.cor);
        Rede.sincronizar(p);
        int resumo = Visual.de(p).resumo();
        Integer ultimo = ENVIADOS.put(p.getUniqueID(), resumo);
        if (ultimo == null || ultimo != resumo) Rede.enviarVisual(p);
    }

    private static void aura(ServerWorld mundo, ServerPlayerEntity p, int cor) {
        float r = ((cor >> 16) & 0xFF) / 255f, g = ((cor >> 8) & 0xFF) / 255f, b = (cor & 0xFF) / 255f;
        mundo.spawnParticle(new RedstoneParticleData(r, g, b, 1.5f), p.getPosX(), p.getPosY() + 1.0, p.getPosZ(), 3, 0.4, 0.9, 0.4, 0.0);
    }

    @SubscribeEvent
    public static void dano(LivingHurtEvent e) {
        // Ki ja calcula o proprio dano pelo espirito; a forca so soma em golpes fisicos.
        if (e.getSource().getTrueSource() instanceof PlayerEntity && !KiEntity.TIPO_DANO.equals(e.getSource().getDamageType())) {
            PlayerEntity atacante = (PlayerEntity) e.getSource().getTrueSource();
            e.setAmount((float) (e.getAmount() + CoreRegras.bonusDano(atacante)));
        }
        if (e.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity alvo = (PlayerEntity) e.getEntityLiving();
            e.setAmount((float) (e.getAmount() * CoreRegras.fatorDefesa(alvo)));
        }
    }

    @SubscribeEvent
    public static void morte(LivingDeathEvent e) {
        if (e.getSource().getTrueSource() instanceof ServerPlayerEntity && !(e.getEntityLiving() instanceof PlayerEntity)) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getSource().getTrueSource();
            LivingEntity vitima = e.getEntityLiving();
            CoreDados.setTp(p, CoreDados.tp(p) + Racas.bonusTp(p, Math.max(1, (long) (vitima.getMaxHealth() / 2))));
            Rede.sincronizar(p);
        }
    }
}
