package com.jinryuu.dragonblockc.mundo;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.provider.SingleBiomeProvider;
import net.minecraft.world.biome.provider.SingleBiomeProviderSettings;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.OverworldChunkGenerator;
import net.minecraft.world.gen.OverworldGenSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Namekusei: tres sois, entao nunca anoitece (igual ao original). */
public class NamekDimension extends OverworldDimension {
    public NamekDimension(World mundo, DimensionType tipo) { super(mundo, tipo); }

    @Override
    public ChunkGenerator<? extends GenerationSettings> createChunkGenerator() {
        SingleBiomeProvider biomas = new SingleBiomeProvider(new SingleBiomeProviderSettings(world.getWorldInfo()).setBiome(ModNamek.BIOMA.get()));
        return new OverworldChunkGenerator(world, biomas, new OverworldGenSettings());
    }

    @Override
    public float calculateCelestialAngle(long tempo, float parcial) { return 0.0f; }

    @OnlyIn(Dist.CLIENT)
    @Override
    public float[] calcSunriseSunsetColors(float angulo, float parcial) { return null; }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Vec3d getFogColor(float angulo, float parcial) { return new Vec3d(0.72, 0.90, 0.68); }

    /** Quem morre aqui renasce na Terra; por isso dormir e negado em vez de explodir a cama. */
    @Override
    public boolean canRespawnHere() { return false; }

    @Override
    public SleepResult canSleepAt(PlayerEntity jogador, BlockPos pos) { return SleepResult.DENY; }
}
