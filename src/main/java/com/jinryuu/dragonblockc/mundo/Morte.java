package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.Config;
import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Quem morre acorda diante do Enma, com aureola; e a permanencia na Sala do Tempo. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Morte {
    private static final String ESPERA = "julgamento", SALA = "sala", PORTA = "porta";

    // ------------------------------------------------------------------ Outro Mundo

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void morreu(LivingDeathEvent e) {
        if (!(e.getEntityLiving() instanceof ServerPlayerEntity) || !Config.OUTRO_MUNDO.get()) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
        if (!CoreDados.racaEscolhida(p) || CoreDados.morto(p)) return;
        CoreDados.dados(p).putBoolean("morto", true);
        CoreDados.iniciarRecarga(p, ESPERA, 20L * Config.ESPERA_ENMA.get());
    }

    @SubscribeEvent
    public static void renasceu(PlayerEvent.PlayerRespawnEvent e) {
        if (!CoreDados.morto(e.getPlayer())) return;
        ModMundos.agendar(e.getPlayer(), ModMundos.tipoAlem(), ModMundos.CHEGADA_ALEM, 180);
        if (e.getPlayer() instanceof ServerPlayerEntity) PacoteTexto.titulo((ServerPlayerEntity) e.getPlayer(), "dragonblockc.lugar.alem", "dragonblockc.lugar.alem.texto");
    }

    /** Segundos ate o Enma liberar. */
    public static long espera(PlayerEntity p) { return CoreDados.restaRecarga(p, ESPERA) / 20; }

    public static void reviver(ServerPlayerEntity p) {
        CoreDados.dados(p).putBoolean("morto", false);
        ModMundos.agendarCasa(p);
        p.setHealth(p.getMaxHealth());
        CoreDados.setKi(p, CoreRegras.kiMax(p));
        ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 1.0f);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.voltou_vida"), true);
        Rede.enviarVisual(p);
    }

    /** Cair das nuvens leva ao inferno sem dano. */
    @SubscribeEvent
    public static void queda(LivingFallEvent e) { if (ModMundos.ehAlem(e.getEntityLiving().world)) e.setCanceled(true); }

    // ------------------------------------------------------------------ Sala do Tempo

    /** Atravessar a porta, nos dois sentidos. */
    public static void porta(ServerPlayerEntity p) {
        if (CoreDados.emRecarga(p, PORTA)) return;
        CoreDados.iniciarRecarga(p, PORTA, 60);
        if (ModMundos.ehTempo(p.world)) { sair(p); return; }
        if (!CoreDados.racaEscolhida(p) || CoreDados.morto(p)) return;
        long resta = CoreDados.restaRecarga(p, SALA);
        if (resta > 0) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sala.espere", resta / 1200 + 1), true); return; }
        CoreDados.dados(p).putInt("salaTempo", 60 * Config.MINUTOS_SALA.get());
        ModMundos.agendar(p, ModMundos.tipoTempo(), ModMundos.CHEGADA_TEMPO, 180);
        PacoteTexto.titulo(p, "dragonblockc.lugar.tempo", "dragonblockc.lugar.tempo.texto");
    }

    private static void sair(ServerPlayerEntity p) {
        CoreDados.dados(p).putInt("salaTempo", 0);
        CoreDados.iniciarRecarga(p, SALA, 24000);
        ModMundos.agendar(p, net.minecraft.world.dimension.DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (!ModMundos.ehTempo(p.world) || p.isCreative() || p.isSpectator()) return;
        int resta = CoreDados.dados(p).getInt("salaTempo") - 1;
        if (resta <= 0) { p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sala.acabou"), true); sair(p); return; }
        CoreDados.dados(p).putInt("salaTempo", resta);
        p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 0, false, false)); // gravidade maior
        if (resta % 5 != 0) return;
        // Treinar rende mais do que ficar parado.
        boolean treina = p.isSwingInProgress || p.isSprinting() || CoreRegras.CARREGANDO.contains(p.getUniqueID()) || CoreRegras.forma(p) != null;
        long tp = Math.max(3, CoreDados.totalPontos(p) / 30) * (treina ? 3 : 1);
        CoreDados.setTp(p, CoreDados.tp(p) + com.jinryuu.dragonblockc.core.Racas.bonusTp(p, tp));
        if (CoreRegras.forma(p) != null) CoreDados.somarMaestria(p, CoreRegras.forma(p), 1.0);
        if (resta % 60 == 0) p.sendStatusMessage(new TranslationTextComponent("dragonblockc.sala.resta", resta / 60), true);
        Rede.sincronizar(p);
    }
}
