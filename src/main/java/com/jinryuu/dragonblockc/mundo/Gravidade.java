package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.PesoItem;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gravidade dos planetas, do aparelho de treino e das roupas pesadas: atrapalha quem e fraco e treina quem aguenta. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Gravidade {
    private static final DamageSource ESMAGADO = new DamageSource("dragonblockc.gravidade").setDamageBypassesArmor();

    /** Gravidade natural do lugar, em G. */
    public static double natural(World m, BlockPos p) {
        if (ModMundos.ehVegeta(m) || ModMundos.ehTempo(m)) return 10;
        return ModMundos.ehAlem(m) && p.getZ() < -3690 && p.getY() > 100 ? 10 : 1; // planeta do Senhor Kaioh
    }

    /** Quem esta perto de um aparelho ligado: {gravidade, ate quando vale}. */
    private static final java.util.Map<java.util.UUID, long[]> APARELHOS = new java.util.HashMap<>();
    static void pesar(PlayerEntity p, int g) {
        long[] a = APARELHOS.get(p.getUniqueID());
        long agora = p.world.getGameTime();
        APARELHOS.put(p.getUniqueID(), new long[]{a != null && a[1] > agora ? Math.max(a[0], g) : g, agora + 25});
    }
    private static double aparelho(PlayerEntity p) {
        long[] a = APARELHOS.get(p.getUniqueID());
        if (a == null) return 0;
        if (a[1] < p.world.getGameTime() || a[1] > p.world.getGameTime() + 25) { APARELHOS.remove(p.getUniqueID()); return 0; }
        return a[0];
    }

    /** Quilos vestidos. */
    public static int peso(PlayerEntity p) {
        int kg = PesoItem.quilos(com.jinryuu.dragonblockc.core.Espacos.ler(p, com.jinryuu.dragonblockc.core.Espacos.PESO));
        for (ItemStack i : p.getArmorInventoryList()) kg += PesoItem.quilos(i);
        return kg;
    }

    /** Quantos G o corpo aguenta sem sentir. */
    public static double tolerancia(PlayerEntity p) { return 2 + CoreDados.totalPontos(p) / 18.0 * CoreRegras.formaMult(p); }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (!p.isAlive() || p.isCreative() || p.isSpectator() || !CoreDados.racaEscolhida(p) || CoreDados.morto(p) && ModMundos.ehAlem(p.world)) return;
        double g = Math.max(natural(p.world, p.getPosition()), aparelho(p)) + peso(p) / 100.0;
        int antes = CoreDados.dados(p).getInt("gravidade");
        if ((int) g != antes) {
            CoreDados.dados(p).putInt("gravidade", (int) g);
            if (g >= 2 || antes >= 2) p.sendStatusMessage(new TranslationTextComponent("dragonblockc.gravidade", (int) Math.max(1, g)), true);
        }
        if (g < 1.5) return;
        double aperto = g / tolerancia(p);
        if (aperto > 1) {
            p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, (int) Math.min(6, (aperto - 1) * 2), false, false));
            p.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 40, (int) Math.min(3, aperto - 1), false, false));
        }
        if (aperto > 2.5) p.attackEntityFrom(ESMAGADO, (float) Math.min(p.getMaxHealth() * 0.1, aperto));
        // A Sala do Tempo ja tem treino proprio.
        if (p.ticksExisted % 100 != 0 || ModMundos.ehTempo(p.world)) return;
        boolean treina = p.isSwingInProgress || p.isSprinting() || CoreRegras.CARREGANDO.contains(p.getUniqueID()) || CoreRegras.forma(p) != null;
        long tp = (long) ((1 + CoreDados.totalPontos(p) / 60.0) * Math.min(2, aperto) * (treina ? 2 : 0.5));
        if (tp <= 0) return;
        CoreDados.setTp(p, CoreDados.tp(p) + Racas.bonusTp(p, tp));
        Rede.sincronizar(p);
    }
}
