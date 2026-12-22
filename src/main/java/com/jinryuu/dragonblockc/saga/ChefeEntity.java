package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.movimento.Movimento;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.server.ServerWorld;

import java.util.EnumSet;
import java.util.UUID;

/** Inimigo da saga: pertence a um jogador, tem barra de vida, usa ki, avanca, some e reaparece atras. */
public class ChefeEntity extends LutadorEntity {
    /** Limite do atributo de vida no jogo; acima dele o dano recebido e dividido. */
    private static final double LIMITE = 1000;
    private final ServerBossInfo barra = new ServerBossInfo(getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);
    private UUID dono;
    private double divisor = 1, forca = 5;
    private boolean lacaio;
    private int semAlvo;
    private boolean torneio;
    /** Adversario do torneio: nao conta para a saga. */
    public void doTorneio() { torneio = true; }

    public ChefeEntity(EntityType<? extends ChefeEntity> tipo, World mundo) {
        super(tipo, mundo);
        hostil = true;
        enablePersistence();
        stepHeight = 1.1f;
    }

    public static ChefeEntity criar(ServerWorld m, ServerPlayerEntity dono, String skin, double vida, double dano, boolean lacaio) {
        ChefeEntity c = ModEntidades.CHEFE.get().create(m);
        if (c == null) return null;
        c.vestir(skin);
        c.dono = dono.getUniqueID();
        c.lacaio = lacaio;
        c.ajustar(vida, dano);
        c.setHealth(c.getMaxHealth());
        return c;
    }

