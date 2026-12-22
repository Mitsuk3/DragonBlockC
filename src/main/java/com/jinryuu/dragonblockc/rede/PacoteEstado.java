package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: a ficha completa (ver core.Ficha). So e enviada quando algo muda. */
public class PacoteEstado {
    private final CompoundNBT n;
    public PacoteEstado(CompoundNBT n) { this.n = n; }
    public static void codificar(PacoteEstado p, PacketBuffer b) { b.writeCompoundTag(p.n); }
    public static PacoteEstado decodificar(PacketBuffer b) { return new PacoteEstado(b.readCompoundTag()); }
    public static void tratar(PacoteEstado p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> { if (p.n != null) ClienteEstado.ficha = p.n; });
        ctx.get().setPacketHandled(true);
    }
}
