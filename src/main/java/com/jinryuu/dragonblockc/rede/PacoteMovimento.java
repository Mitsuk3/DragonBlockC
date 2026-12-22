package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.movimento.Movimento;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: voo, dash e bloqueio. */
public class PacoteMovimento {
    public static final int VOO_ON = 0, VOO_OFF = 1, DASH = 2, DASH_DUPLO = 3, BLOQUEIO_ON = 4, BLOQUEIO_OFF = 5, VOO_RAPIDO = 6, VOO_NORMAL = 7;
    private final int acao;
    private final float lado, frente;

    public PacoteMovimento(int acao, float lado, float frente) { this.acao = acao; this.lado = lado; this.frente = frente; }
    public PacoteMovimento(int acao) { this(acao, 0, 0); }

    public static void codificar(PacoteMovimento p, PacketBuffer b) { b.writeInt(p.acao); b.writeFloat(p.lado); b.writeFloat(p.frente); }
    public static PacoteMovimento decodificar(PacketBuffer b) { return new PacoteMovimento(b.readInt(), b.readFloat(), b.readFloat()); }

    public static void tratar(PacoteMovimento p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || !j.isAlive() || j.isSpectator()) return;
            switch (p.acao) {
                case VOO_ON: Movimento.voar(j, true); break;
                case VOO_OFF: Movimento.voar(j, false); break;
                case VOO_RAPIDO: Movimento.RAPIDO.add(j.getUniqueID()); break;
                case VOO_NORMAL: Movimento.RAPIDO.remove(j.getUniqueID()); break;
                case DASH: Movimento.dash(j, p.lado, p.frente, false); break;
                case DASH_DUPLO: Movimento.dash(j, p.lado, p.frente, true); break;
                case BLOQUEIO_ON: Movimento.bloquear(j, true); break;
                case BLOQUEIO_OFF: Movimento.bloquear(j, false); break;
                default: break;
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
