package com.jinryuu.dragonblockc;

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
}
