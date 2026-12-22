package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.planta.Arvores;
import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;
import java.util.function.Function;

/** Bosquezinhos de cerejeira, mogno ou bordo; cada chunk tem poucas chances. */
public class ArvoreFeature extends Feature<NoFeatureConfig> {
    public ArvoreFeature(Function<Dynamic<?>, ? extends NoFeatureConfig> cfg) { super(cfg); }

    @Override
    public boolean place(IWorld m, ChunkGenerator<? extends GenerationSettings> g, Random r, BlockPos pos, NoFeatureConfig cfg) {
        if (r.nextInt(14) != 0) return false;
        Arvores a = Arvores.values()[r.nextInt(3)];
        BlockPos p = new BlockPos((pos.getX() & ~15) + 5 + r.nextInt(6), 0, (pos.getZ() & ~15) + 5 + r.nextInt(6)); // longe da borda do chunk
        p = new BlockPos(p.getX(), m.getHeight(net.minecraft.world.gen.Heightmap.Type.WORLD_SURFACE_WG, p.getX(), p.getZ()), p.getZ());
        Block chao = m.getBlockState(p.down()).getBlock();
        return (chao == Blocks.GRASS_BLOCK || chao == Blocks.DIRT) && a.plantar(m, p, r);
    }
}
