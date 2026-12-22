package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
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
            Rede.esquecer(p.getUniqueID());
            Ficha.op(p, Ficha.TESTE, false); Ficha.op(p, Ficha.TURBO, false);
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
            Ficha.op(p, Ficha.TURBO, false);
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
            double taxa = 0.025 * (1 + 0.1 * Habilidade.MEDITACAO.nivel(p)) * (1 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.MEN) - 5) * 0.01);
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
                Ficha.aviso(p, "dragonblockc.forma.acabou");
            } else {
                ki -= gasto;
                CoreDados.somarMaestria(p, forma, 0.05); // 100% em cerca de 17 minutos de uso
            }
        } else if (ki < max) {
            ki = Math.min(max, ki + Math.max(1, (long) (max * 0.005 * (1 + 0.2 * Habilidade.MEDITACAO.nivel(p)))));
        }
        // Acima de 100% de liberacao o corpo cobra: ki e vigor.
        if (CoreDados.lib(p) > 100 && !carregando) ki = Math.max(0, ki - Math.max(1, (long) (max * 0.0006 * (CoreDados.lib(p) - 100))));
        if (Ficha.op(p, Ficha.TURBO)) {
            if (p.isSprinting() || com.jinryuu.dragonblockc.movimento.Movimento.VOANDO.contains(p.getUniqueID())) Ficha.setVigor(p, Ficha.vigor(p) - Ficha.vigorMax(p) * 0.012);
            if (Ficha.vigor(p) < 1) { Ficha.op(p, Ficha.TURBO, false); Ficha.aviso(p, "dragonblockc.sem_vigor"); }
        } else Ficha.setVigor(p, Ficha.vigor(p) + Ficha.vigorMax(p) * (0.02 + 0.002 * Habilidade.RESISTENCIA.nivel(p)) * (com.jinryuu.dragonblockc.movimento.Movimento.bloqueando(p) ? 0.3 : 1));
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
            double soma = CoreRegras.bonusDano(atacante);
            int punho = Habilidade.PUNHO.nivel(atacante);
            if (atacante instanceof ServerPlayerEntity && punho > 0 && atacante.getHeldItemMainhand().isEmpty() && Ficha.op(atacante, Ficha.PUNHO)) { // Punho de Ki: soma espirito e gasta ki
                long custo = Math.max(1, CoreRegras.kiMax(atacante) / 150);
                if (CoreDados.ki(atacante) >= custo) { CoreDados.setKi(atacante, CoreDados.ki(atacante) - custo); soma += CoreRegras.efetivo(atacante, CoreRegras.ESP) * 0.02 * punho; }
            }
            int lamina = Habilidade.INFUSAO.nivel(atacante);
            net.minecraft.item.Item arma = atacante.getHeldItemMainhand().getItem();
            if (atacante instanceof ServerPlayerEntity && lamina > 0 && Ficha.op(atacante, Ficha.PUNHO) && (arma instanceof net.minecraft.item.SwordItem || arma instanceof net.minecraft.item.AxeItem)) { // Infusao de Ki: a mesma ideia, na arma
                long custo = Math.max(1, CoreRegras.kiMax(atacante) / 150);
                if (CoreDados.ki(atacante) >= custo) { CoreDados.setKi(atacante, CoreDados.ki(atacante) - custo); soma += CoreRegras.efetivo(atacante, CoreRegras.ESP) * 0.02 * lamina; }
            }
            e.setAmount((float) ((e.getAmount() + soma) * (1 + 0.01 * Habilidade.PENETRACAO.nivel(atacante))));
        }
        if (e.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity alvo = (PlayerEntity) e.getEntityLiving();
            double fura = e.getSource().getTrueSource() instanceof PlayerEntity ? 0.03 * Habilidade.PENETRACAO.nivel((PlayerEntity) e.getSource().getTrueSource()) : 0;
            e.setAmount((float) (e.getAmount() * (CoreRegras.fatorDefesa(alvo) * (1 - fura) + fura)));
            int protecao = Habilidade.PROTECAO.nivel(alvo);
            if (alvo instanceof ServerPlayerEntity && protecao > 0 && Ficha.op(alvo, Ficha.PROTECAO)) { // Protecao de Ki: o ki paga parte do dano
                double segura = Math.min(e.getAmount() * 0.04 * protecao, CoreDados.ki(alvo) / 2.0);
                CoreDados.setKi(alvo, CoreDados.ki(alvo) - (long) (segura * 2));
                e.setAmount((float) (e.getAmount() - segura));
            }
        }
    }

    /** Quem e do mesmo grupo nao se fere. */
    @SubscribeEvent
    public static void amigos(net.minecraftforge.event.entity.living.LivingAttackEvent e) {
        if (e.getEntityLiving() instanceof PlayerEntity && e.getSource().getTrueSource() instanceof PlayerEntity && e.getSource().getTrueSource() != e.getEntityLiving()
                && Grupo.juntos((PlayerEntity) e.getEntityLiving(), (PlayerEntity) e.getSource().getTrueSource())) e.setCanceled(true);
    }

    /** Como no original, cada golpe ja ensina um pouco. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void aprender(LivingHurtEvent e) {
        if (!(e.getSource().getTrueSource() instanceof ServerPlayerEntity) || e.getSource().getTrueSource() == e.getEntityLiving() || e.isCanceled() || e.getAmount() < 0.5f) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getSource().getTrueSource();
        if (!CoreDados.racaEscolhida(p) || CoreDados.emRecarga(p, "licao")) return;
        CoreDados.iniciarRecarga(p, "licao", 10);
        CoreDados.setTp(p, CoreDados.tp(p) + Racas.bonusTp(p, 1 + Ficha.nivel(p) / 25));
    }

    /** Habilidade Pulo. No cliente o nivel vem da ficha recebida. */
    @SubscribeEvent
    public static void pulo(net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntityLiving() instanceof PlayerEntity)) return;
        PlayerEntity p = (PlayerEntity) e.getEntityLiving();
        int n = p.world.isRemote ? ClienteEstado.hab(Habilidade.PULO) : Habilidade.PULO.nivel(p);
        if (n > 1 && !p.isSneaking()) p.setMotion(p.getMotion().add(0, 0.045 * (n - 1), 0));
    }

    @SubscribeEvent
    public static void morte(LivingDeathEvent e) {
        if (e.getSource().getTrueSource() instanceof ServerPlayerEntity && !(e.getEntityLiving() instanceof PlayerEntity)) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getSource().getTrueSource();
            LivingEntity vitima = e.getEntityLiving();
            long tp = Racas.bonusTp(p, Math.max(1, (long) (vitima.getMaxHealth() / 2)));
            CoreDados.setTp(p, CoreDados.tp(p) + tp);
            for (ServerPlayerEntity o : Grupo.perto(p, 48)) { CoreDados.setTp(o, CoreDados.tp(o) + Math.max(1, tp / 3)); Rede.sincronizar(o); }
            Rede.sincronizar(p);
        }
    }
}
