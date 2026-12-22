package com.jinryuu.dragonblockc.treino;

import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModEntidades;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.UUID;

/** Boneco do modo de teste: fica parado, nao morre e mostra o dano de cada golpe. Some quando o teste acaba. */
public class BonecoEntity extends LutadorEntity {
    private UUID dono;

    public BonecoEntity(EntityType<? extends BonecoEntity> tipo, World mundo) { super(tipo, mundo); enablePersistence(); }

    static void colocar(ServerPlayerEntity p) {
        BonecoEntity b = ModEntidades.BONECO.get().create(p.world);
        if (b == null) return;
        b.dono = p.getUniqueID();
        b.setSkin("android_8");
        b.setCustomName(new TranslationTextComponent("dragonblockc.teste.boneco"));
        b.setCustomNameVisible(true);
        Vec3d v = p.getPositionVec().add(new Vec3d(p.getLookVec().x, 0, p.getLookVec().z).normalize().scale(6));
        b.setLocationAndAngles(v.x, v.y + 0.2, v.z, p.rotationYaw + 180, 0);
        b.rotationYawHead = b.renderYawOffset = b.rotationYaw;
        p.world.addEntity(b);
    }

    boolean de(PlayerEntity p) { return p.getUniqueID().equals(dono); }

    @Override protected void registerGoals() { }
    @Override public boolean processInteract(PlayerEntity j, net.minecraft.util.Hand mao) { return true; }
    @Override public void knockBack(net.minecraft.entity.Entity e, float f, double x, double z) { }

    @Override
    public void livingTick() {
        super.livingTick();
        if (world.isRemote || ticksExisted % 40 != 0) return;
        PlayerEntity p = dono == null ? null : world.getPlayerByUuid(dono);
        if (p == null || !Treino.testando(p) || getDistance(p) > 96) remove();
    }

    @Override public void writeAdditional(CompoundNBT n) { super.writeAdditional(n); if (dono != null) n.putString("dono", dono.toString()); }
    @Override public void readAdditional(CompoundNBT n) { super.readAdditional(n); if (n.contains("dono")) dono = UUID.fromString(n.getString("dono")); }
}
