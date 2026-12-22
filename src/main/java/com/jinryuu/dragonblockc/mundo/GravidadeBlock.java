package com.jinryuu.dragonblockc.mundo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** Aparelho de gravidade (ate 1000 G). O clique abre a tela do original, com o combustivel e a gravidade escolhida. */
public class GravidadeBlock extends Block {
    public static final BooleanProperty LIGADO = BooleanProperty.create("ligado");

    public GravidadeBlock(Properties p) {
        super(p);
        setDefaultState(getStateContainer().getBaseState().with(LIGADO, false));
    }

    @Override protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) { b.add(LIGADO); }
    @Override public int getLightValue(BlockState s, IBlockReader m, BlockPos p) { return s.get(LIGADO) ? 8 : 0; }
    @Override public boolean hasTileEntity(BlockState s) { return true; }
    @Override public TileEntity createTileEntity(BlockState s, IBlockReader m) { return new GravidadeTile(); }

    @Override
    public ActionResultType onBlockActivated(BlockState s, World m, BlockPos p, PlayerEntity j, Hand mao, BlockRayTraceResult r) {
        TileEntity t = m.getTileEntity(p);
        if (j instanceof ServerPlayerEntity && t instanceof GravidadeTile) NetworkHooks.openGui((ServerPlayerEntity) j, (GravidadeTile) t, p);
        return ActionResultType.SUCCESS;
    }

    @Override
    public void onReplaced(BlockState s, World m, BlockPos p, BlockState novo, boolean movendo) {
        if (s.getBlock() != novo.getBlock()) {
            TileEntity t = m.getTileEntity(p);
            if (t instanceof GravidadeTile) InventoryHelper.dropInventoryItems(m, p, ((GravidadeTile) t).combustivel);
        }
        super.onReplaced(s, m, p, novo, movendo);
    }
}
