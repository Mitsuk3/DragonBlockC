package com.jinryuu.dragonblockc.mundo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Nuvem que se atravessa. As faces entre duas nuvens nao sao desenhadas: o Outro Mundo e coberto por elas. */
public class NuvemAlemBlock extends Block {
    public NuvemAlemBlock(Properties p) { super(p); }

    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean isSideInvisible(BlockState estado, BlockState vizinho, Direction lado) {
        return vizinho.getBlock() == this || super.isSideInvisible(estado, vizinho, lado);
    }
}
