package com.jinryuu.dragonblockc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Map;

/** Radar do Dragao: clique direito mostra a esfera mais proxima (distancia e direcao). */
public class RadarItem extends Item {
    private static final double RAIO = 1000.0;
    private static final String[] DIRECOES = {"norte", "nordeste", "leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste"};

    public RadarItem(Properties props) { super(props); }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World mundo, PlayerEntity jogador, Hand mao) {
        ItemStack item = jogador.getHeldItem(mao);
        if (mundo.isRemote) return ActionResult.resultSuccess(item);

        BlockPos eu = jogador.getPosition();
        double melhor = Double.MAX_VALUE;
        BlockPos alvo = null;
        int estrelas = 0, dentro = 0;
        for (Map.Entry<Long, Integer> e : BolasDragaoDados.obter((ServerWorld) mundo).todas().entrySet()) {
            if (BolasDragaoDados.ehPedra(e.getValue())) continue; // de pedra: sem sinal
            BlockPos p = BlockPos.fromLong(e.getKey());
            double dx = p.getX() - eu.getX(), dz = p.getZ() - eu.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > RAIO) continue;
            dentro++;
            if (dist < melhor) { melhor = dist; alvo = p; estrelas = BolasDragaoDados.estrelas(e.getValue()); }
        }
        if (alvo == null) {
            jogador.sendStatusMessage(new TranslationTextComponent("dragonblockc.radar.nada", (int) RAIO), true);
        } else {
            double dx = alvo.getX() - eu.getX(), dz = alvo.getZ() - eu.getZ();
            double ang = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
            String dir = DIRECOES[(int) Math.round(ang / 45.0) % 8];
            jogador.sendStatusMessage(new TranslationTextComponent("dragonblockc.radar.achou", estrelas, (int) melhor, new TranslationTextComponent("dragonblockc.radar." + dir), alvo.getY() - eu.getY(), dentro), true);
        }
        jogador.getCooldownTracker().setCooldown(this, 20);
        return ActionResult.resultSuccess(item);
    }
}
