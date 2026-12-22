package com.jinryuu.dragonblockc.mundo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.state.properties.SlabType;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Construcao original do DBC, guardada em data/dragonblockc/construcoes/*.dat (gzip: paleta, quantidade e x, y, z, indice de cada bloco).
 * E colocada chunk por chunk, conforme o mundo carrega: o Caminho da Serpente tem 3.758 blocos de comprimento.
 */
public class Obra {
    private static final Map<String, Obra> LIDAS = new HashMap<>();
    private final BlockState[] paleta;
    private final short[] x, y, z;
    private final byte[] cor;
    private int baixo = Integer.MAX_VALUE;

    private Obra(DataInputStream in) throws java.io.IOException {
        paleta = new BlockState[in.readUnsignedShort()];
        for (int i = 0; i < paleta.length; i++) paleta[i] = estado(in.readUTF());
        int n = in.readInt();
        x = new short[n]; y = new short[n]; z = new short[n]; cor = new byte[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.readShort(); y[i] = in.readShort(); z[i] = in.readShort(); cor[i] = in.readByte();
            if (paleta[cor[i] & 255].getBlock() != Blocks.AIR) baixo = Math.min(baixo, y[i]);
        }
    }

    public static synchronized Obra ler(String nome) {
        return LIDAS.computeIfAbsent(nome, n -> {
            try (DataInputStream in = new DataInputStream(new GZIPInputStream(Obra.class.getResourceAsStream("/data/dragonblockc/construcoes/" + n + ".dat")))) {
                return new Obra(in);
            } catch (Exception e) { throw new RuntimeException("Falha ao ler a construcao " + n, e); }
        });
    }

    /** "bloco" ou "bloco|detalhe" (top, x, z ou a direcao). Sem espaco de nomes = Minecraft. */
    private static BlockState estado(String s) {
        String[] q = s.split("\\|");
        Block b = ForgeRegistries.BLOCKS.getValue(q[0].contains(":") ? new ResourceLocation(q[0]) : new ResourceLocation("minecraft", q[0]));
        if (b == null) return Blocks.AIR.getDefaultState();
        BlockState e = b.getDefaultState();
        if (b instanceof LeavesBlock) return e.with(LeavesBlock.PERSISTENT, true);
        if (q.length < 2) return e;
        if (b instanceof SlabBlock) return e.with(SlabBlock.TYPE, SlabType.TOP);
        if (b instanceof RotatedPillarBlock) return e.with(RotatedPillarBlock.AXIS, q[1].equals("x") ? Direction.Axis.X : Direction.Axis.Z);
        Direction d = Direction.valueOf(q[1].toUpperCase(java.util.Locale.ROOT));
        if (b instanceof StairsBlock) return e.with(StairsBlock.FACING, d);
        if (b instanceof LadderBlock) return e.with(LadderBlock.FACING, d);
        if (b instanceof net.minecraft.block.HorizontalBlock) return e.with(net.minecraft.block.HorizontalBlock.HORIZONTAL_FACING, d);
        return e;
    }

    /** Blocos de cada chunk quando a construcao fica em 'o'. */
    public Map<Long, List<Integer>> porChunk(BlockPos o) {
        Map<Long, List<Integer>> m = new HashMap<>();
        for (int i = 0; i < x.length; i++) {
            m.computeIfAbsent(ChunkPos.asLong((o.getX() + x[i]) >> 4, (o.getZ() + z[i]) >> 4), k -> new ArrayList<>()).add(i);
        }
        return m;
    }

    /** alicerce: estende o piso para baixo ate achar chao. limpar: tira morros e arvores de cima do terreno. */
    public void colocar(World mundo, BlockPos o, List<Integer> quais, boolean alicerce, boolean limpar) {
        if (limpar) for (int i : quais) {
            if (y[i] != baixo) continue;
            for (int n = 1; n <= 12; n++) {
                BlockPos p = o.add(x[i], y[i] + n, z[i]);
                if (!mundo.isAirBlock(p)) mundo.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
            }
        }
        for (int i : quais) {
            BlockPos p = o.add(x[i], y[i], z[i]);
            if (p.getY() < 1 || p.getY() > 255) continue;
            BlockState e = paleta[cor[i] & 255];
            mundo.setBlockState(p, e, 2);
            if (!alicerce || y[i] != baixo || e.getBlock() == Blocks.AIR) continue;
            for (int n = 1; n < 40 && p.getY() - n > 0; n++) {
                BlockPos q = p.down(n);
                if (mundo.getBlockState(q).getMaterial().blocksMovement()) break;
                mundo.setBlockState(q, e.getBlock() == Blocks.GRASS_BLOCK ? Blocks.DIRT.getDefaultState() : e, 2);
            }
        }
    }
}
