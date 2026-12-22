package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.saga.ChefeEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntidades {
    public static final DeferredRegister<EntityType<?>> ENTIDADES = new DeferredRegister<>(ForgeRegistries.ENTITIES, DragonBlockC.MODID);

    public static final RegistryObject<EntityType<LutadorEntity>> LUTADOR = ENTIDADES.register("lutador",
            () -> EntityType.Builder.<LutadorEntity>create(LutadorEntity::new, EntityClassification.CREATURE)
                    .size(0.6f, 1.95f).build(DragonBlockC.MODID + ":lutador"));

    public static final RegistryObject<EntityType<ChefeEntity>> CHEFE = ENTIDADES.register("chefe",
            () -> EntityType.Builder.<ChefeEntity>create(ChefeEntity::new, EntityClassification.MISC)
                    .size(0.7f, 1.95f).immuneToFire().setTrackingRange(8).setUpdateInterval(2).setShouldReceiveVelocityUpdates(true)
                    .build(DragonBlockC.MODID + ":chefe"));

    public static final RegistryObject<EntityType<com.jinryuu.dragonblockc.treino.BonecoEntity>> BONECO = ENTIDADES.register("boneco",
            () -> EntityType.Builder.<com.jinryuu.dragonblockc.treino.BonecoEntity>create(com.jinryuu.dragonblockc.treino.BonecoEntity::new, EntityClassification.MISC)
                    .size(0.8f, 2.2f).immuneToFire().setTrackingRange(8).build(DragonBlockC.MODID + ":boneco"));
    public static final RegistryObject<EntityType<AssentoEntity>> ASSENTO = ENTIDADES.register("assento",
            () -> EntityType.Builder.<AssentoEntity>create(AssentoEntity::new, EntityClassification.MISC)
                    .size(0.1f, 0.1f).immuneToFire().setTrackingRange(6).setUpdateInterval(20).setShouldReceiveVelocityUpdates(false).build(DragonBlockC.MODID + ":assento"));
    public static final RegistryObject<EntityType<DragaoEntity>> DRAGAO = ENTIDADES.register("dragao",
            () -> EntityType.Builder.<DragaoEntity>create(DragaoEntity::new, EntityClassification.MISC)
                    .size(4.0f, 20.0f).immuneToFire().setTrackingRange(16).setUpdateInterval(3)
                    .build(DragonBlockC.MODID + ":dragao"));

    public static final RegistryObject<EntityType<NuvemEntity>> NUVEM = ENTIDADES.register("nuvem",
            () -> EntityType.Builder.<NuvemEntity>create(NuvemEntity::new, EntityClassification.MISC)
                    .size(1.6f, 0.9f).immuneToFire().setTrackingRange(10).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false)
                    .build(DragonBlockC.MODID + ":nuvem"));

    public static final RegistryObject<EntityType<KiEntity>> KI = ENTIDADES.register("ki",
            () -> EntityType.Builder.<KiEntity>create(KiEntity::new, EntityClassification.MISC)
                    .size(0.5f, 0.5f).immuneToFire().setTrackingRange(10).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true)
                    .build(DragonBlockC.MODID + ":ki"));
}
