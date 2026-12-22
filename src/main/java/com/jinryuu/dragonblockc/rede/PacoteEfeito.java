package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.client.Efeitos;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

/** Servidor -> cliente: tremor de tela, numeros de dano, animacoes e cenas. */
public class PacoteEfeito {
    /** TREMOR: a = forca, b = ticks. DANO: a = valor, b = 1 se foi ki. DASH: a = lado, b = frente. GOLPE: a = numero do golpe. CENA: a = forma, b = duracao (0 encerra). MUSICA: a = 1 liga. DANCA: a = lado, b = duracao. */
    public static final int TREMOR = 0, DANO = 1, DASH = 2, GOLPE = 3, CENA = 4, MUSICA = 5, DANCA = 6;
    private final int tipo, entidade;
    private final float a, b;

    public PacoteEfeito(int tipo, int entidade, float a, float b) { this.tipo = tipo; this.entidade = entidade; this.a = a; this.b = b; }

    public static void codificar(PacoteEfeito p, PacketBuffer x) { x.writeInt(p.tipo); x.writeInt(p.entidade); x.writeFloat(p.a); x.writeFloat(p.b); }
    public static PacoteEfeito decodificar(PacketBuffer x) { return new PacoteEfeito(x.readInt(), x.readInt(), x.readFloat(), x.readFloat()); }

    public static void tratar(PacoteEfeito p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> Efeitos.receber(p.tipo, p.entidade, p.a, p.b)));
        ctx.get().setPacketHandled(true);
    }

    /** Para quem enxerga a entidade, inclusive ela mesma se for jogador. */
    public static void paraTodos(Entity e, int tipo, float a, float b) {
        Rede.CANAL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> e), new PacoteEfeito(tipo, e.getEntityId(), a, b));
    }

    /** Tremor que enfraquece com a distancia. */
    public static void tremor(Entity origem, double x, double y, double z, double alcance, float forca, int ticks) {
        for (net.minecraft.entity.player.PlayerEntity j : origem.world.getPlayers()) {
            double d = Math.sqrt(j.getDistanceSq(x, y, z));
            if (d > alcance || !(j instanceof net.minecraft.entity.player.ServerPlayerEntity)) continue;
            float f = (float) (forca * (1 - d / alcance));
            Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> (net.minecraft.entity.player.ServerPlayerEntity) j), new PacoteEfeito(TREMOR, j.getEntityId(), f, ticks));
        }
    }
}
