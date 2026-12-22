package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;

import java.util.Objects;

/** Aparencia de um jogador. Fica no NBT do servidor e e copiada para todos os clientes que o enxergam. */
public class Visual {
    public static final int CABELOS = 11, ROSTOS = 5;

    public int raca = -1, forma = -1;
    /** 0 = sem cabelo; 1 a {@link #CABELOS} = penteados originais. */
    public int cabelo = 1;
    public int rosto = 0;
    public int corPele = 0xF5C6A0, corCabelo = 0x2A201C, corOlhos = 0x202020;
    /** -1 = nunca escolhida. */
    public int corAura = -1;
    /** true = desenha o corpo da raca por cima da skin; false = mantem a skin do jogador. */
    public boolean corpo = true;
    public boolean caudaEnrolada, carregando;

    public Visual copiar() {
        Visual v = new Visual();
        v.raca = raca; v.forma = forma; v.cabelo = cabelo; v.rosto = rosto; v.corPele = corPele; v.corCabelo = corCabelo;
        v.corOlhos = corOlhos; v.corAura = corAura; v.corpo = corpo; v.caudaEnrolada = caudaEnrolada; v.carregando = carregando;
        return v;
    }

    /** Pele sugerida ao trocar de raca. */
    public static int pelePadrao(Raca r) {
        switch (r) {
            case NAMEKUSEIJIN: return 0x55B040;
            case ARCOSIANO: return 0xEFE6F8;
            case MAJIN: return 0xF2A0C0;
            default: return 0xF5C6A0;
        }
    }

    public static boolean temCabelo(int raca) { return raca >= 0 && raca <= Raca.MEIO_SAIYAJIN.ordinal(); }
    public static boolean temCaudaSaiyajin(int raca) { return raca == Raca.SAIYAJIN.ordinal() || raca == Raca.MEIO_SAIYAJIN.ordinal(); }

    /** Garante valores validos (dados vindos do cliente). */
    public void limitar() {
        raca = Math.max(-1, Math.min(Raca.values().length - 1, raca));
        cabelo = Math.max(0, Math.min(CABELOS, cabelo));
        rosto = Math.max(0, Math.min(ROSTOS - 1, rosto));
        corPele &= 0xFFFFFF; corCabelo &= 0xFFFFFF; corOlhos &= 0xFFFFFF;
        corAura = corAura < 0 ? -1 : corAura & 0xFFFFFF;
    }

    public static Visual de(PlayerEntity p) {
        Visual v = CoreDados.lerVisual(p);
        v.carregando = CoreRegras.CARREGANDO.contains(p.getUniqueID());
        return v;
    }

    public void escrever(PacketBuffer b) {
        b.writeInt(raca); b.writeInt(forma); b.writeInt(cabelo); b.writeInt(rosto); b.writeInt(corPele); b.writeInt(corCabelo);
        b.writeInt(corOlhos); b.writeInt(corAura); b.writeBoolean(corpo); b.writeBoolean(caudaEnrolada); b.writeBoolean(carregando);
    }

    public static Visual ler(PacketBuffer b) {
        Visual v = new Visual();
        v.raca = b.readInt(); v.forma = b.readInt(); v.cabelo = b.readInt(); v.rosto = b.readInt(); v.corPele = b.readInt(); v.corCabelo = b.readInt();
        v.corOlhos = b.readInt(); v.corAura = b.readInt(); v.corpo = b.readBoolean(); v.caudaEnrolada = b.readBoolean(); v.carregando = b.readBoolean();
        return v;
    }

    /** Resumo para saber se algo mudou desde o ultimo envio. */
    public int resumo() {
        return Objects.hash(raca, forma, cabelo, rosto, corPele, corCabelo, corOlhos, corAura, corpo, caudaEnrolada, carregando);
    }
}
