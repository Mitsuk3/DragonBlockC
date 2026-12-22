package com.jinryuu.dragonblockc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Chama a nuvem embaixo do jogador, que ja sai montado. Bater nela (sem ninguem em cima) devolve o item. */
public class NuvemItem extends Item {
    private final boolean negra;

    public NuvemItem(boolean negra, Properties props) { super(props); this.negra = negra; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World mundo, PlayerEntity j, Hand mao) {
        ItemStack pilha = j.getHeldItem(mao);
        if (j.isPassenger()) return ActionResult.resultPass(pilha);
        if (!mundo.isRemote) {
            NuvemEntity n = ModEntidades.NUVEM.get().create(mundo);
            if (n == null) return ActionResult.resultPass(pilha);
            n.setNegra(negra);
            n.setLocationAndAngles(j.getPosX(), j.getPosY() + 0.1, j.getPosZ(), j.rotationYaw, 0.0f);
            mundo.addEntity(n);
            j.startRiding(n);
            if (!j.isCreative()) pilha.shrink(1);
        }
        return ActionResult.resultSuccess(pilha);
    }
}
