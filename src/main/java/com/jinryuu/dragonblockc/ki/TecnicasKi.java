package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Escolha, preparo e disparo das tecnicas (sempre no servidor). */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class TecnicasKi {
    private static final int AURA_PADRAO = 0x80C8FF;
    private static final Map<UUID, Preparo> PREPAROS = new HashMap<>();

    private static class Preparo {
        final Tecnica tecnica;
        final double dano;
        int ticks;
        int tiros;
        Preparo(Tecnica t, double dano) {
            tecnica = t; this.dano = dano; ticks = t.preparo; tiros = t.rajada() ? Tecnica.TIROS_CHUVA : 1;
        }
    }

    /** Numero da tecnica em preparo, ou -1. */
    public static int preparando(net.minecraft.entity.player.PlayerEntity p) {
        Preparo pr = PREPAROS.get(p.getUniqueID());
        return pr == null ? -1 : pr.tecnica.ordinal();
    }

    /** Cor de ki do jogador: a escolhida no desejo/criacao, ou azul-claro. */
    public static int corKi(ServerPlayerEntity p) {
        int c = CoreDados.corAura(p);
        return c >= 0 ? c : AURA_PADRAO;
    }

    public static void proxima(ServerPlayerEntity p) {
        Tecnica[] todas = Tecnica.values();
        long pontos = CoreDados.totalPontos(p);
        int i = CoreDados.tecnica(p);
        do { i = (i + 1) % todas.length; } while (todas[i].pontos > pontos || !todas[i].serve(CoreDados.raca(p))); // RAJADA exige 0: sempre termina
        CoreDados.setTecnica(p, i);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.tecnica." + todas[i].id), true);
        for (Tecnica t : todas) {
            if (t.pontos > pontos && t.serve(CoreDados.raca(p))) { // mostra a proxima a liberar quando a lista da a volta
                if (i == 0) p.sendStatusMessage(texto("dragonblockc.tecnica." + todas[i].id, " (próxima técnica: " + t.pontos + " pontos de atributo)"), true);
                break;
            }
        }
    }

    private static ITextComponent texto(String chave, String resto) {
        return new TranslationTextComponent(chave).appendSibling(new StringTextComponent(resto));
    }

    public static void disparar(ServerPlayerEntity p) {
        if (PREPAROS.containsKey(p.getUniqueID()) || !p.isAlive() || p.isSpectator()) return;
        Tecnica t = Tecnica.porOrdinal(CoreDados.tecnica(p));
        if (t.pontos > CoreDados.totalPontos(p) || !t.serve(CoreDados.raca(p))) { t = Tecnica.RAJADA; CoreDados.setTecnica(p, 0); }
        int lib = CoreDados.lib(p);
        double custo = (10 + CoreRegras.kiMax(p) * t.custo) * lib / 100.0;
        custo *= 100.0 / (100.0 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.MEN) - 5)); // mente alta gasta menos
        custo *= com.jinryuu.dragonblockc.core.Racas.fatorCustoKi(p);
        long gasto = Math.max(1, (long) custo), ki = CoreDados.ki(p);
        if (ki < gasto) { p.sendStatusMessage(new StringTextComponent("Ki insuficiente!"), true); return; }
        CoreDados.setKi(p, ki - gasto);
        double dano = (4 + CoreRegras.efetivo(p, CoreRegras.ESP) * 0.4 * lib / 100.0) * t.dano;
        PREPAROS.put(p.getUniqueID(), new Preparo(t, dano));
        if (t.somCarga() != null) som(p, t.somCarga());
        com.jinryuu.dragonblockc.rede.Rede.enviarVisual(p);
    }

    private static void som(ServerPlayerEntity p, SoundEvent s) {
        p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), s, SoundCategory.PLAYERS, 1.5f, 1.0f);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Preparo pr = PREPAROS.get(p.getUniqueID());
        if (pr == null) return;
        if (!p.isAlive()) { PREPAROS.remove(p.getUniqueID()); return; }
        Tecnica t = pr.tecnica;
        if (pr.ticks-- > 0) {
            if (pr.ticks % 2 == 0) {
                int cor = t.cor >= 0 ? t.cor : corKi(p);
                Vec3d m = saida(p, t);
                double abre = Math.min(2.0, t.raio) * 0.5;
                ((ServerWorld) p.world).spawnParticle(new RedstoneParticleData(((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 1.2f),
                        m.x, m.y, m.z, 4 + (int) (t.raio * 8), abre, abre, abre, 0.0);
            }
            return;
        }
        KiEntity k = ModEntidades.KI.get().create(p.world);
        if (k != null) {
            Vec3d dir = t == Tecnica.LUA_FALSA ? new Vec3d(0, 1, 0) : p.getLookVec();
            if (t == Tecnica.LUA_FALSA) com.jinryuu.dragonblockc.core.Oozaru.luaFalsa(p);
            if (t.rajada()) dir = dir.add(p.getRNG().nextGaussian() * 0.06, p.getRNG().nextGaussian() * 0.06, p.getRNG().nextGaussian() * 0.06);
            k.preparar(p, t, t.cor >= 0 ? t.cor : corKi(p), pr.dano, saida(p, t), dir);
            p.world.addEntity(k);
        }
        if (!t.rajada() || pr.tiros == Tecnica.TIROS_CHUVA) som(p, t.somDisparo());
        if (--pr.tiros <= 0) { PREPAROS.remove(p.getUniqueID()); com.jinryuu.dragonblockc.rede.Rede.enviarVisual(p); }
        else pr.ticks = 1;
    }

    /** A Genki Dama se forma acima da cabeca; o resto sai da frente do peito. */
    private static Vec3d saida(ServerPlayerEntity p, Tecnica t) {
        if (t == Tecnica.GENKI || t == Tecnica.SUPERNOVA || t == Tecnica.BOLA_VINGANCA) return new Vec3d(p.getPosX(), p.getPosY() + 2.2 + t.raio, p.getPosZ());
        return p.getEyePosition(1.0f).add(0, -0.3, 0).add(p.getLookVec().scale(0.8));
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) { PREPAROS.remove(e.getPlayer().getUniqueID()); }
}
