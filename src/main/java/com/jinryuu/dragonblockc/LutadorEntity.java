package com.jinryuu.dragonblockc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** NPC lutador generico: a skin (id em npcs.json) define a aparencia. Neutro: revida quando atacado. */
public class LutadorEntity extends CreatureEntity {
    private static final DataParameter<String> SKIN = EntityDataManager.createKey(LutadorEntity.class, DataSerializers.STRING);

    public LutadorEntity(EntityType<? extends LutadorEntity> tipo, World mundo) {
        super(tipo, mundo);
    }

    @Override
    protected void registerData() {
        super.registerData();
        dataManager.register(SKIN, "goku");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0f));
        goalSelector.addGoal(7, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void registerAttributes() {
        super.registerAttributes();
        getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0);
        getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28);
        getAttributes().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0);
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        return alvo.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getValue());
    }

    public String getSkin() { return dataManager.get(SKIN); }
    public void setSkin(String skin) { dataManager.set(SKIN, skin); }

    @Override
    public void writeAdditional(CompoundNBT nbt) {
        super.writeAdditional(nbt);
        nbt.putString("skin", getSkin());
    }

    @Override
    public void readAdditional(CompoundNBT nbt) {
        super.readAdditional(nbt);
        if (nbt.contains("skin")) setSkin(nbt.getString("skin"));
    }

    @Override
    public IPacket<?> createSpawnPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
