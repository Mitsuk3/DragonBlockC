package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

/** Vagem de Cura: clique direito restaura vida, fome e ki (recarga de 30 s por jogador). */
public class VagemCuraBlock extends Block {
    private static final long RECARGA_TICKS = 20 * 30;

    public VagemCuraBlock(Properties props) { super(props); }

    @Override
    public ActionResultType onBlockActivated(BlockState estado, World mundo, BlockPos pos, PlayerEntity jogador, Hand mao, BlockRayTraceResult hit) {
        if (mundo.isRemote) return ActionResultType.SUCCESS;
        long agora = mundo.getGameTime();
        long libera = jogador.getPersistentData().getLong("vagemRecarga");
        if (agora < libera && jogador.getHeldItem(mao).getItem() instanceof BaldeMedicinalItem) { // liquido novo: sem recarga
            if (!jogador.isCreative()) jogador.setHeldItem(mao, new net.minecraft.item.ItemStack(net.minecraft.item.Items.BUCKET));
            libera = 0;
        }
        if (agora < libera) {
            jogador.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.vagem.recarga", (libera - agora) / 20 + 1), true);
            return ActionResultType.SUCCESS;
        }
        jogador.setHealth(jogador.getMaxHealth());
        jogador.getFoodStats().setFoodLevel(20);
        jogador.clearActivePotions();
        CoreDados.setKi(jogador, CoreRegras.kiMax(jogador));
        jogador.getPersistentData().putLong("vagemRecarga", agora + RECARGA_TICKS);
        jogador.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.vagem.curou"), true);
        if (jogador instanceof ServerPlayerEntity) Rede.sincronizar((ServerPlayerEntity) jogador);
        return ActionResultType.SUCCESS;
    }
}
