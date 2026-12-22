package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import com.jinryuu.dragonblockc.saga.ChefeEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reino Nulo: Exposicao Zeno (aquecimento) e Torneio do Poder. Rodada atras de rodada; quem cai do palco esta eliminado,
 * tanto o jogador quanto os adversarios.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Torneio {
    private static final String[][] EXPO = {{"basil"}, {"lavender"}, {"bergamo"}, {"basil", "lavender", "bergamo"}, {"toppo"}};
    private static final String[][] PODER = {{"botamo", "magetta"}, {"brianne", "kakunsa", "roasie"}, {"dercori", "ganos"}, {"kahseral", "cocotte", "murichim"}, {"dyspo"}, {"caulifla_ssj", "kale_ssj"},
            {"aniraza"}, {"kefla_ssj"}, {"toppo_god"}, {"jiren"}, {"jiren_full_power"}};

    private static class Luta {
        boolean expo;
        int rodada, espera = 60;
        List<ChefeEntity> rivais = new ArrayList<>();
        boolean chamados;
        String[][] chave() { return expo ? EXPO : PODER; }
        Vec3d centro() { return expo ? new Vec3d(387, 82, 87) : new Vec3d(73, 129, 71); }
        double borda() { return expo ? 60 : 105; }
    }
    private static final Map<UUID, Luta> LUTAS = new HashMap<>();

    /** Devolve a chave da fala do apresentador. */
    public static String comecar(ServerPlayerEntity p) {
        if (!ModMundos.ehNulo(p.world)) return "torneio.fora";
        if (LUTAS.containsKey(p.getUniqueID())) return "torneio.ja";
        if (!CoreDados.racaEscolhida(p) || p.isCreative()) return "torneio.criativo";
        Luta l = new Luta();
        l.expo = p.getPosX() > 260;
        if (!l.expo && CoreDados.emRecarga(p, "torneio")) return "torneio.descanso";
        LUTAS.put(p.getUniqueID(), l);
        PacoteTexto.titulo(p, l.expo ? "dragonblockc.torneio.expo" : "dragonblockc.torneio.poder", "dragonblockc.torneio.regra");
        return "torneio.comeca";
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 10 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        boolean nulo = ModMundos.ehNulo(p.world);
        Luta l = LUTAS.get(p.getUniqueID());
        if (nulo && p.isAlive() && !p.isSpectator() && p.getPosY() < (p.getPosX() > 260 ? 60 : 105)) { // caiu do palco
            if (l != null) acabar(p, l, false);
            ModMundos.agendar(p, ModMundos.tipoNulo(), p.getPosX() > 260 ? new Vec3d(387.5, 82, 74.5) : ModMundos.CHEGADA_NULO, 180);
            return;
        }
        if (l == null) return;
        if (!nulo || !p.isAlive()) { acabar(p, l, false); return; }
        ServerWorld m = p.getServerWorld();
        if (!l.chamados) {
            if ((l.espera -= 10) <= 0) chamar(p, m, l);
            return;
        }
        for (Iterator<ChefeEntity> i = l.rivais.iterator(); i.hasNext(); ) {
            ChefeEntity c = i.next();
            if (c.isAlive() && c.getPosY() < l.borda()) {
                p.sendStatusMessage(new TranslationTextComponent("dragonblockc.torneio.caiu", c.getDisplayName()), false);
                c.remove();
            }
            if (!c.isAlive()) i.remove();
        }
        if (l.rivais.isEmpty()) venceu(p, l);
    }

    private static void chamar(ServerPlayerEntity p, ServerWorld m, Luta l) {
        l.chamados = true;
        String[] nomes = l.chave()[l.rodada];
        double golpe = 1 + CoreRegras.bonusDano(p), nivel = l.rodada + (l.expo ? 0 : 3);
        double vida = Math.max(60 + nivel * 60, golpe * (9 + nivel * 2) / Math.sqrt(nomes.length));
        double dano = Math.max(4 + nivel * 2, p.getMaxHealth() / (18.0 - nivel * 0.7) / Math.sqrt(nomes.length) / CoreRegras.fatorDefesa(p));
        for (int i = 0; i < nomes.length; i++) {
            ChefeEntity c = ChefeEntity.criar(m, p, nomes[i], vida * com.jinryuu.dragonblockc.core.Ficha.vidaInimigo(p), dano * com.jinryuu.dragonblockc.core.Ficha.danoInimigo(p), false);
            if (c == null) continue;
            c.doTorneio();
            double a = Math.atan2(l.centro().z - p.getPosZ(), l.centro().x - p.getPosX()) + (i - (nomes.length - 1) / 2.0) * 0.5;
            // Do lado do centro do palco, para ninguem nascer fora dele nem dentro do pilar.
            double x = p.getPosX() + Math.cos(a) * 12, z = p.getPosZ() + Math.sin(a) * 12;
            if (!l.expo && Math.abs(x - 73) < 8 && Math.abs(z - 71) < 8) x += 16;
            c.setLocationAndAngles(x, l.centro().y, z, (float) Math.toDegrees(Math.atan2(p.getPosZ() - z, p.getPosX() - x)) - 90, 0);
            m.addEntity(c);
            c.setAttackTarget(p);
            ModSons.tocar(c, ModSons.MOV_TELEPORTE.get(), 1.0f);
            l.rivais.add(c);
        }
        p.sendMessage(new TranslationTextComponent("dragonblockc.torneio.rodada", l.rodada + 1, l.chave().length));
    }

    private static void venceu(ServerPlayerEntity p, Luta l) {
        long tp = Racas.bonusTp(p, (long) (80 * (l.rodada + 1) + CoreDados.totalPontos(p) * (l.expo ? 0.25 : 0.6) * (1 + l.rodada * 0.15)));
        CoreDados.setTp(p, CoreDados.tp(p) + tp);
        p.sendMessage(new TranslationTextComponent("dragonblockc.saga.premio", tp));
        p.heal(p.getMaxHealth() * 0.35f);
        CoreDados.setKi(p, Math.min(CoreRegras.kiMax(p), CoreDados.ki(p) + CoreRegras.kiMax(p) / 3));
        Rede.sincronizar(p);
        l.rodada++;
        l.chamados = false;
        l.espera = 80;
        if (l.rodada >= l.chave().length) acabar(p, l, true);
    }

    private static void acabar(ServerPlayerEntity p, Luta l, boolean campeao) {
        LUTAS.remove(p.getUniqueID());
        for (ChefeEntity c : l.rivais) c.remove();
        if (!campeao) { PacoteTexto.titulo(p, "dragonblockc.torneio.eliminado", "dragonblockc.torneio.eliminado.texto"); return; }
        PacoteTexto.titulo(p, "dragonblockc.torneio.campeao", l.expo ? "dragonblockc.torneio.expo" : "dragonblockc.torneio.poder");
        ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 1.0f);
        com.jinryuu.dragonblockc.ki.TecnicasKi.premiar(p, l.expo ? "clarao_justica" : "impacto");
        if (l.expo) ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.SENZU.get(), 3));
        else {
            CoreDados.iniciarRecarga(p, "torneio", 24000);
            ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.KATCHIN_SHARD.get(), 4));
            ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.POTARA.get()));
        }
    }

    /** Whis: ida e volta. */
    public static void viajar(ServerPlayerEntity p) {
        if (ModMundos.ehNulo(p.world)) ModMundos.agendar(p, DimensionType.OVERWORLD, ModMundos.CHEGADA_KAMI, 0);
        else {
            ModMundos.agendar(p, ModMundos.tipoNulo(), ModMundos.CHEGADA_NULO, 180);
            PacoteTexto.titulo(p, "dragonblockc.lugar.nulo", "dragonblockc.lugar.nulo.texto");
        }
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) {
        Luta l = LUTAS.remove(e.getPlayer().getUniqueID());
        if (l != null) for (ChefeEntity c : l.rivais) c.remove();
    }
}
