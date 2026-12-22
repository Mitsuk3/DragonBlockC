package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockItemUseContext;

import javax.annotation.Nullable;

public class EsferaItem extends BlockItem {
    private final int estrelas;

    public EsferaItem(Block bloco, int estrelas, Properties props) {
        super(bloco, props);
        this.estrelas = estrelas;
    }

    @Nullable
    @Override
    protected BlockState getStateForPlacement(BlockItemUseContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        return s == null ? null : s.with(EsferaBlock.ESTRELAS, estrelas);
    }

    @Override
    public String getTranslationKey() {
        return "item." + getRegistryName().getNamespace() + "." + getRegistryName().getPath();
    }
}
