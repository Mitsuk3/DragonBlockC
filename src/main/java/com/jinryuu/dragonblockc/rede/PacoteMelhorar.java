package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: gastar TP num atributo. atributo -1 so pede os numeros; quantidade 0 = o maximo que o TP paga. */
public class PacoteMelhorar {
    private final int atributo;
    private final long quantidade;

    public PacoteMelhorar(int atributo, long quantidade) { this.atributo = atributo; this.quantidade = quantidade; }

    public static void codificar(PacoteMelhorar p, PacketBuffer b) { b.writeInt(p.atributo); b.writeLong(p.quantidade); }
    public static PacoteMelhorar decodificar(PacketBuffer b) { return new PacoteMelhorar(b.readInt(), b.readLong()); }

    public static void tratar(PacoteMelhorar p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || !CoreDados.racaEscolhida(j)) return;
            if (p.atributo >= 0 && p.atributo < CoreDados.ATRIBUTOS.length && p.quantidade >= 0) {
                long atual = CoreDados.attr(j, p.atributo), tp = CoreDados.tp(j);
                long q = p.quantidade == 0 ? CoreRegras.maximoPagavel(atual, tp) : p.quantidade, custo = CoreRegras.custoMelhoria(atual, q);
                if (q > 0 && custo <= tp && atual + q > 0) {
                    CoreDados.setTp(j, tp - custo);
                    CoreDados.setAttr(j, p.atributo, atual + q);
                    CoreRegras.aplicarVida(j);
                    Rede.sincronizar(j);
                }
            }
            PacoteStatus.enviar(j);
        });
        ctx.get().setPacketHandled(true);
    }
}
