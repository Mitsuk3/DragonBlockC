package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** Esfera do Dragao com 1 a 7 estrelas. Registra a posicao para o Radar. */
public class EsferaBlock extends Block {
    public static final IntegerProperty ESTRELAS = IntegerProperty.create("stars", 1, 7);

    public EsferaBlock(Properties props) {
        super(props);
        setDefaultState(getStateContainer().getBaseState().with(ESTRELAS, 1));
    }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ESTRELAS);
    }

    @Override
    public void onBlockAdded(BlockState state, World mundo, BlockPos pos, BlockState antigo, boolean movendo) {
        super.onBlockAdded(state, mundo, pos, antigo, movendo);
        if (mundo instanceof ServerWorld) {
            BolasDragaoDados.obter((ServerWorld) mundo).registrar(pos, state.get(ESTRELAS));
        }
    }

    @Override
    public void onReplaced(BlockState state, World mundo, BlockPos pos, BlockState novo, boolean movendo) {
        if (state.getBlock() != novo.getBlock() && mundo instanceof ServerWorld) {
            BolasDragaoDados.obter((ServerWorld) mundo).remover(pos);
        }
        super.onReplaced(state, mundo, pos, novo, movendo);
    }
}
