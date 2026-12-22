package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/** Trono namekuseijin do original: o modelo ocupa mais de um bloco, e clicar com a mao senta nele. */
public class TronoBlock extends HorizontalBlock {
    private static final VoxelShape CAIXA = Block.makeCuboidShape(0, 0, 0, 16, 13, 16);

    public TronoBlock(Properties p) { super(p); setDefaultState(getStateContainer().getBaseState().with(HORIZONTAL_FACING, net.minecraft.util.Direction.NORTH)); }

    @Override protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) { b.add(HORIZONTAL_FACING); }
    @Override public BlockState getStateForPlacement(BlockItemUseContext c) { return getDefaultState().with(HORIZONTAL_FACING, c.getPlacementHorizontalFacing().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, IBlockReader m, BlockPos p, ISelectionContext c) { return CAIXA; }
    @Override public BlockRenderType getRenderType(BlockState s) { return BlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean hasTileEntity(BlockState s) { return true; }
    @Override public TileEntity createTileEntity(BlockState s, IBlockReader m) { return new TronoTile(); }

    @Override
    public ActionResultType onBlockActivated(BlockState s, World m, BlockPos p, PlayerEntity j, Hand mao, BlockRayTraceResult r) {
        if (j.isSneaking() || j.isPassenger()) return ActionResultType.PASS;
        if (m.isRemote) return ActionResultType.SUCCESS;
        if (!m.getEntitiesWithinAABB(AssentoEntity.class, new net.minecraft.util.math.AxisAlignedBB(p)).isEmpty()) return ActionResultType.SUCCESS;
        AssentoEntity a = ModEntidades.ASSENTO.get().create(m);
        if (a == null) return ActionResultType.PASS;
        a.setLocationAndAngles(p.getX() + 0.5, p.getY() + 0.35, p.getZ() + 0.5, s.get(HORIZONTAL_FACING).getHorizontalAngle(), 0);
        m.addEntity(a);
        j.rotationYaw = a.rotationYaw;
        j.startRiding(a, true);
        return ActionResultType.SUCCESS;
    }
}
