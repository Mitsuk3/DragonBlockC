package com.jinryuu.dragonblockc.mundo;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/** Nave Espacial: segurar o botao direito por 3 s abre a lista de planetas. */
public class NaveItem extends Item {
    public NaveItem(Properties props) { super(props); }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World mundo, PlayerEntity j, Hand mao) {
        j.setActiveHand(mao);
        return ActionResult.resultSuccess(j.getHeldItem(mao));
    }

    @Override public int getUseDuration(ItemStack pilha) { return 60; }
    @Override public UseAction getUseAction(ItemStack pilha) { return UseAction.BOW; }

    @Override
    public ItemStack onItemUseFinish(ItemStack pilha, World mundo, LivingEntity quem) {
        if (quem instanceof ServerPlayerEntity) {
            ServerPlayerEntity j = (ServerPlayerEntity) quem;
            j.getCooldownTracker().setCooldown(this, 100);
            com.jinryuu.dragonblockc.core.CoreDados.iniciarRecarga(j, "nave", 1200); // um minuto para escolher
            j.world.playSound(null, j.getPosition(), com.jinryuu.dragonblockc.ModSons.MOV_VOO.get(), net.minecraft.util.SoundCategory.PLAYERS, 0.6f, 0.6f);
        }
        // A tela de destinos e do cliente; o servidor confere tudo de novo em PacoteViagem.
        if (mundo.isRemote) net.minecraftforge.fml.DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> com.jinryuu.dragonblockc.client.TelaNave.abrir());
        return pilha;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void addInformation(ItemStack pilha, @Nullable World mundo, List<ITextComponent> dicas, ITooltipFlag modo) {
        dicas.add(new TranslationTextComponent("item.dragonblockc.nave_espacial.dica"));
    }
}
