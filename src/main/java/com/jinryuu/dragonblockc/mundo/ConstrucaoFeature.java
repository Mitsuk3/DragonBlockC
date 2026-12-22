package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ModItems;
import com.mojang.datafixers.Dynamic;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;
import java.util.function.Function;

/** Construcoes de Namekusei: aldeia (tres casas redondas), casa do Patriarca no alto de um pilar e nave do Freeza. Cabem em 3x3 chunks. */
public class ConstrucaoFeature extends Feature<NoFeatureConfig> {
    public enum Tipo {
        ALDEIA(60), PATRIARCA(180), NAVE(220);
        /** Uma tentativa a cada tantos chunks. */
        final int raridade;
        Tipo(int r) { raridade = r; }
    }

    private static final String[] NAMEKS = {"namek01", "namek02", "namek03", "namek04"}, SOLDADOS = {"soldier1", "soldier2", "soldier3"};
    private final Tipo tipo;

    public ConstrucaoFeature(Tipo tipo, Function<Dynamic<?>, ? extends NoFeatureConfig> cfg) { super(cfg); this.tipo = tipo; }

    @Override
    public boolean place(IWorld m, ChunkGenerator<? extends GenerationSettings> gerador, Random r, BlockPos pos, NoFeatureConfig cfg) {
        if (r.nextInt(tipo.raridade) != 0) return false;
        BlockPos c = chao(m, (pos.getX() & ~15) + 8, (pos.getZ() & ~15) + 8); // centro do chunk: nunca passa dos vizinhos
        if (c == null) return false;
        switch (tipo) {
            case ALDEIA: return aldeia(m, r, c);
            case PATRIARCA: return patriarca(m, c);
            default: return nave(m, r, c);
        }
    }