    private void ajustar(double vida, double dano) {
        divisor = Math.max(1, vida / LIMITE);
        forca = dano;
        getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(Math.min(LIMITE, vida));
        getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(dano);
        getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(lacaio ? 0.3 : 0.36);
        getAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64);
        getAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(lacaio ? 0 : 0.35);
        barra.setVisible(!lacaio);
    }

    public UUID dono() { return dono; }
    /** Trilha da saga a que pertence (ver SagaServidor.TRILHAS). */
    private int trilha;
    public void daTrilha(int t) { trilha = t; }
    public int trilha() { return trilha; }
    boolean da(PlayerEntity p, int t) { return !torneio && trilha == t && p.getUniqueID().equals(dono); }
    public boolean lacaio() { return lacaio; }
    /** Quanto dividir o dano recebido (vidas acima do limite do jogo). */
    public float divisor() { return (float) divisor; }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new Avanco());
        goalSelector.addGoal(3, new AtaqueKi());
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.25, true));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    private LivingEntity alvo() { return getAttackTarget() != null && getAttackTarget().isAlive() ? getAttackTarget() : null; }

    @Override
    public void livingTick() {
        super.livingTick();
        if (world.isRemote) return;
        barra.setPercent(getHealth() / getMaxHealth());
        PlayerEntity p = dono == null ? null : world.getPlayerByUuid(dono);
        if (p == null || !p.isAlive() || p.getDistance(this) > 96) {
            // Dono morreu, saiu ou fugiu: some, e a saga chama de novo quando ele voltar.
            if (++semAlvo > 200) remove();
            return;
        }
        semAlvo = 0;
        if (alvo() == null && !p.isCreative() && !p.isSpectator()) setAttackTarget(p);
        if (ticksExisted % 60 == 0 && alvo() != null && alvo().getPosY() - getPosY() > 6) { // alvo voando
            if (getDistance(alvo()) < 40 && !lacaio) Movimento.aparecerAtras(this, alvo(), 1.5);
        }
        fallDistance = 0;
    }

    @Override
    public void onDeath(DamageSource fonte) {
        super.onDeath(fonte);
        if (!world.isRemote && dono != null && !torneio) SagaServidor.derrotou(this);
    }

    // ------------------------------------------------------------------ taticas

    /** Corre em disparada ou reaparece nas costas do alvo. */
    private class Avanco extends Goal {
        private int espera = 60;
        @Override public boolean shouldExecute() {
            if (lacaio || alvo() == null || --espera > 0) return false;
            double d = getDistance(alvo());
            return d > 4 && d < 30;
        }
        @Override public boolean shouldContinueExecuting() { return false; }
        @Override public void startExecuting() {
            espera = 50 + rand.nextInt(60);
            LivingEntity a = alvo();
            if (rand.nextInt(3) == 0 && Movimento.aparecerAtras(ChefeEntity.this, a, 1.6)) return;
            Vec3d d = a.getPositionVec().subtract(getPositionVec()).normalize();
            setMotion(d.scale(1.4).add(0, 0.25, 0));
            velocityChanged = true;
            ((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, getPosX(), getPosY() + 0.3, getPosZ(), 12, 0.3, 0.1, 0.3, 0.05);
        }
    }

    /** Para, junta ki e dispara na direcao do alvo. */
    private class AtaqueKi extends Goal {
        private int espera = 80, carga;
        private Tecnica tecnica = Tecnica.RAJADA;
        AtaqueKi() { setMutexFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean shouldExecute() {
            if (alvo() == null || --espera > 0 || getDistance(alvo()) > 40 || !canEntityBeSeen(alvo())) return false;
            boolean forte = !lacaio && rand.nextInt(3) == 0;
            tecnica = forte ? especial(getSkin()) : Tecnica.RAJADA;
            carga = forte ? 35 : 10;
            return true;
        }
        @Override public boolean shouldContinueExecuting() { return carga > 0 && alvo() != null; }
        @Override public void startExecuting() {
            getNavigator().clearPath();
            if (tecnica.somCarga() != null) world.playSound(null, getPosX(), getPosY(), getPosZ(), tecnica.somCarga(), getSoundCategory(), 1.5f, 1f);
        }
        @Override public void tick() {
            LivingEntity a = alvo();
            if (a == null) return;
            getLookController().setLookPositionWithEntity(a, 60, 60);
            int cor = tecnica.cor >= 0 ? tecnica.cor : 0xFF60FF;
            ((ServerWorld) world).spawnParticle(new RedstoneParticleData(((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 1.4f),
                    getPosX(), getPosY() + 1.3, getPosZ(), 4, 0.5, 0.5, 0.5, 0);
            if (--carga > 0) return;
            espera = lacaio ? 90 + rand.nextInt(80) : 50 + rand.nextInt(60);
            KiEntity k = ModEntidades.KI.get().create(world);
            if (k == null) return;
            Vec3d de = getPositionVec().add(0, getEyeHeight() - 0.3, 0), para = a.getPositionVec().add(0, a.getHeight() * 0.5, 0);
            Vec3d dir = para.subtract(de).normalize();
            k.preparar(ChefeEntity.this, tecnica, cor, forca * (tecnica == Tecnica.RAJADA ? 0.8 : 1.8), de.add(dir), dir);
            k.reduzirCratera(0.6);
            world.addEntity(k);
            world.playSound(null, getPosX(), getPosY(), getPosZ(), tecnica.somDisparo(), getSoundCategory(), 1.5f, 1f);
            swingArm(net.minecraft.util.Hand.MAIN_HAND);
        }
    }

    private static Tecnica especial(String s) {
        if (s.startsWith("freeza") || s.equals("kcold")) return Tecnica.RAIO_MORTE;
        if (s.startsWith("vegeta") || s.equals("nappa")) return Tecnica.GALICK;
        if (s.startsWith("cell") || s.startsWith("goku") || s.startsWith("roshi") || s.startsWith("yamcha")) return Tecnica.KAMEHAMEHA;
        if (s.startsWith("gohan") || s.startsWith("trunks")) return Tecnica.MASENKO;
        if (s.startsWith("piccolo")) return Tecnica.MAKANKO;
        if (s.startsWith("tien")) return Tecnica.KIKOHO;
        if (s.equals("krillin")) return Tecnica.KIENZAN;
        if (s.contains("buu")) return Tecnica.RAIO_DOCE;
        return Tecnica.DODONPA;
    }

    // ------------------------------------------------------------------ resto

    @Override public boolean canDespawn(double distancia) { return false; }
    @Override public void addTrackingPlayer(ServerPlayerEntity p) { super.addTrackingPlayer(p); barra.addPlayer(p); musica(p, true); }
    @Override public void removeTrackingPlayer(ServerPlayerEntity p) { super.removeTrackingPlayer(p); barra.removePlayer(p); musica(p, false); }

    private void musica(ServerPlayerEntity p, boolean liga) {
        if (lacaio || !p.getUniqueID().equals(dono)) return;
        com.jinryuu.dragonblockc.rede.Rede.CANAL.send(net.minecraftforge.fml.network.PacketDistributor.PLAYER.with(() -> p),
                new PacoteEfeito(PacoteEfeito.MUSICA, getEntityId(), liga ? 1 : 0, 0));
    }

    @Override
    public void setCustomName(@javax.annotation.Nullable net.minecraft.util.text.ITextComponent nome) {
        super.setCustomName(nome);
        if (barra != null) barra.setName(getDisplayName());
    }

    @Override
    public void writeAdditional(CompoundNBT n) {
        super.writeAdditional(n);
        n.putDouble("divisor", divisor); n.putDouble("forca", forca); n.putBoolean("lacaio", lacaio); n.putBoolean("torneio", torneio); n.putInt("trilha", trilha);
        if (dono != null) n.putString("dono", dono.toString());
    }

    @Override
    public void readAdditional(CompoundNBT n) {
        super.readAdditional(n);
        divisor = Math.max(1, n.getDouble("divisor")); forca = n.getDouble("forca"); lacaio = n.getBoolean("lacaio"); torneio = n.getBoolean("torneio"); trilha = n.getInt("trilha");
        barra.setVisible(!lacaio);
        if (n.contains("dono")) dono = UUID.fromString(n.getString("dono"));
    }
}
