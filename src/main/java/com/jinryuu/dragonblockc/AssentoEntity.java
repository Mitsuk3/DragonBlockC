package com.jinryuu.dragonblockc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** Ponto invisivel que segura quem senta no trono. Some quando a pessoa levanta. */
public class AssentoEntity extends Entity {
    public AssentoEntity(EntityType<? extends AssentoEntity> tipo, World m) { super(tipo, m); noClip = true; }

    @Override
    public void tick() {
        super.tick();
        if (!world.isRemote && (getPassengers().isEmpty() || !(world.getBlockState(getPosition()).getBlock() instanceof TronoBlock))) remove();
    }

    @Override protected void registerData() { }
    @Override protected void readAdditional(CompoundNBT n) { }
    @Override protected void writeAdditional(CompoundNBT n) { }
    @Override public double getMountedYOffset() { return 0.35; }
    @Override public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
