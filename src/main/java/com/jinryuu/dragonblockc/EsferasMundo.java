package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Espalha as esferas pelo mundo e faz as de pedra voltarem ao normal depois de um tempo. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class EsferasMundo {
    /** Raio usado na criacao do mundo e depois de um desejo (o Radar alcanca 1000 blocos). */
    public static final int RAIO_PADRAO = 1000;
    /** Tempo que as esferas ficam como pedra depois de um desejo: 1 dia do jogo (20 min). */
    public static final long TICKS_PEDRA = 24000L;

    /** Espalha as 7 esferas do tipo dado. Devolve quantas foram colocadas. */
    public static int espalhar(ServerWorld mundo, BlockPos centro, int raio, String tipo) {
        Block bloco = ModEsferas.BLOCOS.get(tipo).get();
        Random r = mundo.rand;
        int colocadas = 0;
        for (int n = 1; n <= 7; n++) {
            for (int tentativa = 0; tentativa < 5; tentativa++) {
                int x = centro.getX() + r.nextInt(raio * 2 + 1) - raio;
                int z = centro.getZ() + r.nextInt(raio * 2 + 1) - raio;
                mundo.getChunk(x >> 4, z >> 4);
                int y = mundo.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y <= 0 || y > 250) continue;
                BlockPos pos = new BlockPos(x, y, z);
                if (mundo.getBlockState(pos).getBlock() instanceof EsferaBlock) continue;
                mundo.setBlockState(pos, bloco.getDefaultState().with(EsferaBlock.ESTRELAS, n));
                colocadas++;
                break;
            }
        }
        return colocadas;
    }

    public static int removerTodas(ServerWorld mundo) {
        BolasDragaoDados dados = BolasDragaoDados.obter(mundo);
        List<Long> posicoes = new ArrayList<>(dados.todas().keySet());
        for (long l : posicoes) {
            BlockPos pos = BlockPos.fromLong(l);
            if (mundo.getBlockState(pos).getBlock() instanceof EsferaBlock) mundo.removeBlock(pos, false);
            dados.remover(pos);
        }
        return posicoes.size();
    }

    /** Na primeira entrada no mundo, espalha as 7 Esferas da Terra em volta do ponto de origem. */
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerWorld mundo = ((ServerPlayerEntity) e.getPlayer()).getServerWorld();
        if (mundo.getDimension().getType() != DimensionType.OVERWORLD) return;
        garantir(mundo, "dragon_ball", (ServerPlayerEntity) e.getPlayer());
    }

    /** Espalha as esferas do planeta se ele ainda nunca teve nenhuma. */
    public static void garantir(ServerWorld mundo, String tipo, ServerPlayerEntity jogador) {
        BolasDragaoDados dados = BolasDragaoDados.obter(mundo);
        if (dados.jaGeradas()) return;
        dados.marcarGeradas();
        boolean terra = mundo.getDimension().getType() == DimensionType.OVERWORLD;
        BlockPos centro = terra ? mundo.getSpawnPoint() : new BlockPos(jogador.getPosX(), 0, jogador.getPosZ());
        espalhar(mundo, centro, RAIO_PADRAO, tipo);
        jogador.sendMessage(new StringTextComponent("As 7 Esferas do Dragão deste planeta foram espalhadas. Use o Radar do Dragão!"));
    }

    /** A cada 5 s, desperta no maximo uma esfera de pedra cujo tempo acabou. */
    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.world instanceof ServerWorld)) return;
        ServerWorld mundo = (ServerWorld) e.world;
        long agora = mundo.getGameTime();
        if (agora % 100 != 0) return;
        BolasDragaoDados dados = BolasDragaoDados.obter(mundo);
        BlockPos pos = dados.proximaADespertar(agora);
        if (pos == null) return;
        BlockState estado = mundo.getBlockState(pos);
        if (estado.getBlock() instanceof EsferaBlock && ((EsferaBlock) estado.getBlock()).ehPedra()) {
            Block viva = ModEsferas.BLOCOS.get(((EsferaBlock) estado.getBlock()).tipoVivo()).get();
            mundo.setBlockState(pos, viva.getDefaultState().with(EsferaBlock.ESTRELAS, estado.get(EsferaBlock.ESTRELAS)));
        } else {
            dados.remover(pos);
        }
    }
}
