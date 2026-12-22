package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.ki.Golpe;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.ki.TecnicasProprias;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: salvar, apagar ou escolher uma tecnica criada. */
public class PacoteEditarTecnica {
    public static final int SALVAR = 0, APAGAR = 1, ESCOLHER = 2;
    private final int acao, qual;
    private final CompoundNBT golpe;

    public PacoteEditarTecnica(int acao, int qual, Golpe g) { this(acao, qual, g == null ? new CompoundNBT() : g.nbt()); }
    private PacoteEditarTecnica(int acao, int qual, CompoundNBT n) { this.acao = acao; this.qual = qual; golpe = n; }

    public static void codificar(PacoteEditarTecnica p, PacketBuffer b) { b.writeInt(p.acao); b.writeInt(p.qual); b.writeCompoundTag(p.golpe); }
    public static PacoteEditarTecnica decodificar(PacketBuffer b) { return new PacoteEditarTecnica(b.readInt(), b.readInt(), b.readCompoundTag()); }

    public static void tratar(PacoteEditarTecnica p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity j = ctx.get().getSender();
            if (j == null || !j.isAlive()) return;
            if (p.acao == SALVAR && p.golpe != null) TecnicasProprias.salvar(j, p.qual, Golpe.ler(p.golpe));
            else if (p.acao == APAGAR) TecnicasProprias.apagar(j, p.qual);
            else if (p.acao == ESCOLHER && p.qual >= 0 && p.qual < TecnicasProprias.lista(j).size()) {
                TecnicasKi.escolher(j, TecnicasKi.PROPRIA + p.qual);
                Rede.sincronizar(j);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
