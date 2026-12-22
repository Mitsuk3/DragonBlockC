package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.Desejo;
import com.jinryuu.dragonblockc.DragaoEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: desejo escolhido (a cor so vale para o desejo de cor da aura). */
public class PacoteDesejo {
    private final int entidade, desejo, cor;

    public PacoteDesejo(int entidade, int desejo, int cor) { this.entidade = entidade; this.desejo = desejo; this.cor = cor; }

    public static void codificar(PacoteDesejo p, PacketBuffer b) { b.writeInt(p.entidade); b.writeInt(p.desejo); b.writeInt(p.cor); }
    public static PacoteDesejo decodificar(PacketBuffer b) { return new PacoteDesejo(b.readInt(), b.readInt(), b.readInt()); }

    public static void tratar(PacoteDesejo p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null) return;
            Entity e = j.world.getEntityByID(p.entidade);
            if (e instanceof DragaoEntity) ((DragaoEntity) e).conceder(j, Desejo.porOrdinal(p.desejo), p.cor);
        });
        ctx.get().setPacketHandled(true);
    }
}
