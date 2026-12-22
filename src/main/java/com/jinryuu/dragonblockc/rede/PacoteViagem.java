package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.NaveItem;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: planeta escolhido na Nave Espacial. */
public class PacoteViagem {
    private final int destino;

    public PacoteViagem(int destino) { this.destino = destino; }

    public static void codificar(PacoteViagem p, PacketBuffer b) { b.writeInt(p.destino); }
    public static PacoteViagem decodificar(PacketBuffer b) { return new PacoteViagem(b.readInt()); }

    public static void tratar(PacoteViagem p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || !j.isAlive() || p.destino < 0 || p.destino >= ModMundos.PLANETAS) return;
            Item i = j.getHeldItemMainhand().getItem() instanceof NaveItem ? j.getHeldItemMainhand().getItem() : j.getHeldItemOffhand().getItem();
            // A nave na mao e o uso ha menos de um minuto valem como passagem; do Outro Mundo e do Reino Nulo ela nao sai.
            if (!(i instanceof NaveItem) || !CoreDados.emRecarga(j, "nave") || ModMundos.ehAlem(j.world) || ModMundos.ehTempo(j.world) || ModMundos.ehNulo(j.world)) return;
            CoreDados.iniciarRecarga(j, "nave", 0);
            ModMundos.agendarPlaneta(j, p.destino);
        });
        ctx.get().setPacketHandled(true);
    }
}
