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

    public PacoteAbrirDesejos(int entidade, boolean porunga, int restantes) {
        this.entidade = entidade; this.porunga = porunga; this.restantes = restantes;
    }

    public static void codificar(PacoteAbrirDesejos p, PacketBuffer b) {
        b.writeInt(p.entidade); b.writeBoolean(p.porunga); b.writeInt(p.restantes);
    }

    public static PacoteAbrirDesejos decodificar(PacketBuffer b) {
        return new PacoteAbrirDesejos(b.readInt(), b.readBoolean(), b.readInt());
    }

    public static void tratar(PacoteAbrirDesejos p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> TelaDesejos.abrir(p.entidade, p.porunga, p.restantes)));
        ctx.get().setPacketHandled(true);
    }
}
