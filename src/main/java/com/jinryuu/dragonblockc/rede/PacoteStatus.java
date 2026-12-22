package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Fusao;
import com.jinryuu.dragonblockc.mundo.Gravidade;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

/** Servidor -> cliente: atributos e numeros derivados, para a tela de status. */
public class PacoteStatus {
    /** Seis atributos. */
    public final long[] atributos;
    public final long poder;
    public final double vida, golpe, espirito, defesa, gravidade;

    public PacoteStatus(long[] atributos, long poder, double vida, double golpe, double espirito, double defesa, double gravidade) {
        this.atributos = atributos; this.poder = poder; this.vida = vida; this.golpe = golpe; this.espirito = espirito; this.defesa = defesa; this.gravidade = gravidade;
    }

    public static void enviar(ServerPlayerEntity p) {
        long[] a = new long[CoreDados.ATRIBUTOS.length];
        for (int i = 0; i < a.length; i++) a[i] = CoreDados.attr(p, i) + Fusao.extra(p, i);
        PacoteStatus s = new PacoteStatus(a, CoreRegras.poder(p), p.getMaxHealth(), 1 + CoreRegras.bonusDano(p),
                4 + CoreRegras.efetivo(p, CoreRegras.ESP) * 0.4 * CoreDados.lib(p) / 100.0, 1 - CoreRegras.fatorDefesa(p), Gravidade.tolerancia(p));
        Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), s);
    }

    public static void codificar(PacoteStatus s, PacketBuffer b) {
        for (long a : s.atributos) b.writeLong(a);
        b.writeLong(s.poder); b.writeDouble(s.vida); b.writeDouble(s.golpe); b.writeDouble(s.espirito); b.writeDouble(s.defesa); b.writeDouble(s.gravidade);
    }

    public static PacoteStatus decodificar(PacketBuffer b) {
        long[] a = new long[CoreDados.ATRIBUTOS.length];
        for (int i = 0; i < a.length; i++) a[i] = b.readLong();
        return new PacoteStatus(a, b.readLong(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble());
    }

    public static void tratar(PacoteStatus s, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClienteEstado.status = s);
        ctx.get().setPacketHandled(true);
    }
}
