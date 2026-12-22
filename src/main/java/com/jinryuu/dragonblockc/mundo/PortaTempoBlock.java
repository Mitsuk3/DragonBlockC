package com.jinryuu.dragonblockc.mundo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Passagem entre a Plataforma do Kami e a Sala do Tempo. */
public class PortaTempoBlock extends Block {
    public PortaTempoBlock(Properties p) { super(p); }

    @Override
    public void onEntityCollision(BlockState estado, World mundo, BlockPos pos, Entity e) {
        if (e instanceof ServerPlayerEntity) Morte.porta((ServerPlayerEntity) e);
    }
}
