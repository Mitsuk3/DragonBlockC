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

/** Aldeias de Namekusei (tres casas redondas) e postos saiyajins no planeta Vegeta. A casa do Patriarca e a nave do Freeza originais ficam em {@link Lugares}. */
public class ConstrucaoFeature extends Feature<NoFeatureConfig> {
    public enum Tipo {
        ALDEIA(60), BASE_SAIYAJIN(45);
        /** Uma tentativa a cada tantos chunks. */
        final int raridade;
        Tipo(int r) { raridade = r; }
    }

    private static final String[] NAMEKS = {"namek01", "namek02", "namek03", "namek04"};
    private final Tipo tipo;

    public ConstrucaoFeature(Tipo tipo, Function<Dynamic<?>, ? extends NoFeatureConfig> cfg) { super(cfg); this.tipo = tipo; }

    @Override
    public boolean place(IWorld m, ChunkGenerator<? extends GenerationSettings> gerador, Random r, BlockPos pos, NoFeatureConfig cfg) {
        if (r.nextInt(tipo.raridade) != 0) return false;
        BlockPos c = chao(m, (pos.getX() & ~15) + 8, (pos.getZ() & ~15) + 8); // centro do chunk: nunca passa dos vizinhos
        if (c == null) return false;
        return tipo == Tipo.BASE_SAIYAJIN ? base(m, r, c) : aldeia(m, r, c);
    }

    /** Primeiro bloco livre sobre a grama, ou null se for agua ou outro terreno. */
    private static BlockPos chao(IWorld m, int x, int z) {
        BlockPos p = new BlockPos(x, m.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z), z);
        return p.getY() > 60 && p.getY() < 200 && m.getBlockState(p.down()).getBlock() == (ModMundos.ehVegeta(m) ? ModBlocks.NAMEK_DIRT : ModBlocks.NAMEK_GRASS).get() ? p : null;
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

    /** Posto saiyajin: tres cupulas cinzentas, uma cratera com a capsula de ataque e guerreiros. */
    private static boolean base(IWorld m, Random r, BlockPos c) {
        int[][] onde = {{-8, -6}, {8, -5}, {-1, 9}};
        int casas = 0;
        for (int[] d : onde) {
            BlockPos p = chao(m, c.getX() + d[0], c.getZ() + d[1]);
            if (p == null) continue;
            cupula(m, p, 4, casas == 0 ? Blocks.GRAY_CONCRETE.getDefaultState() : Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), Blocks.RED_STAINED_GLASS.getDefaultState());
            morador(m, p, r.nextBoolean() ? "saiyan01" : "saiyan02", r.nextInt(3) == 0);
            if (casas++ == 0) bau(m, p.add(-2, 0, 0), new ItemStack(ModItems.SAIBAIMAN_SEED.get(), 2 + r.nextInt(4)), new ItemStack(ModItems.ALIEN_CHIP_1.get(), 1 + r.nextInt(2)), new ItemStack(ModItems.STRONG_FABRIC.get(), 2 + r.nextInt(3)));
        }
        if (casas == 0) return false;
        // Cratera com a capsula redonda.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 1; y >= -2; y--) {
            if (x * x + z * z + (y - 1) * (y - 1) * 2 <= 11) por(m, c.add(x, y - 1, z), Blocks.AIR.getDefaultState());
        }
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -1; y <= 1; y++) {
            if (Math.abs(x) + Math.abs(y) + Math.abs(z) == 3) continue;
            por(m, c.add(x, y, z), z == 1 && x == 0 && y == 0 ? Blocks.RED_STAINED_GLASS.getDefaultState() : Blocks.WHITE_CONCRETE.getDefaultState());
        }
        return true;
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
}
