package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.client.TelaDesejos;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: abre a tela de desejos. */
public class PacoteAbrirDesejos {
    private final int entidade, restantes;
    private final boolean porunga;
    /** Jogadores mortos conectados: UUID e nome, alternados. */
    private final java.util.List<String> mortos;

    public PacoteAbrirDesejos(int entidade, boolean porunga, int restantes, java.util.List<String> mortos) {
        this.mortos = mortos;
        this.entidade = entidade; this.porunga = porunga; this.restantes = restantes;
    }

    public static void codificar(PacoteAbrirDesejos p, PacketBuffer b) {
        b.writeInt(p.entidade); b.writeBoolean(p.porunga); b.writeInt(p.restantes);
        b.writeInt(p.mortos.size());
        for (String s : p.mortos) b.writeString(s, 64);
    }

    public static PacoteAbrirDesejos decodificar(PacketBuffer b) {
        int e = b.readInt();
        boolean po = b.readBoolean();
        int r = b.readInt(), n = b.readInt();
        java.util.List<String> m = new java.util.ArrayList<>();
        for (int i = 0; i < n && i < 400; i++) m.add(b.readString(64));
        return new PacoteAbrirDesejos(e, po, r, m);
    }

    public static void tratar(PacoteAbrirDesejos p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> TelaDesejos.abrir(p.entidade, p.porunga, p.restantes, p.mortos)));
        ctx.get().setPacketHandled(true);
    }
}
