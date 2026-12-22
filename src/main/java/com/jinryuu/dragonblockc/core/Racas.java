package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.jinryuu.dragonblockc.rede.Rede;
import com.jinryuu.dragonblockc.saga.ChefeEntity;
import com.jinryuu.dragonblockc.saga.SagaServidor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dons passivos e habilidade ativa (tecla H) de cada raca. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Racas {
    private static final String ATIVA = "racial", BRADO = "brado", ZENKAI = "zenkai", FOLEGO = "folego", FERIDO = "ferido";

    private static Raca raca(PlayerEntity p) { return CoreDados.racaEscolhida(p) ? Raca.porIndice(CoreDados.raca(p)) : null; }

    /** Humanos aprendem mais rapido. */
    public static long bonusTp(PlayerEntity p, long tp) {
        if (raca(p) == Raca.HUMANO) tp += Math.max(1, tp * 3 / 10);
        return Math.max(1, (long) (tp * Ficha.ganhoTp(p) * com.jinryuu.dragonblockc.treino.Treino.bonus(p)));
    }
    /** Humanos controlam melhor o ki. */
    public static double fatorCustoKi(PlayerEntity p) { return raca(p) == Raca.HUMANO ? 0.85 : 1.0; }

    // ------------------------------------------------------------------ passivas

    @SubscribeEvent
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving().world.isRemote) return;
        if (e.getSource().getTrueSource() instanceof PlayerEntity) {
            PlayerEntity a = (PlayerEntity) e.getSource().getTrueSource();
            if (raca(a) == Raca.MEIO_SAIYAJIN) { // furia: ate +50% com a vida no fim
                e.setAmount(e.getAmount() * (1.5f - 0.5f * Math.min(1, a.getHealth() / a.getMaxHealth())));
            }
            if (CoreDados.emRecarga(a, BRADO)) e.setAmount(e.getAmount() * 1.3f);
        }
        if (e.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
            CoreDados.iniciarRecarga(p, FERIDO, 100);
            if (raca(p) == Raca.ANDROIDE && KiEntity.TIPO_DANO.equals(e.getSource().getDamageType())) { // absorve parte do ki inimigo
                CoreDados.setKi(p, Math.min(CoreRegras.kiMax(p), CoreDados.ki(p) + (long) (e.getAmount() * 2)));
                e.setAmount(e.getAmount() * 0.75f);
            }
            if (raca(p) == Raca.MAJIN && !KiEntity.TIPO_DANO.equals(e.getSource().getDamageType())) e.setAmount(e.getAmount() * 0.75f);
        }
    }

    @SubscribeEvent
    public static void queda(LivingFallEvent e) {
        if (e.getEntityLiving() instanceof PlayerEntity && raca((PlayerEntity) e.getEntityLiving()) == Raca.MAJIN) e.setCanceled(true);
    }

    /** Vida guardada pelo dragao e resistencia dos arcosianos. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void quaseMorte(LivingDeathEvent e) {
        if (!(e.getEntityLiving() instanceof ServerPlayerEntity) || e.getSource() == DamageSource.OUT_OF_WORLD) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
        if (raca(p) == Raca.ARCOSIANO && !CoreDados.emRecarga(p, FOLEGO)) {
            e.setCanceled(true);
            p.setHealth(Math.max(1, p.getMaxHealth() * 0.1f));
            CoreDados.iniciarRecarga(p, FOLEGO, 20 * 600);
            aviso(p, "dragonblockc.raca.folego");
        } else if (CoreDados.vidasExtras(p) > 0) {
            e.setCanceled(true);
            CoreDados.setVidasExtras(p, CoreDados.vidasExtras(p) - 1);
            p.setHealth(p.getMaxHealth());
            p.clearActivePotions();
            ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 1.0f);
            particulas(p, ParticleTypes.TOTEM_OF_UNDYING, 60);
            aviso(p, "dragonblockc.reviveu");
        } else return;
        p.hurtResistantTime = 40;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0 || !e.player.isAlive()) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Raca r = raca(p);
        if (r == null) return;
        boolean calmo = !CoreDados.emRecarga(p, FERIDO);
        if (r == Raca.NAMEKUSEIJIN && calmo) p.heal(p.getMaxHealth() * 0.01f);
        if (r == Raca.MAJIN && p.getHealth() < p.getMaxHealth() * 0.4f) p.heal(p.getMaxHealth() * 0.01f);
        if (r == Raca.ARCOSIANO || r == Raca.ANDROIDE) p.setAir(p.getMaxAir());
        if (r == Raca.ANDROIDE) { // reator de energia infinita: o ki se refaz sozinho, mesmo transformado
            CoreDados.setKi(p, Math.min(CoreRegras.kiMax(p), CoreDados.ki(p) + Math.max(1, CoreRegras.kiMax(p) / 80)));
            if (p.ticksExisted % 80 == 0 && p.getFoodStats().getFoodLevel() < 20) p.getFoodStats().addStats(1, 0.2f);
        }
        if (r == Raca.KAIOSHIN) for (PlayerEntity o : p.world.getPlayers()) if ((o == p || Grupo.juntos(p, o)) && o.getDistance(p) < 12 && !CoreDados.emRecarga(o, FERIDO)) o.heal(o.getMaxHealth() * 0.012f);
        if (r == Raca.SAIYAJIN) zenkai(p, calmo);
    }

    /** Sobreviver a uma surra (menos de 15% de vida) deixa o saiyajin mais forte. */
    private static void zenkai(ServerPlayerEntity p, boolean calmo) {
        boolean marcado = CoreDados.dados(p).getBoolean("quaseMorreu");
        if (!marcado && p.getHealth() < p.getMaxHealth() * 0.15f && !CoreDados.emRecarga(p, ZENKAI)) CoreDados.dados(p).putBoolean("quaseMorreu", true);
        if (!marcado || !calmo || p.getHealth() < p.getMaxHealth() * 0.5f) return;
        CoreDados.dados(p).putBoolean("quaseMorreu", false);
        CoreDados.iniciarRecarga(p, ZENKAI, 20 * 600);
        long ganho = Math.max(1, CoreDados.totalPontos(p) / 100);
        for (int i : new int[]{CoreRegras.FOR, CoreRegras.CON, CoreRegras.ESP}) CoreDados.setAttr(p, i, CoreDados.attr(p, i) + ganho);
        CoreRegras.aplicarVida(p);
        aviso(p, "dragonblockc.raca.zenkai");
        ModSons.tocar(p, ModSons.FORMA_PODER.get(), 1.0f);
        Rede.sincronizar(p);
    }

    // ------------------------------------------------------------------ habilidade ativa

    public static void habilidade(ServerPlayerEntity p) {
        Raca r = raca(p);
        if (r == null) return;
        long resta = CoreDados.restaRecarga(p, ATIVA);
        if (resta > 0) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.raca.recarga", resta / 20 + 1), true); return; }
        long custo = CoreRegras.kiMax(p) / 5;
        if (CoreDados.ki(p) < custo && !p.isCreative()) { aviso(p, "dragonblockc.sem_ki"); return; }
        int recarga;
        switch (r) {
            case SAIYAJIN: recarga = brado(p, 9, 200); break;
            case MEIO_SAIYAJIN: recarga = brado(p, 5, 300); break;
            case HUMANO: recarga = taiyoken(p); break;
            case NAMEKUSEIJIN: recarga = regenerar(p); break;
            case ARCOSIANO: recarga = psiquico(p); break;
            case ANDROIDE: recarga = barreira(p); break;
            case KAIOSHIN: recarga = curaDivina(p); break;
            default: recarga = absorver(p);
        }
        if (recarga <= 0) return;
        if (SagaServidor.domDaRaca(p)) recarga /= 2; // premio do Caminho da Raca
        CoreDados.setKi(p, CoreDados.ki(p) - Math.min(custo, CoreDados.ki(p)));
        CoreDados.iniciarRecarga(p, ATIVA, recarga);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.racial." + r.ordinal()), true);
        Rede.sincronizar(p);
    }

    /** +30% de dano por alguns segundos e empurra quem esta em volta. */
    private static int brado(ServerPlayerEntity p, double raio, int ticks) {
        CoreDados.iniciarRecarga(p, BRADO, ticks);
        ModSons.tocar(p, ModSons.RACA_BRADO.get(), 1.5f);
        PacoteEfeito.tremor(p, p.getPosX(), p.getPosY(), p.getPosZ(), 32, 2f, 12);
        particulas(p, ParticleTypes.CLOUD, 40);
        for (LivingEntity a : emVolta(p, raio)) empurrar(p, a, 1.4);
        return 20 * 45;
    }

    /** Clarao que cega e desnorteia. */
    private static int taiyoken(ServerPlayerEntity p) {
        ModSons.tocar(p, ModSons.RACA_TAIYOKEN.get(), 1.5f);
        particulas(p, ParticleTypes.END_ROD, 120);
        for (LivingEntity a : emVolta(p, 14)) {
            boolean chefe = a instanceof ChefeEntity;
            a.addPotionEffect(new EffectInstance(Effects.BLINDNESS, chefe ? 40 : 120, 0));
            a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, chefe ? 40 : 120, 4));
            if (a instanceof MobEntity && !chefe) ((MobEntity) a).setAttackTarget(null);
        }
        return 20 * 40;
    }

    /** Campo de energia do androide: absorve dano por alguns segundos e empurra quem esta colado. */
    private static int barreira(ServerPlayerEntity p) {
        ModSons.tocar(p, ModSons.RACA_PSIQUICO.get(), 1.4f);
        p.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 200, Math.min(100, (int) (p.getMaxHealth() * 0.35f / 4)), false, true));
        p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 120, 1, false, true));
        particulas(p, ParticleTypes.END_ROD, 60);
        for (LivingEntity a : emVolta(p, 5)) empurrar(p, a, 1.2);
        return 20 * 45;
    }

    /** O Kaioshin cura a si e a todos os jogadores em volta, e tira os efeitos ruins. */
    private static int curaDivina(ServerPlayerEntity p) {
        ModSons.tocar(p, ModSons.RACA_REGENERAR.get(), 1.4f);
        for (PlayerEntity o : p.world.getPlayers()) {
            if (o.getDistance(p) > 14 || !o.isAlive()) continue;
            o.heal(o.getMaxHealth() * 0.45f);
            for (net.minecraft.potion.Effect f : new net.minecraft.potion.Effect[]{Effects.POISON, Effects.WITHER, Effects.BLINDNESS, Effects.SLOWNESS, Effects.WEAKNESS}) o.removePotionEffect(f);
            particulas(o, ParticleTypes.HAPPY_VILLAGER, 40);
        }
        return 20 * 60;
    }

    private static int regenerar(ServerPlayerEntity p) {
        if (p.getHealth() >= p.getMaxHealth()) { aviso(p, "dragonblockc.raca.vida_cheia"); return 0; }
        p.heal(p.getMaxHealth() * 0.4f);
        p.removePotionEffect(Effects.POISON);
        p.removePotionEffect(Effects.WITHER);
        ModSons.tocar(p, ModSons.RACA_REGENERAR.get(), 1.0f);
        particulas(p, ParticleTypes.HAPPY_VILLAGER, 40);
        return 20 * 60;
    }

    /** Segura o alvo no ar e causa dano pelo espirito. */
    private static int psiquico(ServerPlayerEntity p) {
        LivingEntity a = naMira(p, 24);
        if (a == null) { aviso(p, "dragonblockc.raca.sem_alvo"); return 0; }
        ModSons.tocar(a, ModSons.RACA_PSIQUICO.get(), 1.3f);
        a.addPotionEffect(new EffectInstance(Effects.LEVITATION, a instanceof ChefeEntity ? 20 : 50, 2));
        a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 70, 6));
        a.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 70, 2));
        a.attackEntityFrom(new net.minecraft.util.EntityDamageSource(KiEntity.TIPO_DANO, p), (float) (4 + CoreRegras.efetivo(p, CoreRegras.ESP) * 0.8));
        particulas(a, ParticleTypes.WITCH, 40);
        return 20 * 30;
    }

    /** Absorve quem esta com pouca vida: cura, ki e TP em triplo. Chefes e jogadores resistem. */
    private static int absorver(ServerPlayerEntity p) {
        LivingEntity a = naMira(p, 10);
        if (a == null) { aviso(p, "dragonblockc.raca.sem_alvo"); return 0; }
        if (a instanceof ChefeEntity || a instanceof PlayerEntity || !a.isNonBoss() || a.getHealth() > Math.max(10, a.getMaxHealth() * 0.35f)) {
            aviso(p, "dragonblockc.raca.resistiu");
            return 0;
        }
        ModSons.tocar(p, ModSons.RACA_ABSORVER.get(), 1.3f);
        particulas(a, ParticleTypes.WITCH, 60);
        CoreDados.setTp(p, CoreDados.tp(p) + Math.max(3, (long) (a.getMaxHealth() * 1.5)));
        CoreDados.setKi(p, CoreRegras.kiMax(p));
        p.heal(p.getMaxHealth() * 0.3f);
        a.remove();
        return 20 * 30;
    }

    // ------------------------------------------------------------------ apoio

    private static void aviso(ServerPlayerEntity p, String chave) { p.sendStatusMessage(new TranslationTextComponent(chave), true); }

    private static void particulas(LivingEntity e, IParticleData tipo, int n) {
        ((ServerWorld) e.world).spawnParticle(tipo, e.getPosX(), e.getPosY() + e.getHeight() * 0.5, e.getPosZ(), n, 0.6, 0.8, 0.6, 0.2);
    }

    private static java.util.List<LivingEntity> emVolta(ServerPlayerEntity p, double raio) {
        return p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(raio), a -> a != p && a.isAlive() && !a.isSpectator() && a.getDistance(p) <= raio);
    }

    private static void empurrar(ServerPlayerEntity p, LivingEntity a, double forca) {
        Vec3d d = a.getPositionVec().subtract(p.getPositionVec());
        a.setMotion(new Vec3d(d.x, 0, d.z).normalize().scale(forca).add(0, 0.4, 0));
        a.velocityChanged = true;
    }

    /** Ser vivo mais perto do centro da mira. */
    public static LivingEntity naMira(PlayerEntity p, double alcance) {
        Vec3d olho = p.getEyePosition(1.0f), olhar = p.getLookVec();
        LivingEntity melhor = null;
        double nota = 0.94;
        AxisAlignedBB area = p.getBoundingBox().grow(alcance);
        for (LivingEntity a : p.world.getEntitiesWithinAABB(LivingEntity.class, area, x -> x != p && x.isAlive() && !x.isSpectator())) {
            Vec3d d = a.getBoundingBox().getCenter().subtract(olho);
            double dist = d.length();
            if (dist > alcance || !p.canEntityBeSeen(a)) continue;
            double n = d.normalize().dotProduct(olhar) + (dist < 3 ? 0.1 : 0);
            if (n > nota) { nota = n; melhor = a; }
        }
        return melhor;
    }
}