    /** Primeiro bloco livre sobre a grama, ou null se for agua ou outro terreno. */
    private static BlockPos chao(IWorld m, int x, int z) {
        BlockPos p = new BlockPos(x, m.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z), z);
        return p.getY() > 60 && p.getY() < 200 && m.getBlockState(p.down()).getBlock() == ModBlocks.NAMEK_GRASS.get() ? p : null;
    }

    private static void por(IWorld m, BlockPos p, BlockState s) { m.setBlockState(p, s, 2); }

    /** Casa em forma de cupula, porta para o sul. 'c' e o centro do piso. */
    private static void cupula(IWorld m, BlockPos c, int raio, BlockState parede, BlockState vidro) {
        for (int x = -raio; x <= raio; x++) for (int z = -raio; z <= raio; z++) {
            if (x * x + z * z > raio * raio + 1) continue;
            por(m, c.add(x, -1, z), Blocks.WHITE_TERRACOTTA.getDefaultState());
            for (int y = 2; y < 9 && m.getBlockState(c.add(x, -y, z)).getMaterial().isReplaceable(); y++) por(m, c.add(x, -y, z), ModBlocks.NAMEK_DIRT.get().getDefaultState());
            for (int y = 0; y <= raio; y++) {
                int d = x * x + y * y + z * z;
                if (d > raio * raio + 1) continue;
                boolean casca = d > (raio - 1) * (raio - 1) + 1;
                boolean janela = casca && y == 2 && (x == 0 || z == 0);
                boolean porta = z > 0 && x == 0 && y < 2;
                por(m, c.add(x, y, z), !casca || porta ? Blocks.AIR.getDefaultState() : janela ? vidro : parede);
            }
        }
        por(m, c.up(raio), Blocks.GLOWSTONE.getDefaultState());
    }

    private static void morador(IWorld m, BlockPos p, String skin, boolean inimigo) {
        LutadorEntity e = ModEntidades.LUTADOR.get().create(m.getWorld());
        if (e == null) return;
        e.vestir(skin);
        e.comoMorador();
        if (inimigo) e.comoInimigo();
        e.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, m.getRandom().nextFloat() * 360, 0);
        m.addEntity(e);
    }

    private static void bau(IWorld m, BlockPos p, ItemStack... itens) {
        por(m, p, Blocks.CHEST.getDefaultState());
        TileEntity t = m.getTileEntity(p);
        if (t instanceof IInventory) for (int i = 0; i < itens.length; i++) ((IInventory) t).setInventorySlotContents(i * 4 + 3, itens[i]);
    }

    private static boolean aldeia(IWorld m, Random r, BlockPos c) {
        int[][] onde = {{-8, -6}, {8, -5}, {0, 9}};
        int casas = 0;
        for (int[] d : onde) {
            BlockPos p = chao(m, c.getX() + d[0], c.getZ() + d[1]);
            if (p == null) continue;
            int raio = 4 + r.nextInt(2);
            cupula(m, p, raio, Blocks.WHITE_CONCRETE.getDefaultState(), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
            morador(m, p, NAMEKS[r.nextInt(NAMEKS.length)], false);
            if (casas++ == 0) bau(m, p.add(-2, 0, 0), new ItemStack(ModItems.SENZU.get(), 1 + r.nextInt(2)), new ItemStack(ModItems.WARENAI_CRYSTAL.get(), 2 + r.nextInt(4)));
        }
        if (casas > 0) morador(m, c, NAMEKS[r.nextInt(NAMEKS.length)], false);
        return casas > 0;
    }

    private static boolean patriarca(IWorld m, BlockPos c) {
        int alto = 14;
        for (int y = -4; y < alto; y++) {
            int raio = y > alto - 3 ? 6 : 3 + (y < 2 ? 1 : 0);
            for (int x = -raio; x <= raio; x++) for (int z = -raio; z <= raio; z++) {
                if (x * x + z * z <= raio * raio) por(m, c.add(x, y, z), y == alto - 1 ? ModBlocks.NAMEK_GRASS.get().getDefaultState() : Blocks.STONE.getDefaultState());
            }
        }
        // Escada do lado norte, por um vao na borda da plataforma.
        for (int y = 0; y < alto; y++) {
            por(m, c.add(0, y, -4), Blocks.STONE.getDefaultState());
            por(m, c.add(0, y, -5), Blocks.LADDER.getDefaultState());
        }
        BlockPos casa = c.up(alto);
        cupula(m, casa, 4, Blocks.WHITE_CONCRETE.getDefaultState(), Blocks.LIME_STAINED_GLASS.getDefaultState());
        morador(m, casa.north(), "guru", false);
        morador(m, casa.south(5), NAMEKS[0], false);
        return true;
    }

    private static boolean nave(IWorld m, Random r, BlockPos c) {
        BlockState casco = Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), faixa = Blocks.PURPLE_CONCRETE.getDefaultState();
        BlockPos p = c.up(6);
        int raio = 11;
        for (int x = -raio; x <= raio; x++) for (int z = -raio; z <= raio; z++) for (int y = -2; y <= 5; y++) {
            double borda = (x * x + z * z) / (double) (raio * raio) + y * y / (y < 0 ? 6.0 : 27.0);
            if (borda > 1) continue;
            double dentro = (x * x + z * z) / (double) ((raio - 1.4) * (raio - 1.4)) + y * y / 18.0;
            boolean oco = y >= 0 && dentro < 0.95;
            por(m, p.add(x, y, z), oco ? Blocks.AIR.getDefaultState() : y >= 3 ? Blocks.PURPLE_STAINED_GLASS.getDefaultState() : y == 0 ? faixa : casco);
        }
        for (int[] d : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) { // pernas
            for (int y = -3; y > -14; y--) {
                BlockPos q = p.add(d[0], y, d[1]);
                if (y < -4 && !m.getBlockState(q).getMaterial().isReplaceable()) break;
                por(m, q, Blocks.GRAY_CONCRETE.getDefaultState());
            }
        }
        for (int y = -6; y < 0; y++) { // subida pelo centro
            por(m, p.add(0, y, 0), casco);
            por(m, p.add(0, y, -1), Blocks.LADDER.getDefaultState());
        }
        for (int[] d : new int[][]{{-4, 0}, {4, 0}, {0, 5}}) por(m, p.add(d[0], -1, d[1]), Blocks.SEA_LANTERN.getDefaultState());
        bau(m, p.add(0, 0, 7), new ItemStack(ModItems.ALIEN_CHIP_1.get(), 2 + r.nextInt(3)), new ItemStack(ModItems.SENZU.get(), 2), new ItemStack(ModItems.KATCHIN_SHARD.get(), 1));
        for (int i = 0; i < 4; i++) morador(m, p.add(-4 + i * 2, 0, 3), SOLDADOS[r.nextInt(3)], true);
        for (int i = 0; i < 3; i++) morador(m, c.add(-3 + i * 3, 0, 4), SOLDADOS[r.nextInt(3)], true);
        return true;
    }
}
