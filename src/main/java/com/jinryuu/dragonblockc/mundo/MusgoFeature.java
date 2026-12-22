package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModExtras;
import com.mojang.datafixers.Dynamic;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;
import java.util.function.Function;

/** Moitas de musgo medicinal selvagem em Namekusei. */
public class MusgoFeature extends Feature<NoFeatureConfig> {
    public MusgoFeature(Function<Dynamic<?>, ? extends NoFeatureConfig> cfg) { super(cfg); }

    @Override
    public boolean place(IWorld m, ChunkGenerator<? extends GenerationSettings> g, Random r, BlockPos pos, NoFeatureConfig cfg) {
        if (r.nextInt(3) != 0) return false;
        for (int i = 0; i < 10; i++) {
            BlockPos p = pos.add(r.nextInt(7) - 3, r.nextInt(3) - 1, r.nextInt(7) - 3);
            if (m.isAirBlock(p) && m.getBlockState(p.down()).getBlock() == ModBlocks.NAMEK_GRASS.get()) m.setBlockState(p, ModExtras.bloco("wild_medical_moss").getDefaultState(), 2);
        }
        return true;
    }
}
