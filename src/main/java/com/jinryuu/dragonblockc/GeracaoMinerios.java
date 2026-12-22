package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.placement.CountRangeConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.registries.ForgeRegistries;

/** Geracao provisoria de minerios no mundo normal (valores aproximados, nao os do mod original). */
public class GeracaoMinerios {
    public static void registrar() {
        for (Biome bioma : ForgeRegistries.BIOMES) {
            adicionar(bioma, ModBlocks.JJAY_ORE.get(), 8, 6, 0, 0, 64);
            adicionar(bioma, ModBlocks.DLOG_ORE.get(), 7, 5, 0, 0, 48);
            adicionar(bioma, ModBlocks.LEHNORI_ORE.get(), 6, 3, 0, 0, 32);
            adicionar(bioma, ModBlocks.DNOMAI_ORE.get(), 5, 2, 0, 0, 24);
            adicionar(bioma, ModBlocks.WARENAI_ORE.get(), 6, 4, 0, 0, 40);
        }
    }

    private static void adicionar(Biome bioma, Block bloco, int tamanho, int quantidade, int minimo, int offset, int maximo) {
        bioma.addFeature(GenerationStage.Decoration.UNDERGROUND_ORES,
                Feature.ORE.withConfiguration(new OreFeatureConfig(OreFeatureConfig.FillerBlockType.NATURAL_STONE, bloco.getDefaultState(), tamanho))
                        .withPlacement(Placement.COUNT_RANGE.configure(new CountRangeConfig(quantidade, minimo, offset, maximo))));
    }
}
