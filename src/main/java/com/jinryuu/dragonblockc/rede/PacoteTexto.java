package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.client.Efeitos;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

/** Servidor -> cliente: titulo de capitulo/lugar ou fala com legenda. Os textos sao chaves de idioma. */
public class PacoteTexto {
    private final boolean fala;
    private final String cima, baixo;

    public PacoteTexto(boolean fala, String cima, String baixo) { this.fala = fala; this.cima = cima; this.baixo = baixo; }

    public static void codificar(PacoteTexto p, PacketBuffer b) { b.writeBoolean(p.fala); b.writeString(p.cima, 256); b.writeString(p.baixo, 256); }
    public static PacoteTexto decodificar(PacketBuffer b) { return new PacoteTexto(b.readBoolean(), b.readString(256), b.readString(256)); }

    public static void tratar(PacoteTexto p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> Efeitos.texto(p.fala, p.cima, p.baixo)));
        ctx.get().setPacketHandled(true);
    }

    public static void titulo(ServerPlayerEntity p, String cima, String baixo) { enviar(p, new PacoteTexto(false, cima, baixo)); }
    public static void fala(ServerPlayerEntity p, String quem, String texto) { enviar(p, new PacoteTexto(true, quem, texto)); }
    private static void enviar(ServerPlayerEntity p, PacoteTexto t) { Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), t); }
}
