package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.client.SagaCliente;
import com.jinryuu.dragonblockc.saga.SagaServidor;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Nos dois sentidos. Do servidor: progresso. Do cliente: comecar (trilha) ou recomecar a saga principal (trilha -1). */
public class PacoteSaga {
    private final int trilha, principal, raca, progresso, meta;
    private final boolean ativo;

    public PacoteSaga(int trilha, int principal, int raca, int progresso, int meta, boolean ativo) {
        this.trilha = trilha; this.principal = principal; this.raca = raca; this.progresso = progresso; this.meta = meta; this.ativo = ativo;
    }

    public static PacoteSaga comecar(int trilha) { return new PacoteSaga(trilha, 0, 0, 0, 0, false); }

    public static void codificar(PacoteSaga p, PacketBuffer b) {
        b.writeInt(p.trilha); b.writeInt(p.principal); b.writeInt(p.raca); b.writeInt(p.progresso); b.writeInt(p.meta); b.writeBoolean(p.ativo);
    }

    public static PacoteSaga decodificar(PacketBuffer b) {
        return new PacoteSaga(b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readBoolean());
    }

    public static void tratar(PacoteSaga p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j != null) { SagaServidor.comecar(j, p.trilha); return; }
            DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> SagaCliente.atualizar(p.trilha, p.principal, p.raca, p.progresso, p.meta, p.ativo));
        });
        ctx.get().setPacketHandled(true);
    }
}
