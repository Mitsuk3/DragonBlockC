package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

/** Pedra com padrao (cinco desenhos, dezesseis cores): clicar com uma tinta muda a cor sem tirar o bloco do lugar. */
public class PadraoBlock extends Block {
    private final int padrao, cor;

    public PadraoBlock(int padrao, int cor, Properties p) { super(p); this.padrao = padrao; this.cor = cor; }

    @Override
    public ActionResultType onBlockActivated(BlockState s, World m, BlockPos p, PlayerEntity j, Hand mao, BlockRayTraceResult r) {
        ItemStack i = j.getHeldItem(mao);
        if (!(i.getItem() instanceof DyeItem)) return ActionResultType.PASS;
        int nova = ((DyeItem) i.getItem()).getDyeColor().getId();
        if (nova == cor) return ActionResultType.PASS;
        if (!m.isRemote) {
            m.setBlockState(p, ModExtras.bloco("pattern_stone" + padrao + "_" + ModExtras.CORES[nova]).getDefaultState());
            if (!j.isCreative()) i.shrink(1);
        }
        return ActionResultType.SUCCESS;
    }
}
