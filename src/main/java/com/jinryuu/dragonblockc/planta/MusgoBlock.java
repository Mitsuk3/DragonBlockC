package com.jinryuu.dragonblockc.planta;

import com.jinryuu.dragonblockc.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Musgo medicinal: plantado cresce em quatro fases; o selvagem de Namekusei ja nasce crescido e aceita terra comum. */
public class MusgoBlock extends BushBlock implements IGrowable {
    public static final IntegerProperty FASE = IntegerProperty.create("fase", 0, 3);
    private final boolean selvagem;

    public MusgoBlock(boolean selvagem, Properties p) {
        super(p);
        this.selvagem = selvagem;
        setDefaultState(getStateContainer().getBaseState().with(FASE, selvagem ? 3 : 0));
    }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) { b.add(FASE); }

    @Override
    protected boolean isValidGround(BlockState s, IBlockReader m, BlockPos p) {
        Block b = s.getBlock();
        if (!selvagem) return b instanceof FarmlandBlock;
        return b == ModBlocks.NAMEK_GRASS.get() || b == ModBlocks.NAMEK_DIRT.get() || b == Blocks.GRASS_BLOCK || b == Blocks.DIRT;
    }

    @Override public boolean canGrow(IBlockReader m, BlockPos p, BlockState s, boolean cliente) { return s.get(FASE) < 3; }
    @Override public boolean canUseBonemeal(World m, Random r, BlockPos p, BlockState s) { return true; }
    @Override public void grow(ServerWorld m, Random r, BlockPos p, BlockState s) { m.setBlockState(p, s.with(FASE, Math.min(3, s.get(FASE) + 1)), 2); }

    @Override
    public void randomTick(BlockState s, ServerWorld m, BlockPos p, Random r) {
        if (s.get(FASE) < 3 && m.getLight(p) >= 9 && r.nextInt(6) == 0) grow(m, r, p, s);
    }
}
