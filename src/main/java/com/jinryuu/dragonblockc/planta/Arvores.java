package com.jinryuu.dragonblockc.planta;

import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModExtras;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

import java.util.Random;

/** Cerejeira, mogno, bordo e ajisa. As mesmas arvores nascem no mundo e das mudas. */
public enum Arvores {
    SAKURA(5, 3, 3), MOGNO(8, 5, 2), BORDO(5, 2, 2), AJISA(6, 1, 1);

    private final int alto, sorte, copa;
    Arvores(int alto, int sorte, int copa) { this.alto = alto; this.sorte = sorte; this.copa = copa; }

    private BlockState tronco() { return this == AJISA ? ModBlocks.NAMEK_LOG.get().getDefaultState() : ModExtras.bloco(name().toLowerCase(java.util.Locale.ROOT) + "_log").getDefaultState(); }
    private BlockState folha() {
        return (this == AJISA ? ModBlocks.NAMEK_LEAVES.get() : ModExtras.bloco(name().toLowerCase(java.util.Locale.ROOT) + "_leaves")).getDefaultState().with(LeavesBlock.PERSISTENT, true);
    }

    /** false se nao couber. p e o bloco do pe do tronco. */
    public boolean plantar(IWorld m, BlockPos p, Random r) {
        int h = alto + r.nextInt(sorte);
        if (p.getY() < 2 || p.getY() + h + copa + 2 > 250) return false;
        for (int y = 1; y <= h; y++) if (!m.getBlockState(p.up(y)).getMaterial().isReplaceable() && !(m.getBlockState(p.up(y)).getBlock() instanceof LeavesBlock)) return false;
        BlockState f = folha(), t = tronco();
        if (this == AJISA) { // copa quadrada, como no original
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = h; y < h + 3; y++) folhas(m, p.add(x, y, z), f);
        } else for (int y = -2; y <= copa; y++) {
            // Cerejeira larga e achatada; mogno em andares; bordo redondo.
            double raio = this == SAKURA ? 3.4 - Math.abs(y - 0.2) * 0.8 : this == MOGNO ? (y % 2 == 0 ? 2.6 : 1.6) - Math.max(0, y) * 0.4 : 2.7 - Math.abs(y) * 0.6;
            int c = (int) Math.ceil(raio);
            for (int x = -c; x <= c; x++) for (int z = -c; z <= c; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d <= raio && (d < raio - 0.7 || r.nextInt(4) > 0)) folhas(m, p.add(x, h + y, z), f);
            }
        }
        for (int y = 0; y < h; y++) m.setBlockState(p.up(y), t, 3);
        return true;
    }

    private static void folhas(IWorld m, BlockPos p, BlockState f) { if (m.getBlockState(p).getMaterial().isReplaceable()) m.setBlockState(p, f, 3); }
}
