package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModSons;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/** Aparelho de gravidade (ate 1000 G, como no original): clique aumenta, agachado diminui. Vale a 8 blocos em volta. */
public class GravidadeBlock extends Block {
    public static final int[] FORCAS = {0, 5, 10, 20, 50, 100, 150, 300, 500, 1000};
    public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, FORCAS.length - 1);

    public GravidadeBlock(Properties p) {
        super(p);
        setDefaultState(getStateContainer().getBaseState().with(NIVEL, 0));
    }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) { b.add(NIVEL); }

    @Override
    public int getLightValue(BlockState s, IBlockReader m, BlockPos p) { return s.get(NIVEL) == 0 ? 0 : 8; }

    @Override
    public ActionResultType onBlockActivated(BlockState s, World m, BlockPos p, PlayerEntity j, Hand mao, BlockRayTraceResult r) {
        if (mao != Hand.MAIN_HAND) return ActionResultType.PASS;
        if (m.isRemote) return ActionResultType.SUCCESS;
        int n = Math.floorMod(s.get(NIVEL) + (j.isSneaking() ? -1 : 1), FORCAS.length);
        m.setBlockState(p, s.with(NIVEL, n), 3);
        ModSons.tocar(j, ModSons.MOV_MIRA.get(), 0.8f);
        j.sendStatusMessage(FORCAS[n] == 0 ? new TranslationTextComponent("dragonblockc.gravidade.desligada") : new TranslationTextComponent("dragonblockc.gravidade.aparelho", FORCAS[n]), true);
        return ActionResultType.SUCCESS;
    }
}
