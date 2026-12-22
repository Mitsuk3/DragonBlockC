package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Servidor -> clientes: aparencia de um jogador. */
public class PacoteVisual {
    private final UUID jogador;
    private final Visual visual;

    public PacoteVisual(UUID jogador, Visual visual) { this.jogador = jogador; this.visual = visual; }

    public static void codificar(PacoteVisual p, PacketBuffer b) { b.writeUniqueId(p.jogador); p.visual.escrever(b); }
    public static PacoteVisual decodificar(PacketBuffer b) { return new PacoteVisual(b.readUniqueId(), Visual.ler(b)); }

    public static void tratar(PacoteVisual p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClienteEstado.VISUAIS.put(p.jogador, p.visual));
        ctx.get().setPacketHandled(true);
    }
}
