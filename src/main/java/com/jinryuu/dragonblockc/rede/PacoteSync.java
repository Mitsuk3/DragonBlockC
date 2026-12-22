package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: dados do core para o HUD. */
public class PacoteSync {
    private final long ki, kiMax, tp;
    private final int lib, raca, forma, tecnica;
    private final boolean carregando;

    public PacoteSync(long ki, long kiMax, long tp, int lib, int raca, int forma, boolean carregando, int tecnica) {
        this.ki = ki; this.kiMax = kiMax; this.tp = tp; this.lib = lib; this.raca = raca; this.forma = forma; this.carregando = carregando; this.tecnica = tecnica;
    }

    public static PacoteSync de(ServerPlayerEntity p) {
        return new PacoteSync(CoreDados.ki(p), CoreRegras.kiMax(p), CoreDados.tp(p), CoreDados.lib(p),
                CoreDados.raca(p), CoreDados.forma(p), CoreRegras.CARREGANDO.contains(p.getUniqueID()), CoreDados.tecnica(p));
    }

    public static void codificar(PacoteSync s, PacketBuffer b) {
        b.writeLong(s.ki); b.writeLong(s.kiMax); b.writeLong(s.tp);
        b.writeInt(s.lib); b.writeInt(s.raca); b.writeInt(s.forma); b.writeBoolean(s.carregando); b.writeInt(s.tecnica);
    }

    public static PacoteSync decodificar(PacketBuffer b) {
        return new PacoteSync(b.readLong(), b.readLong(), b.readLong(), b.readInt(), b.readInt(), b.readInt(), b.readBoolean(), b.readInt());
    }

    public static void tratar(PacoteSync s, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClienteEstado.atualizar(s.ki, s.kiMax, s.tp, s.lib, s.raca, s.forma, s.carregando, s.tecnica));
        ctx.get().setPacketHandled(true);
    }
}
