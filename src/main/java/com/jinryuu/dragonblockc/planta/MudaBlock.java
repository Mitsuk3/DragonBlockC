package com.jinryuu.dragonblockc.planta;

import com.jinryuu.dragonblockc.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Muda das arvores do mod. */
public class MudaBlock extends BushBlock implements IGrowable {
    private final Arvores arvore;

    public MudaBlock(Arvores a, Properties p) { super(p); arvore = a; }

    @Override
    protected boolean isValidGround(BlockState s, IBlockReader m, BlockPos p) {
        Block b = s.getBlock();
        return b == ModBlocks.NAMEK_GRASS.get() || b == ModBlocks.NAMEK_DIRT.get() || b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || super.isValidGround(s, m, p);
    }

    @Override public boolean canGrow(IBlockReader m, BlockPos p, BlockState s, boolean cliente) { return true; }
    @Override public boolean canUseBonemeal(World m, Random r, BlockPos p, BlockState s) { return r.nextInt(100) < 45; }

    @Override
    public void grow(ServerWorld m, Random r, BlockPos p, BlockState s) {
        m.setBlockState(p, Blocks.AIR.getDefaultState(), 4);
        if (!arvore.plantar(m, p, r)) m.setBlockState(p, s, 4);
    }

    @Override
    public void randomTick(BlockState s, ServerWorld m, BlockPos p, Random r) { if (m.getLight(p.up()) >= 9 && r.nextInt(9) == 0) grow(m, r, p, s); }
}
