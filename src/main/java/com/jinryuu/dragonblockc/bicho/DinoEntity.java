package com.jinryuu.dragonblockc.bicho;

import com.jinryuu.dragonblockc.DragonBlockC;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.EnumMap;
import java.util.Map;

/** Dinossauros e tigre dente-de-sabre do mod original. */
public class DinoEntity extends CreatureEntity {
    public enum Especie {
        //                      modelo       variantes largura altura vida dano  vel  ataca escala
        PAOZUSSAURO("paozussauro", "dino01", 1, 4.0f, 8.0f, 260, 16, 0.30, true, 0.65f),
        PARASSAURO("parassauro", "dino02", 4, 1.6f, 2.6f, 50, 5, 0.26, false, 1.0f),
        TRICERATOPE("triceratope", "dino03", 4, 2.6f, 3.0f, 110, 10, 0.24, false, 1.0f),
        DENTE_DE_SABRE("dente_de_sabre", "sabertooth", 1, 1.5f, 1.9f, 60, 8, 0.33, true, 1.0f);

        public final String id, modelo;
        final int variantes, vida, dano;
        public final float largura, altura, escala;
        final double velocidade;
        final boolean ataca;
        Especie(String id, String modelo, int variantes, float largura, float altura, int vida, int dano, double velocidade, boolean ataca, float escala) {
            this.id = id; this.modelo = modelo; this.variantes = variantes; this.largura = largura; this.altura = altura; this.vida = vida; this.dano = dano;
            this.velocidade = velocidade; this.ataca = ataca; this.escala = escala;
        }
    }

    public static final Map<Especie, RegistryObject<EntityType<DinoEntity>>> TIPOS = new EnumMap<>(Especie.class);
    private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(DinoEntity.class, DataSerializers.VARINT);
    private final Especie especie;

    public DinoEntity(EntityType<? extends DinoEntity> tipo, World mundo, Especie especie) {
        super(tipo, mundo);
        this.especie = especie;
        stepHeight = especie.altura > 4 ? 2.1f : 1.1f;
        getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(especie.vida);
        getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(especie.velocidade);
        getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(especie.dano);
        getAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(especie.altura > 4 ? 0.9 : 0.4);
        setHealth(getMaxHealth());
        if (!mundo.isRemote) {
            dataManager.set(VARIANTE, 1 + rand.nextInt(especie.variantes));
            // As metas dependem da especie, que ainda nao existia em registerGoals.
            if (especie.ataca) targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 40, true, false, a -> getDistance(a) < 14));
        }
    }

    public static void registrar() {
        for (Especie e : Especie.values()) {
            TIPOS.put(e, com.jinryuu.dragonblockc.ModEntidades.ENTIDADES.register(e.id, () -> EntityType.Builder
                    .<DinoEntity>create((t, m) -> new DinoEntity(t, m, e), EntityClassification.CREATURE)
                    .size(e.largura, e.altura).setTrackingRange(8).build(DragonBlockC.MODID + ":" + e.id)));
        }
    }

    public Especie especie() { return especie; }
    /** Nome da textura. */
    public String pele() { return especie.variantes == 1 ? especie.modelo : especie.modelo + "_" + Math.max(1, dataManager.get(VARIANTE)); }

    @Override
    protected void registerData() {
        super.registerData();
        dataManager.register(VARIANTE, 1);
    }

    @Override
    protected void registerAttributes() {
        super.registerAttributes();
        getAttributes().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 10.0f));
        goalSelector.addGoal(7, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        boolean ok = alvo.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getValue());
        if (ok) { alvo.setMotion(alvo.getMotion().add(getLookVec().x * 0.5, 0.25, getLookVec().z * 0.5)); alvo.velocityChanged = true; }
        return ok;
    }

    @Override protected SoundEvent getAmbientSound() { return especie == Especie.DENTE_DE_SABRE ? SoundEvents.ENTITY_POLAR_BEAR_WARNING : SoundEvents.ENTITY_RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource f) { return especie == Especie.DENTE_DE_SABRE ? SoundEvents.ENTITY_POLAR_BEAR_HURT : SoundEvents.ENTITY_RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return especie == Especie.DENTE_DE_SABRE ? SoundEvents.ENTITY_POLAR_BEAR_DEATH : SoundEvents.ENTITY_RAVAGER_DEATH; }
    @Override public int getTalkInterval() { return 240; }

    @Override
    public void writeAdditional(CompoundNBT n) {
        super.writeAdditional(n);
        n.putInt("variante", dataManager.get(VARIANTE));
    }

    @Override
    public void readAdditional(CompoundNBT n) {
        super.readAdditional(n);
        if (n.contains("variante")) dataManager.set(VARIANTE, n.getInt("variante"));
    }

    @Override public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
