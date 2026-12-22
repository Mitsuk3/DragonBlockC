package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.bicho.DinoEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.MobEntity;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

/** Onde nascem os dinossauros. */
public class GeracaoBichos {
    public static void registrar() {
        for (DinoEntity.Especie e : DinoEntity.Especie.values()) {
            EntitySpawnPlacementRegistry.<DinoEntity>register(DinoEntity.TIPOS.get(e).get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canSpawnOn);
        }
        for (Biome b : ForgeRegistries.BIOMES) {
            if (b.getCategory() == Biome.Category.FOREST || b.getCategory() == Biome.Category.PLAINS || b.getCategory() == Biome.Category.JUNGLE) {
                b.addFeature(net.minecraft.world.gen.GenerationStage.Decoration.VEGETAL_DECORATION, com.jinryuu.dragonblockc.mundo.ModNamek.ARVORES.get()
                        .withConfiguration(net.minecraft.world.gen.feature.IFeatureConfig.NO_FEATURE_CONFIG)
                        .withPlacement(net.minecraft.world.gen.placement.Placement.COUNT_HEIGHTMAP.configure(new net.minecraft.world.gen.placement.FrequencyConfig(1))));
            }
            switch (b.getCategory()) {
                case PLAINS: nasce(b, DinoEntity.Especie.PARASSAURO, 4, 2, 4); nasce(b, DinoEntity.Especie.TRICERATOPE, 3, 1, 3); break;
                case SAVANNA: nasce(b, DinoEntity.Especie.TRICERATOPE, 5, 1, 3); nasce(b, DinoEntity.Especie.DENTE_DE_SABRE, 4, 1, 2); nasce(b, DinoEntity.Especie.PAOZUSSAURO, 1, 1, 1); break;
                case JUNGLE: nasce(b, DinoEntity.Especie.PAOZUSSAURO, 3, 1, 1); nasce(b, DinoEntity.Especie.PARASSAURO, 6, 2, 4); break;
                case EXTREME_HILLS: nasce(b, DinoEntity.Especie.PAOZUSSAURO, 1, 1, 1); nasce(b, DinoEntity.Especie.DENTE_DE_SABRE, 4, 1, 2); break;
                case TAIGA: nasce(b, DinoEntity.Especie.DENTE_DE_SABRE, 4, 1, 2); break;
                default: break;
            }
        }
    }

    private static void nasce(Biome b, DinoEntity.Especie e, int peso, int min, int max) {
        b.getSpawns(EntityClassification.CREATURE).add(new Biome.SpawnListEntry(DinoEntity.TIPOS.get(e).get(), peso, min, max));
    }
}
