package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Map;
import java.util.TreeMap;

/**
 * Esfera do Dragao com 1 a 7 estrelas. Registra a posicao para o Radar.
 * Clique direito com as 7 do mesmo tipo por perto invoca o dragao.
 */
public class EsferaBlock extends Block {
    public static final IntegerProperty ESTRELAS = IntegerProperty.create("stars", 1, 7);
    /** Distancia maxima (em cada eixo) entre a esfera clicada e as outras. */
    private static final int ALCANCE = 4;
    private static final String SUFIXO_PEDRA = "_stone";
    private final String tipo;

    public EsferaBlock(String tipo, Properties props) {
        super(props);
        this.tipo = tipo;
        setDefaultState(getStateContainer().getBaseState().with(ESTRELAS, 1));
    }

    public boolean ehPedra() { return tipo.endsWith(SUFIXO_PEDRA); }
    public boolean ehNamek() { return tipo.startsWith("namek"); }
    /** Nome do bloco da esfera brilhante correspondente. */
    public String tipoVivo() { return ehPedra() ? tipo.substring(0, tipo.length() - SUFIXO_PEDRA.length()) : tipo; }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ESTRELAS);
    }

    @Override
    public ActionResultType onBlockActivated(BlockState estado, World mundo, BlockPos pos, PlayerEntity jogador, Hand mao, BlockRayTraceResult hit) {
        if (mao != Hand.MAIN_HAND || !jogador.getHeldItem(mao).isEmpty()) return ActionResultType.PASS;
        if (!(mundo instanceof ServerWorld) || !(jogador instanceof ServerPlayerEntity)) return ActionResultType.SUCCESS;
        if (ehPedra()) {
            jogador.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.esfera.pedra"), true);
            return ActionResultType.SUCCESS;
        }
        Map<Integer, BlockPos> achadas = new TreeMap<>();
        for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-ALCANCE, -ALCANCE, -ALCANCE), pos.add(ALCANCE, ALCANCE, ALCANCE))) {
            BlockState s = mundo.getBlockState(p);
            if (s.getBlock() == this) achadas.putIfAbsent(s.get(ESTRELAS), p.toImmutable());
        }
        if (achadas.size() < 7) {
            StringBuilder faltam = new StringBuilder();
            for (int n = 1; n <= 7; n++) if (!achadas.containsKey(n)) faltam.append(' ').append(n).append('★');
            jogador.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.esfera.faltam", faltam.toString()), true);
            return ActionResultType.SUCCESS;
        }
        DragaoEntity.invocar((ServerWorld) mundo, (ServerPlayerEntity) jogador, achadas.values(), ehNamek());
        return ActionResultType.SUCCESS;
    }

    @Override
    public void onBlockAdded(BlockState state, World mundo, BlockPos pos, BlockState antigo, boolean movendo) {
        super.onBlockAdded(state, mundo, pos, antigo, movendo);
        if (mundo instanceof ServerWorld) {
            BolasDragaoDados dados = BolasDragaoDados.obter((ServerWorld) mundo);
            if (ehPedra()) dados.registrarPedra(pos, state.get(ESTRELAS), mundo.getGameTime() + EsferasMundo.TICKS_PEDRA);
            else dados.registrar(pos, state.get(ESTRELAS));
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
