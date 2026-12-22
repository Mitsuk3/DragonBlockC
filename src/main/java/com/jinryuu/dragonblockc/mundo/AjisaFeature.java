package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModBlocks;
import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;
import java.util.function.Function;

/** Arvore Ajisa: tronco de 6 blocos e copa 3x3x3, como em WorldGenNamekTrees. */
public class AjisaFeature extends Feature<NoFeatureConfig> {
    private static final int TRONCO = 6;

    public AjisaFeature(Function<Dynamic<?>, ? extends NoFeatureConfig> cfg) { super(cfg); }

    @Override
    public boolean place(IWorld mundo, ChunkGenerator<? extends GenerationSettings> gerador, Random r, BlockPos pos, NoFeatureConfig cfg) {
        Block chao = mundo.getBlockState(pos.down()).getBlock();
        if (chao != ModBlocks.NAMEK_GRASS.get() && chao != ModBlocks.NAMEK_DIRT.get()) return false;
        if (pos.getY() + TRONCO + 3 > 250) return false;
        for (int y = 0; y < TRONCO + 3; y++) if (!mundo.isAirBlock(pos.up(y))) return false;
        BlockState folhas = ModBlocks.NAMEK_LEAVES.get().getDefaultState().with(LeavesBlock.PERSISTENT, true);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = TRONCO; y < TRONCO + 3; y++) {
                    BlockPos p = pos.add(x, y, z);
                    if (mundo.isAirBlock(p)) mundo.setBlockState(p, folhas, 2);
                }
            }
        }
        for (int y = 0; y < TRONCO; y++) mundo.setBlockState(pos.up(y), ModBlocks.NAMEK_LOG.get().getDefaultState(), 2);
        return true;
    }
}
