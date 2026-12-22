package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: personagem criado ou editado na tela. A raca so muda na primeira vez (ou para administradores). */
public class PacotePersonagem {
    private final Visual visual;

    public PacotePersonagem(Visual visual) { this.visual = visual; }

    public static void codificar(PacotePersonagem p, PacketBuffer b) { p.visual.escrever(b); }
    public static PacotePersonagem decodificar(PacketBuffer b) { return new PacotePersonagem(Visual.ler(b)); }

    public static void tratar(PacotePersonagem p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null) return;
            Visual v = p.visual;
            v.limitar();
            if (v.raca < 0 || com.jinryuu.dragonblockc.core.Fusao.ativa(j)) return; // fundido, as cores sao de dois
            boolean nova = !CoreDados.racaEscolhida(j);
            if ((nova || j.hasPermissionLevel(2)) && v.raca != CoreDados.raca(j)) {
                CoreDados.setRaca(j, v.raca);
                CoreDados.setForma(j, -1);
                net.minecraft.nbt.CompoundNBT r = CoreDados.dados(j).getCompound("reencarna"); // o que sobrou da vida anterior
                for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) if (nova) CoreDados.setAttr(j, i, CoreDados.attr(j, i) + r.getLong("a" + i));
                CoreDados.dados(j).remove("reencarna");
                CoreRegras.aplicarVida(j);
                CoreDados.setKi(j, CoreRegras.kiMax(j));
            }
            CoreDados.gravarVisual(j, v);
            if (nova) j.setHealth(j.getMaxHealth());
            Rede.sincronizar(j);
            Rede.enviarVisual(j);
        });
        ctx.get().setPacketHandled(true);
    }
}
