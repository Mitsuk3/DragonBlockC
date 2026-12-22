package com.jinryuu.dragonblockc.movimento;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Regras de movimento e luta corpo a corpo (servidor). Codigo proprio, com a mesma dinamica do Dragon Mine Z:
 * voo com inercia, dash simples e duplo, esquiva para tras do atacante, sequencia de golpes com arremesso e perseguicao, bloqueio.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Movimento {
    /** Pontos de atributo exigidos para voar. */
    private static final int RECARGA_DASH = 30, RECARGA_DUPLO = 70, JANELA_DUPLO = 15, JANELA_ESQUIVA = 8, JANELA_PERSEGUIR = 30, JANELA_COMBO = 18;
    private static final UUID VELOCIDADE = UUID.fromString("5f3b3c52-1f1c-4b52-a4d4-2b1b8a7e3c11");
    public static final Set<UUID> VOANDO = ConcurrentHashMap.newKeySet(), RAPIDO = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Luta> LUTAS = new ConcurrentHashMap<>();

    /** Estado passageiro de combate de cada jogador; tempos em ticksExisted do servidor. */
    private static class Luta {
        long dashAte, duploAte, duploPermitido, esquivaAte, feridoEm = -100, golpeEm = -100, bloqueioEm = -1, perseguirAte;
        int golpe;
        UUID atacante, arremessado;
    }

    private static Luta luta(PlayerEntity p) { return LUTAS.computeIfAbsent(p.getUniqueID(), i -> new Luta()); }
    private static long agora(PlayerEntity p) { return p.getServer().getTickCounter(); }

    // ------------------------------------------------------------------ voo

    public static void voar(ServerPlayerEntity p, boolean liga) {
        if (liga == VOANDO.contains(p.getUniqueID())) return;
        if (liga) {
            if (!CoreDados.racaEscolhida(p) || p.isPassenger() || Cenas.emCena(p)) return;
            if (Habilidade.VOO.nivel(p) == 0 && !p.isCreative()) {
                p.sendStatusMessage(new TranslationTextComponent("dragonblockc.voo.aprenda"), true);
                Rede.enviarVisual(p);
                return;
            }
            if (CoreDados.ki(p) < CoreRegras.kiMax(p) / 50 && !p.isCreative()) {
                p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sem_ki"), true);
                Rede.enviarVisual(p);
                return;
            }
            VOANDO.add(p.getUniqueID());
            ModSons.tocar(p, ModSons.MOV_VOO.get(), 0.7f);
        } else {
            VOANDO.remove(p.getUniqueID());
            RAPIDO.remove(p.getUniqueID());
        }
        permitirVoo(p);
        Rede.enviarVisual(p);
    }

    /** allowFlying evita a expulsao por "voo nao permitido" e o dano de queda. */
    private static void permitirVoo(ServerPlayerEntity p) {
        boolean pode = VOANDO.contains(p.getUniqueID()) || p.isCreative() || p.isSpectator();
        p.abilities.allowFlying = pode;
        if (!pode) p.abilities.isFlying = false;
        p.fallDistance = 0;
        p.sendPlayerAbilities();
    }

    /** Ki gasto em meio segundo de voo. */
    public static long gastoVoo(ServerPlayerEntity p, long max) {
        if (!VOANDO.contains(p.getUniqueID()) || p.isCreative()) return 0;
        double taxa = (RAPIDO.contains(p.getUniqueID()) ? 0.008 : 0.003) * 100.0 / (100.0 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.MEN) - 5)) * (1.05 - 0.05 * Habilidade.VOO.nivel(p));
        long gasto = Math.max(1, (long) (max * taxa));
        if (CoreDados.ki(p) <= gasto) {
            voar(p, false);
            p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sem_ki"), true);
        }
        return Math.min(gasto, CoreDados.ki(p));
    }

    // ------------------------------------------------------------------ dash

    public static void dash(ServerPlayerEntity p, float lado, float frente, boolean duplo) {
        if (!CoreDados.racaEscolhida(p) || Cenas.emCena(p) || p.isPassenger() || Float.isNaN(lado) || Float.isNaN(frente)) return;
        if (Habilidade.DASH.nivel(p) == 0) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.dash.aprenda"), true); return; }
        Luta l = luta(p);
        long t = agora(p);
        if (perseguir(p, l, t) || esquivar(p, l, t)) return;
        if (duplo ? t > l.duploPermitido || t < l.duploAte : t < l.dashAte) return;
        if (!com.jinryuu.dragonblockc.core.Ficha.gastarVigor(p, (duplo ? 0.12 : 0.07) * (1 - 0.04 * Habilidade.DASH.nivel(p)))) return;
        l.dashAte = t + RECARGA_DASH;
        if (duplo) { l.duploAte = t + RECARGA_DUPLO; l.duploPermitido = 0; } else l.duploPermitido = t + JANELA_DUPLO;

        double yaw = Math.toRadians(p.rotationYaw);
        Vec3d f = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw)), d = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d dir = f.scale(Math.signum(frente)).add(d.scale(Math.signum(lado)));
        dir = dir.lengthSquared() < 0.01 ? f : dir.normalize();
        double forca = (1.15 + com.jinryuu.dragonblockc.core.SemLimite.teto(Math.max(0, CoreRegras.efetivo(p, CoreRegras.DES) - 5) * 0.004, 1.4)) * (duplo ? 1.5 : 1.0) * (0.95 + 0.05 * Habilidade.DASH.nivel(p));
        boolean voando = VOANDO.contains(p.getUniqueID());
        impulso(p, dir.scale(voando ? forca * 1.4 : forca).add(0, voando ? 0 : p.onGround ? 0.32 : 0.18, 0));
        ((ServerWorld) p.world).spawnParticle(ParticleTypes.CLOUD, p.getPosX(), p.getPosY() + 0.3, p.getPosZ(), 12, 0.3, 0.1, 0.3, 0.05);
        ModSons.tocar(p, ModSons.MOV_DASH.get(), 1.0f);
        PacoteEfeito.paraTodos(p, PacoteEfeito.DASH, Math.signum(lado), Math.signum(frente));
    }

    /** O cliente e quem move o jogador: manda a velocidade pelo canal normal do jogo. */
    private static void impulso(ServerPlayerEntity p, Vec3d v) {
        p.setMotion(v);
        p.velocityChanged = true;
        p.fallDistance = 0;
    }

    private static boolean gastar(ServerPlayerEntity p, long custo) {
        if (p.isCreative()) return true;
        if (CoreDados.ki(p) < custo) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sem_ki"), true); return false; }
        CoreDados.setKi(p, CoreDados.ki(p) - custo);
        Rede.sincronizar(p);
        return true;
    }

    /** Depois do golpe que arremessa, o dash leva para junto do alvo no ar. */
    private static boolean perseguir(ServerPlayerEntity p, Luta l, long t) {
        if (l.arremessado == null || t > l.perseguirAte) return false;
        LivingEntity alvo = achar(p, l.arremessado, 48);
        l.arremessado = null;
        return alvo != null && aparecerAtras(p, alvo, 1.6);
    }

    /** Dash logo depois de apanhar: some e aparece atras de quem bateu. */
    private static boolean esquivar(ServerPlayerEntity p, Luta l, long t) {
        if (l.atacante == null || t - l.feridoEm > JANELA_ESQUIVA || t < l.esquivaAte) return false;
        LivingEntity alvo = achar(p, l.atacante, 24);
        l.atacante = null;
        if (alvo == null || !gastar(p, Math.max(3, CoreRegras.kiMax(p) / 25)) || !aparecerAtras(p, alvo, 1.4)) return false;
        l.esquivaAte = t + 40;
        p.hurtResistantTime = 20;
        return true;
    }

    private static LivingEntity achar(ServerPlayerEntity p, UUID id, double alcance) {
        Entity e = ((ServerWorld) p.world).getEntityByUuid(id);
        return e instanceof LivingEntity && e.isAlive() && e.getDistance(p) <= alcance ? (LivingEntity) e : null;
    }

    /** false se nao houver espaco livre. */
    public static boolean aparecerAtras(LivingEntity quem, LivingEntity alvo, double distancia) {
        double yaw = Math.toRadians(alvo.rotationYawHead);
        double x = alvo.getPosX() + Math.sin(yaw) * distancia, z = alvo.getPosZ() - Math.cos(yaw) * distancia, y = alvo.getPosY();
        for (int i = 0; i <= 2; i++) {
            if (!livre(quem.world, x, y + i, z)) continue;
            efeitoSumir(quem);
            float giro = (float) Math.toDegrees(Math.atan2(alvo.getPosZ() - z, alvo.getPosX() - x)) - 90.0f;
            if (quem instanceof ServerPlayerEntity) ((ServerPlayerEntity) quem).connection.setPlayerLocation(x, y + i, z, giro, quem.rotationPitch);
            else { quem.setPositionAndUpdate(x, y + i, z); quem.rotationYaw = giro; quem.rotationYawHead = giro; }
            quem.fallDistance = 0;
            efeitoSumir(quem);
            return true;
        }
        return false;
    }

    /** Leva o jogador a um ponto livre, com o som e a fumaca do teletransporte. */
    static void sumir(ServerPlayerEntity p, double x, double y, double z) {
        efeitoSumir(p);
        p.connection.setPlayerLocation(x, y, z, p.rotationYaw, p.rotationPitch);
        p.fallDistance = 0;
        efeitoSumir(p);
    }

    private static boolean livre(World w, double x, double y, double z) {
        BlockPos b = new BlockPos(x, y + 0.1, z);
        return !w.getBlockState(b).getMaterial().blocksMovement() && !w.getBlockState(b.up()).getMaterial().blocksMovement();
    }

    private static void efeitoSumir(LivingEntity e) {
        ((ServerWorld) e.world).spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 8, 0.2, 0.6, 0.2, 0.01);
        ModSons.tocar(e, ModSons.MOV_TELEPORTE.get(), 1.0f);
    }

    // ------------------------------------------------------------------ bloqueio

    public static boolean bloqueando(PlayerEntity p) { Luta l = LUTAS.get(p.getUniqueID()); return l != null && l.bloqueioEm >= 0; }

    public static void bloquear(ServerPlayerEntity p, boolean liga) {
        if (liga && (!CoreDados.racaEscolhida(p) || Cenas.emCena(p))) return;
        if (bloqueando(p) == liga) return;
        luta(p).bloqueioEm = liga ? agora(p) : -1;
        Rede.enviarVisual(p);
    }

    private static boolean deFrente(PlayerEntity p, DamageSource f) {
        Vec3d o = f.getDamageLocation();
        if (o == null) return false;
        Vec3d d = new Vec3d(o.x - p.getPosX(), 0, o.z - p.getPosZ());
        Vec3d olhar = p.getLookVec();
        return d.lengthSquared() < 0.25 || d.normalize().dotProduct(new Vec3d(olhar.x, 0, olhar.z).normalize()) > 0.0;
    }

    // ------------------------------------------------------------------ eventos

    /** Roda depois das contas de forca e defesa do nucleo. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving().world.isRemote) return;
        Entity autor = e.getSource().getTrueSource();
        boolean ki = KiEntity.TIPO_DANO.equals(e.getSource().getDamageType());
        if (e.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
            Luta l = luta(p);
            long t = agora(p);
            if (autor instanceof LivingEntity && autor != p) { l.feridoEm = t; l.atacante = autor.getUniqueID(); }
            if (l.bloqueioEm >= 0 && deFrente(p, e.getSource())) {
                boolean perfeito = t - l.bloqueioEm <= 5;
                ModSons.tocar(p, ModSons.MOV_BLOQUEIO.get(), 1.0f);
                ((ServerWorld) p.world).spawnParticle(ParticleTypes.CRIT, p.getPosX(), p.getPosY() + 1.2, p.getPosZ(), 10, 0.3, 0.3, 0.3, 0.2);
                if (perfeito) {
                    e.setCanceled(true);
                    if (autor instanceof LivingEntity && !ki) {
                        LivingEntity a = (LivingEntity) autor;
                        a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 25, 6, false, false));
                        a.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 25, 1, false, false));
                    }
                    return;
                }
                if (com.jinryuu.dragonblockc.core.Ficha.gastarVigor(p, 0.05)) {
                    e.setAmount(e.getAmount() * 0.35f);
                } else bloquear(p, false); // defesa quebrada
            }
        }
        if (autor instanceof ServerPlayerEntity && autor != e.getEntityLiving() && !ki && "player".equals(e.getSource().getDamageType())) {
            golpe((ServerPlayerEntity) autor, e.getEntityLiving(), e);
        }
        if (autor instanceof ServerPlayerEntity || e.getEntityLiving() instanceof ServerPlayerEntity) {
            PacoteEfeito.paraTodos(e.getEntityLiving(), PacoteEfeito.DANO, e.getAmount(), ki ? 1 : 0);
        }
    }

    /** Quatro golpes seguidos de mao vazia; o quarto arremessa. */
    private static void golpe(ServerPlayerEntity p, LivingEntity alvo, LivingHurtEvent e) {
        if (!CoreDados.racaEscolhida(p) || !p.getHeldItemMainhand().isEmpty()) return;
        Luta l = luta(p);
        long t = agora(p);
        l.golpe = t - l.golpeEm <= JANELA_COMBO ? l.golpe % 4 + 1 : 1;
        l.golpeEm = t;
        PacoteEfeito.paraTodos(p, PacoteEfeito.GOLPE, l.golpe, 0);
        if (l.golpe < 4) { ModSons.tocar(alvo, ModSons.LUTA_SOCO.get(), 0.9f); return; }
        e.setAmount(e.getAmount() * 1.6f);
        ModSons.tocar(alvo, ModSons.LUTA_FINALIZADOR.get(), 1.3f);
        ((ServerWorld) p.world).spawnParticle(ParticleTypes.EXPLOSION, alvo.getPosX(), alvo.getPosY() + alvo.getHeight() * 0.6, alvo.getPosZ(), 2, 0.2, 0.2, 0.2, 0);
        PacoteEfeito.tremor(p, alvo.getPosX(), alvo.getPosY(), alvo.getPosZ(), 12, 1.2f, 6);
        IAttributeInstance resist = alvo.getAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE);
        double solta = 1 - (resist == null ? 0 : resist.getValue());
        if (solta <= 0.05) return;
        Vec3d olhar = p.getLookVec();
        ARREMESSOS.put(alvo.getUniqueID(), new Vec3d(olhar.x * 1.7, Math.max(0.45, olhar.y * 1.5), olhar.z * 1.7).scale(solta));
        l.arremessado = alvo.getUniqueID();
        l.perseguirAte = t + JANELA_PERSEGUIR;
    }

    /** Aplicado no tick seguinte, para o recuo normal do jogo nao apagar o arremesso. */
    private static final Map<UUID, Vec3d> ARREMESSOS = new HashMap<>();

    @SubscribeEvent
    public static void tickMundo(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ARREMESSOS.isEmpty() || !(e.world instanceof ServerWorld)) return;
        ARREMESSOS.entrySet().removeIf(a -> {
            Entity alvo = ((ServerWorld) e.world).getEntityByUuid(a.getKey());
            if (alvo == null) return false;
            alvo.setMotion(a.getValue());
            alvo.velocityChanged = true;
            alvo.onGround = false;
            return true;
        });
        if (ARREMESSOS.size() > 64) ARREMESSOS.clear();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (VOANDO.contains(p.getUniqueID())) {
            p.fallDistance = 0;
            if (p.isPassenger() || p.isSpectator() || !p.isAlive()) voar(p, false);
            else if (!p.abilities.allowFlying) permitirVoo(p); // troca de modo de jogo ou de mundo
        }
        if (p.ticksExisted % 10 == 0) velocidade(p);
    }

    /** Turbo (R): corre e voa mais rapido enquanto houver vigor. */
    public static void turbo(ServerPlayerEntity p) {
        boolean liga = !com.jinryuu.dragonblockc.core.Ficha.op(p, com.jinryuu.dragonblockc.core.Ficha.TURBO);
        if (liga && com.jinryuu.dragonblockc.core.Ficha.vigor(p) < com.jinryuu.dragonblockc.core.Ficha.vigorMax(p) * 0.1) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sem_vigor"), true); return; }
        com.jinryuu.dragonblockc.core.Ficha.op(p, com.jinryuu.dragonblockc.core.Ficha.TURBO, liga);
        p.sendStatusMessage(new TranslationTextComponent(liga ? "dragonblockc.turbo.ligou" : "dragonblockc.turbo.desligou"), true);
        if (liga) { ModSons.tocar(p, ModSons.FORMA_AURA.get(), 0.7f); ((ServerWorld) p.world).spawnParticle(ParticleTypes.CLOUD, p.getPosX(), p.getPosY() + 0.3, p.getPosZ(), 16, 0.4, 0.2, 0.4, 0.08); }
        Rede.enviarVisual(p);
    }

    /** Destreza deixa a corrida mais rapida (sem teto; use a liberacao de poder para correr mais devagar). */
    private static void velocidade(ServerPlayerEntity p) {
        IAttributeInstance a = p.getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        double bonus = CoreDados.racaEscolhida(p) && p.isSprinting()
                ? com.jinryuu.dragonblockc.core.SemLimite.teto(Math.max(0, CoreRegras.efetivo(p, CoreRegras.DES) - 5) * 0.003 * CoreDados.lib(p) / 100.0, 0.9) + (com.jinryuu.dragonblockc.core.Ficha.op(p, com.jinryuu.dragonblockc.core.Ficha.TURBO) ? 0.7 : 0) : 0;
        AttributeModifier m = a.getModifier(VELOCIDADE);
        if (m != null && Math.abs(m.getAmount() - bonus) < 0.001) return;
        if (m != null) a.removeModifier(m);
        if (bonus > 0) a.applyModifier(new AttributeModifier(VELOCIDADE, "dragonblockc_corrida", bonus, AttributeModifier.Operation.MULTIPLY_TOTAL).setSaved(false));
    }

    @SubscribeEvent
    public static void queda(LivingFallEvent e) {
        if (!(e.getEntityLiving() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
        if (CoreDados.racaEscolhida(p)) e.setDistance((float) (e.getDistance() - CoreRegras.efetivo(p, CoreRegras.CON) * 0.1));
    }

    /**
     * O servidor compara o deslocamento com a velocidade que ele conhece e recusa mais de 10 blocos por tick. Entre um tick e outro, quando os
     * pacotes de movimento sao lidos, quem voa recebe a velocidade permitida; durante o tick ela volta a zero, para nao virar empurrao.
     */
    @SubscribeEvent
    public static void limiteDeVoo(TickEvent.ServerTickEvent e) {
        net.minecraft.server.MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
        if (s == null || VOANDO.isEmpty()) return;
        Vec3d v = e.phase == TickEvent.Phase.END ? new Vec3d(0, com.jinryuu.dragonblockc.Config.VOO_MAXIMO.get() + 4, 0) : Vec3d.ZERO;
        for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) if (VOANDO.contains(p.getUniqueID())) p.setMotion(v);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void antesDoGolpe(LivingAttackEvent e) {
        if (e.getEntityLiving() instanceof ServerPlayerEntity && VOANDO.contains(e.getEntityLiving().getUniqueID())) e.getEntityLiving().setMotion(Vec3d.ZERO);
    }

    /** Aviso para o cliente quando o golpe e anulado pela esquiva. */
    @SubscribeEvent
    public static void atacado(LivingAttackEvent e) {
        if (e.getEntityLiving() instanceof PlayerEntity && Cenas.emCena((PlayerEntity) e.getEntityLiving()) && e.getSource() != DamageSource.OUT_OF_WORLD) e.setCanceled(true);
    }

    private static void esquecer(PlayerEntity p) {
        VOANDO.remove(p.getUniqueID()); RAPIDO.remove(p.getUniqueID()); LUTAS.remove(p.getUniqueID());
        if (p instanceof ServerPlayerEntity) permitirVoo((ServerPlayerEntity) p);
    }

    @SubscribeEvent public static void entrou(PlayerEvent.PlayerLoggedInEvent e) { esquecer(e.getPlayer()); }
    @SubscribeEvent public static void renasceu(PlayerEvent.PlayerRespawnEvent e) { esquecer(e.getPlayer()); }
    @SubscribeEvent public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) {
        VOANDO.remove(e.getPlayer().getUniqueID()); RAPIDO.remove(e.getPlayer().getUniqueID()); LUTAS.remove(e.getPlayer().getUniqueID());
    }
}
