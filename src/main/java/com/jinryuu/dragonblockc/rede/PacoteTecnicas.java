package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.ki.Golpe;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Servidor -> cliente: as tecnicas que o proprio jogador criou. */
public class PacoteTecnicas {
    private final ListNBT lista;

    public PacoteTecnicas(ListNBT lista) { this.lista = lista; }

    public static void codificar(PacoteTecnicas p, PacketBuffer b) {
        CompoundNBT n = new CompoundNBT();
        n.put("l", p.lista);
        b.writeCompoundTag(n);
    }
    public static PacoteTecnicas decodificar(PacketBuffer b) { return new PacoteTecnicas(b.readCompoundTag().getList("l", 10)); }

    public static void tratar(PacoteTecnicas p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            List<Golpe> l = new ArrayList<>();
            for (int i = 0; i < p.lista.size(); i++) l.add(Golpe.ler(p.lista.getCompound(i)));
            ClienteEstado.tecnicas = l;
        });
        ctx.get().setPacketHandled(true);
    }
}
