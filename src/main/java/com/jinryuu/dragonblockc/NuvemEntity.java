package com.jinryuu.dragonblockc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/**
 * Nuvem Voadora (e a Nuvem Negra). Voa para onde o piloto olha enquanto ele anda para frente/tras.
 * O movimento e calculado no servidor; o cliente so interpola, entao nao depende de "allow-flight".
 */
public class NuvemEntity extends Entity {
    private static final DataParameter<Boolean> NEGRA = EntityDataManager.createKey(NuvemEntity.class, DataSerializers.BOOLEAN);
    private int passos;
    private double alvoX, alvoY, alvoZ;
    private float alvoYaw;

    public NuvemEntity(EntityType<? extends NuvemEntity> tipo, World mundo) {
        super(tipo, mundo);
        setNoGravity(true);
    }

    public boolean ehNegra() { return dataManager.get(NEGRA); }
    public void setNegra(boolean v) { dataManager.set(NEGRA, v); }

    @Override protected void registerData() { dataManager.register(NEGRA, false); }
    @Override protected void readAdditional(CompoundNBT nbt) { setNegra(nbt.getBoolean("negra")); }
    @Override protected void writeAdditional(CompoundNBT nbt) { nbt.putBoolean("negra", ehNegra()); }
    @Override public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }

    @Override public boolean canBeCollidedWith() { return isAlive(); }
    @Override protected boolean canTriggerWalking() { return false; }
    @Override public double getMountedYOffset() { return 0.55; }

    @Override
    public boolean processInitialInteract(PlayerEntity jogador, Hand mao) {
        if (jogador.isSneaking() || isBeingRidden()) return false;
        if (!world.isRemote) jogador.startRiding(this);
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource fonte, float dano) {
        if (world.isRemote || !isAlive() || isBeingRidden()) return false;
        Entity quem = fonte.getTrueSource();
        if (!(quem instanceof PlayerEntity) && fonte != DamageSource.OUT_OF_WORLD) return false;
        if (quem instanceof PlayerEntity && !((PlayerEntity) quem).isCreative()) {
            entityDropItem(new ItemStack(ehNegra() ? ModItems.NUVEM_NEGRA.get() : ModItems.NUVEM_VOADORA.get()));
        }
        remove();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (world.isRemote) {
            if (passos > 0) {
                double f = 1.0 / passos;
                setPosition(getPosX() + (alvoX - getPosX()) * f, getPosY() + (alvoY - getPosY()) * f, getPosZ() + (alvoZ - getPosZ()) * f);
                rotationYaw += MathHelper.wrapDegrees(alvoYaw - rotationYaw) * (float) f;
                passos--;
            }
            return;
        }
        Vec3d desejado = Vec3d.ZERO;
        Entity piloto = getPassengers().isEmpty() ? null : getPassengers().get(0);
        if (piloto instanceof PlayerEntity) {
            PlayerEntity j = (PlayerEntity) piloto;
            double vel = ehNegra() ? 1.1 : 0.9;
            float rad = (float) Math.toRadians(j.rotationYaw);
            Vec3d lado = new Vec3d(MathHelper.cos(rad), 0, MathHelper.sin(rad));
            float frente = Math.signum(j.moveForward), lateral = Math.signum(j.moveStrafing);
            desejado = j.getLookVec().scale(frente * vel * (frente < 0 ? 0.4 : 1.0)).add(lado.scale(lateral * vel * 0.5));
            rotationYaw += MathHelper.wrapDegrees(j.rotationYaw - rotationYaw) * 0.4f;
            j.fallDistance = 0;
        }
        setMotion(getMotion().scale(0.8).add(desejado.scale(0.2)));
        move(MoverType.SELF, getMotion());
    }

    @Override
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int quantos, boolean teleporte) {
        alvoX = x; alvoY = y; alvoZ = z; alvoYaw = yaw; passos = 3;
    }
}
