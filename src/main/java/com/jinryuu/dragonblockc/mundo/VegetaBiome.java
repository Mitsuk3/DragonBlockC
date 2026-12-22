package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModEntidades;
import net.minecraft.entity.EntityClassification;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.placement.FrequencyConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Superficie, alturas, temperatura e agua vermelha do original (x3BiomeGenVegata). */
public class VegetaBiome extends Biome {
    public VegetaBiome() {
        super(new Biome.Builder()
                .surfaceBuilder(SurfaceBuilder.DEFAULT, new SurfaceBuilderConfig(ModBlocks.NAMEK_DIRT.get().getDefaultState(),
                        ModBlocks.ALIEN_STONE.get().getDefaultState(), ModBlocks.ALIEN_STONE.get().getDefaultState()))
                .precipitation(Biome.RainType.NONE).category(Biome.Category.NONE)
                .depth(0.05f).scale(0.45f).temperature(0.8f).downfall(0.0f)
                .waterColor(0xFF0000).waterFogColor(0x600808).parent(null));
    }

    void configurar() {
        DefaultBiomeFeatures.addCarvers(this);
        DefaultBiomeFeatures.addOres(this);
        addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, ModNamek.construcao(ConstrucaoFeature.Tipo.BASE_SAIYAJIN).withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
                .withPlacement(Placement.COUNT_HEIGHTMAP.configure(new FrequencyConfig(1))));
        addSpawn(EntityClassification.CREATURE, new SpawnListEntry(ModEntidades.LUTADOR.get(), 10, 1, 3));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int getSkyColor() { return 0xFF6666; }
}
