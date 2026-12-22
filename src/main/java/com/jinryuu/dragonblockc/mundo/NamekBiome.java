package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Ilhas baixas num mar esverdeado. Profundidade, escala, temperatura, chuva e cor da agua sao as do original. */
public class NamekBiome extends Biome {
    public NamekBiome() {
        super(new Biome.Builder()
                .surfaceBuilder(SurfaceBuilder.DEFAULT, new SurfaceBuilderConfig(ModBlocks.NAMEK_GRASS.get().getDefaultState(),
                        ModBlocks.NAMEK_DIRT.get().getDefaultState(), Blocks.GRAVEL.getDefaultState()))
                .precipitation(Biome.RainType.RAIN)
                .category(Biome.Category.NONE)
                .depth(-0.3f)
                .scale(0.4f)
                .temperature(0.8f)
                .downfall(0.9f)
                .waterColor(0x00FF33)
                .waterFogColor(0x0A5A28)
                .parent(null));
    }

    /** addSpawn e protegido em Biome. */
    void criatura(EntityClassification tipo, SpawnListEntry entrada) { addSpawn(tipo, entrada); }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int getSkyColor() { return 0x86D98A; }
}
