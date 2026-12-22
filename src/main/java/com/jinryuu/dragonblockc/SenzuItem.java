package com.jinryuu.dragonblockc;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Semente dos Deuses: cura totalmente a vida e a fome. */
public class SenzuItem extends Item {
    private static final int RECARGA_TICKS = 20 * 60;

    public SenzuItem(Properties props) { super(props); }

    @Override
    public ItemStack onItemUseFinish(ItemStack pilha, World mundo, LivingEntity entidade) {
        ItemStack resultado = super.onItemUseFinish(pilha, mundo, entidade);
        if (!mundo.isRemote) {
            entidade.setHealth(entidade.getMaxHealth());
            if (entidade instanceof PlayerEntity) {
                ((PlayerEntity) entidade).getCooldownTracker().setCooldown(this, RECARGA_TICKS);
            }
        }
        return resultado;
    }
}
