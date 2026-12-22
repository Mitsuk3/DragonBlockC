package com.jinryuu.dragonblockc;

import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Musgo medicinal: planta-se em terra arada. */
public class MusgoItem extends Item {
    public MusgoItem(Properties p) { super(p); }

    @Override
    public ActionResultType onItemUse(ItemUseContext c) {
        World m = c.getWorld();
        BlockPos p = c.getPos();
        if (c.getFace() != Direction.UP || !(m.getBlockState(p).getBlock() instanceof FarmlandBlock) || !m.isAirBlock(p.up())) return ActionResultType.PASS;
        if (!m.isRemote) {
            m.setBlockState(p.up(), ModExtras.bloco("medical_moss_crop").getDefaultState(), 3);
            if (c.getPlayer() == null || !c.getPlayer().isCreative()) c.getItem().shrink(1);
        }
        return ActionResultType.SUCCESS;
    }
}
