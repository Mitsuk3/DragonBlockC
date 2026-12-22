package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.client.TelaMestre;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

/** Servidor -> cliente: abre (ou atualiza) a janela de conversa de um NPC. */
public class PacoteConversa {
    /** Bits de 'sinais'. */
    public static final int SENZU = 1, TREINO = 2, DESPERTAR = 4, MAJIN = 8, SEM_CAUDA = 16, TEM_CAUDA = 32, NUVEM = 64, FORA = 128, REENCARNAR = 256;
    /** Chaves de idioma do nome e da fala; fala vazia = a saudacao do mestre. */
    private final String nome, fala;
    /** Ordinal de core.Mestre, ou -1 para quem so conversa. */
    private final int mestre, sinais, espera;

    public PacoteConversa(String nome, String fala, int mestre, int sinais, int espera) { this.nome = nome; this.fala = fala; this.mestre = mestre; this.sinais = sinais; this.espera = espera; }

    public static void codificar(PacoteConversa p, PacketBuffer b) { b.writeString(p.nome, 256); b.writeString(p.fala, 256); b.writeByte(p.mestre); b.writeInt(p.sinais); b.writeInt(p.espera); }
    public static PacoteConversa decodificar(PacketBuffer b) { return new PacoteConversa(b.readString(256), b.readString(256), b.readByte(), b.readInt(), b.readInt()); }

    public static void tratar(PacoteConversa p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> TelaMestre.receber(p.nome, p.fala, p.mestre, p.sinais, p.espera)));
        ctx.get().setPacketHandled(true);
    }

    public static void enviar(ServerPlayerEntity p, String nome, String fala, int mestre, int sinais, int espera) {
        Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), new PacoteConversa(nome, fala, mestre, sinais, espera));
    }
    public static void dizer(ServerPlayerEntity p, String nome, String fala) { enviar(p, nome, fala, -1, 0, 0); }
}
