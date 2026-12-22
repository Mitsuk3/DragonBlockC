package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Grupo de jogadores (pagina Grupo do menu): dividem TP, nao se machucam e contam os inimigos da saga uns para os outros. */
@Mod.EventBusSubscriber(modid = com.jinryuu.dragonblockc.DragonBlockC.MODID)
public class Grupo {
    private static final int MAXIMO = 8;
    /** Jogador -> grupo; o primeiro da lista e o lider. */
    private static final Map<UUID, List<UUID>> GRUPOS = new HashMap<>();
    /** Convidado -> quem convidou. */
    private static final Map<UUID, UUID> CONVITES = new HashMap<>();

    private static List<UUID> de(PlayerEntity p) { return GRUPOS.get(p.getUniqueID()); }
    public static boolean juntos(PlayerEntity a, PlayerEntity b) { List<UUID> g = de(a); return g != null && g.contains(b.getUniqueID()); }

    /** Os outros membros que estao no mesmo mundo, ate a distancia dada. */
    public static List<ServerPlayerEntity> perto(ServerPlayerEntity p, double distancia) {
        List<ServerPlayerEntity> l = new ArrayList<>();
        List<UUID> g = de(p);
        if (g == null) return l;
        for (UUID u : g) {
            ServerPlayerEntity o = p.server.getPlayerList().getPlayerByUUID(u);
            if (o != null && o != p && o.world == p.world && o.isAlive() && o.getDistance(p) <= distancia) l.add(o);
        }
        return l;
    }

    public static void convidar(ServerPlayerEntity p, String nome) {
        ServerPlayerEntity o = p.server.getPlayerList().getPlayerByUsername(nome.trim());
        if (o == null || o == p) { Ficha.aviso(p, "dragonblockc.grupo.nao_achou"); return; }
        if (de(o) != null) { Ficha.aviso(p, "dragonblockc.grupo.ja_tem"); return; }
        if (de(p) != null && de(p).size() >= MAXIMO) { Ficha.aviso(p, "dragonblockc.grupo.cheio"); return; }
        CONVITES.put(o.getUniqueID(), p.getUniqueID());
        Ficha.aviso(p, "dragonblockc.grupo.convidou", o.getGameProfile().getName());
        o.sendMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.grupo.convite", p.getGameProfile().getName()));
    }

    public static void aceitar(ServerPlayerEntity p) {
        UUID q = CONVITES.remove(p.getUniqueID());
        ServerPlayerEntity o = q == null ? null : p.server.getPlayerList().getPlayerByUUID(q);
        if (o == null || de(p) != null) { Ficha.aviso(p, "dragonblockc.grupo.sem_convite"); return; }
        List<UUID> g = GRUPOS.computeIfAbsent(o.getUniqueID(), i -> { List<UUID> l = new ArrayList<>(); l.add(i); return l; });
        if (g.size() >= MAXIMO) { Ficha.aviso(p, "dragonblockc.grupo.cheio"); return; }
        g.add(p.getUniqueID());
        GRUPOS.put(p.getUniqueID(), g);
        for (UUID u : g) { ServerPlayerEntity m = p.server.getPlayerList().getPlayerByUUID(u); if (m != null) Ficha.aviso(m, "dragonblockc.grupo.entrou", p.getGameProfile().getName()); }
    }

    public static void sair(PlayerEntity p) {
        List<UUID> g = GRUPOS.remove(p.getUniqueID());
        CONVITES.remove(p.getUniqueID());
        if (g == null) return;
        g.remove(p.getUniqueID());
        if (g.size() == 1) GRUPOS.remove(g.get(0));
    }

    /** O lider tira alguem. */
    public static void tirar(ServerPlayerEntity p, String nome) {
        ServerPlayerEntity o = p.server.getPlayerList().getPlayerByUsername(nome);
        if (o != null && juntos(p, o) && de(p).get(0).equals(p.getUniqueID())) sair(o);
    }

    static CompoundNBT paraCliente(ServerPlayerEntity p) {
        CompoundNBT n = new CompoundNBT();
        UUID q = CONVITES.get(p.getUniqueID());
        ServerPlayerEntity c = q == null ? null : p.server.getPlayerList().getPlayerByUUID(q);
        if (c != null) n.putString("convite", c.getGameProfile().getName());
        ListNBT l = new ListNBT();
        List<UUID> g = de(p);
        if (g != null) for (UUID u : g) {
            ServerPlayerEntity o = p.server.getPlayerList().getPlayerByUUID(u);
            if (o == null) continue;
            CompoundNBT m = new CompoundNBT();
            m.putString("nome", o.getGameProfile().getName());
            m.putInt("id", o.getEntityId());
            m.putInt("vida", (int) (o.getHealth() / o.getMaxHealth() * 100));
            m.putLong("nivel", Ficha.nivel(o));
            m.putString("missao", com.jinryuu.dragonblockc.saga.SagaServidor.titulo(o));
            l.add(m);
        }
        n.put("membros", l);
        return n;
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) { sair(e.getPlayer()); }
}
