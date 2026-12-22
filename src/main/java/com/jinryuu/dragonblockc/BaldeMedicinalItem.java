package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Balde de liquido medicinal: agachado, bebe-se: recupera metade da vida e do ki. De pe, despeja no chao. Usado na Vagem de Cura, acaba com a recarga dela. */
public class BaldeMedicinalItem extends BucketItem {
    public BaldeMedicinalItem(java.util.function.Supplier<? extends net.minecraft.fluid.Fluid> f, Properties p) { super(f, p); }

    @Override public int getUseDuration(ItemStack i) { return 32; }
    @Override public UseAction getUseAction(ItemStack i) { return UseAction.DRINK; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World m, PlayerEntity j, Hand mao) {
        if (!j.isSneaking()) return super.onItemRightClick(m, j, mao);
        j.setActiveHand(mao);
        return ActionResult.resultSuccess(j.getHeldItem(mao));
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack i, World m, LivingEntity e) {
        if (!m.isRemote) {
            e.heal(e.getMaxHealth() * 0.5f);
            if (e instanceof ServerPlayerEntity) {
                ServerPlayerEntity p = (ServerPlayerEntity) e;
                CoreDados.setKi(p, Math.min(CoreRegras.kiMax(p), CoreDados.ki(p) + CoreRegras.kiMax(p) / 2));
                Rede.sincronizar(p);
                if (p.isCreative()) return i;
            }
        }
        return e instanceof PlayerEntity && ((PlayerEntity) e).isCreative() ? i : new ItemStack(Items.BUCKET);
    }
}
