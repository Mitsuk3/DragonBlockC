package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.Desejo;
import com.jinryuu.dragonblockc.DragaoEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: desejo escolhido (cor = cor da aura ou planeta). */
public class PacoteDesejo {
    private final int entidade, desejo, cor;
    /** UUID de quem deve reviver, ou vazio. */
    private final String quem;

    public PacoteDesejo(int entidade, int desejo, int cor, String quem) { this.entidade = entidade; this.desejo = desejo; this.cor = cor; this.quem = quem; }

    public static void codificar(PacoteDesejo p, PacketBuffer b) { b.writeInt(p.entidade); b.writeInt(p.desejo); b.writeInt(p.cor); b.writeString(p.quem, 40); }
    public static PacoteDesejo decodificar(PacketBuffer b) { return new PacoteDesejo(b.readInt(), b.readInt(), b.readInt(), b.readString(40)); }

    public static void tratar(PacoteDesejo p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null) return;
            Entity e = j.world.getEntityByID(p.entidade);
            if (e instanceof DragaoEntity) ((DragaoEntity) e).conceder(j, Desejo.porOrdinal(p.desejo), p.cor, p.quem);
        });
        ctx.get().setPacketHandled(true);
    }
}
