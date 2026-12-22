package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;

import java.util.Objects;

/** Aparencia de um jogador. Fica no NBT do servidor e e copiada para todos os clientes que o enxergam. */
public class Visual {
    public static final int CABELOS = 12, CABELO_PROPRIO = 12, ROSTOS = 5;

    public int raca = -1, forma = -1;
    /** 0 = sem cabelo; 1 a 11 = penteados originais; {@link #CABELO_PROPRIO} = feito no editor (ver mechas). */
    public int cabelo = 1;
    public int rosto = 0;
    public int corPele = 0xF5C6A0, corCabelo = 0x2A201C, corOlhos = 0x202020;
    /** -1 = nunca escolhida. */
    public int corAura = -1;
    /** true = desenha o corpo da raca por cima da skin; false = mantem a skin do jogador. */
    public boolean corpo = true;
    public boolean caudaEnrolada, carregando;
    /** 0 = corpo masculino; 1 a 3 = feminino, por tamanho do busto. */
    public int feminino;
    /** Codigo do cabelo feito no editor (ver {@link Mechas}). */
    public String mechas = "";
    /** Morto: aureola. Fusao: 0 nao, 1 danca, 2 potara, 3 danca que falhou. */
    public boolean morto;
    /** 0 adulto, 1 crianca, 2 jovem, 3 velho (desejos). */
    public int idade;
    /** Poder de luta mostrado pelo scouter. */
    public long poder;
    public int fusao;
    /** Cauda cortada pelo Kami; marca do Babidi na testa. */
    public boolean semCauda, majin;
    /** O que esta nos espacos extras (null = nada). */
    public net.minecraft.item.ItemStack[] espacos;
    /** Estados passageiros, usados pelas poses. */
    public boolean voando, bloqueando, turbo;
    /** Pose da tecnica sendo preparada (Golpe.Lancamento; -1 = nenhuma). */
    public int preparo = -1;

    public Visual copiar() {
        Visual v = new Visual();
        v.raca = raca; v.forma = forma; v.cabelo = cabelo; v.rosto = rosto; v.corPele = corPele; v.corCabelo = corCabelo;
        v.corOlhos = corOlhos; v.corAura = corAura; v.corpo = corpo; v.caudaEnrolada = caudaEnrolada; v.carregando = carregando;
        v.feminino = feminino; v.mechas = mechas; v.morto = morto; v.fusao = fusao; v.idade = idade; v.poder = poder;
        v.semCauda = semCauda; v.majin = majin; v.espacos = espacos; v.voando = voando; v.bloqueando = bloqueando; v.turbo = turbo; v.preparo = preparo;
        return v;
    }

    /** Pele sugerida ao trocar de raca. */
    public static int pelePadrao(Raca r) {
        switch (r) {
            case NAMEKUSEIJIN: return 0x55B040;
            case ARCOSIANO: return 0xEFE6F8;
            case MAJIN: return 0xF2A0C0;
            case KAIOSHIN: return 0xC8A8E0;
            default: return 0xF5C6A0;
        }
    }

    public static boolean temCabelo(int raca) { return raca >= 0 && raca <= Raca.MEIO_SAIYAJIN.ordinal() || raca >= Raca.ANDROIDE.ordinal(); }
    public static boolean temFeminino(int raca) { return temCabelo(raca) || raca == Raca.MAJIN.ordinal(); }
    public static boolean temCaudaSaiyajin(int raca) { return raca == Raca.SAIYAJIN.ordinal() || raca == Raca.MEIO_SAIYAJIN.ordinal(); }

    /** Garante valores validos (dados vindos do cliente). */
    public void limitar() {
        raca = Math.max(-1, Math.min(Raca.values().length - 1, raca));
        cabelo = Math.max(0, Math.min(CABELOS, cabelo));
        feminino = Math.max(0, Math.min(3, feminino));
        mechas = Mechas.valido(mechas) ? mechas : "";
        rosto = Math.max(0, Math.min(ROSTOS - 1, rosto));
        corPele &= 0xFFFFFF; corCabelo &= 0xFFFFFF; corOlhos &= 0xFFFFFF;
        corAura = corAura < 0 ? -1 : corAura & 0xFFFFFF;
    }

    public static Visual de(PlayerEntity p) {
        Visual v = CoreDados.lerVisual(p);
        v.carregando = CoreRegras.CARREGANDO.contains(p.getUniqueID());
        v.morto = CoreDados.morto(p);
        v.poder = CoreRegras.poder(p);
        v.semCauda = CoreDados.dados(p).getBoolean("semCauda");
        v.majin = CoreDados.dados(p).getBoolean("majin");
        for (int i = 0; i < Espacos.TAMANHO; i++) {
            net.minecraft.item.ItemStack s = Espacos.ler(p, i);
            if (s.isEmpty()) continue;
            if (v.espacos == null) { v.espacos = new net.minecraft.item.ItemStack[Espacos.TAMANHO]; java.util.Arrays.fill(v.espacos, net.minecraft.item.ItemStack.EMPTY); }
            v.espacos[i] = s;
        }
        Fusao.vestir(p, v);
        v.voando = com.jinryuu.dragonblockc.movimento.Movimento.VOANDO.contains(p.getUniqueID());
        v.bloqueando = com.jinryuu.dragonblockc.movimento.Movimento.bloqueando(p);
        v.preparo = com.jinryuu.dragonblockc.ki.TecnicasKi.preparando(p);
        v.turbo = Ficha.op(p, Ficha.TURBO);
        return v;
    }

    public void escrever(PacketBuffer b) {
        b.writeInt(raca); b.writeInt(forma); b.writeInt(cabelo); b.writeInt(rosto); b.writeInt(corPele); b.writeInt(corCabelo);
        b.writeInt(corOlhos); b.writeInt(corAura); b.writeBoolean(corpo); b.writeBoolean(caudaEnrolada); b.writeBoolean(carregando);
        b.writeInt(feminino); b.writeString(mechas, Mechas.TAMANHO); b.writeBoolean(morto); b.writeInt(fusao); b.writeInt(idade); b.writeLong(poder);
        b.writeBoolean(voando); b.writeBoolean(bloqueando); b.writeBoolean(turbo); b.writeInt(preparo);
        b.writeBoolean(semCauda); b.writeBoolean(majin); b.writeBoolean(espacos != null);
        if (espacos != null) for (net.minecraft.item.ItemStack s : espacos) b.writeItemStack(s);
    }

    public static Visual ler(PacketBuffer b) {
        Visual v = new Visual();
        v.raca = b.readInt(); v.forma = b.readInt(); v.cabelo = b.readInt(); v.rosto = b.readInt(); v.corPele = b.readInt(); v.corCabelo = b.readInt();
        v.corOlhos = b.readInt(); v.corAura = b.readInt(); v.corpo = b.readBoolean(); v.caudaEnrolada = b.readBoolean(); v.carregando = b.readBoolean();
        v.feminino = b.readInt(); v.mechas = b.readString(Mechas.TAMANHO); v.morto = b.readBoolean(); v.fusao = b.readInt(); v.idade = b.readInt(); v.poder = b.readLong();
        v.voando = b.readBoolean(); v.bloqueando = b.readBoolean(); v.turbo = b.readBoolean(); v.preparo = b.readInt();
        v.semCauda = b.readBoolean(); v.majin = b.readBoolean();
        if (b.readBoolean()) { v.espacos = new net.minecraft.item.ItemStack[Espacos.TAMANHO]; for (int i = 0; i < v.espacos.length; i++) v.espacos[i] = b.readItemStack(); }
        return v;
    }

    /** Resumo para saber se algo mudou desde o ultimo envio. */
    public int resumo() {
        int e = 1;
        if (espacos != null) for (net.minecraft.item.ItemStack s : espacos) e = e * 31 + (s.isEmpty() ? 0 : Objects.hash(net.minecraft.item.Item.getIdFromItem(s.getItem()), s.getTag()));
        return Objects.hash(semCauda, majin, e, raca, forma, cabelo, rosto, corPele, corCabelo, corOlhos, corAura, corpo, caudaEnrolada, carregando, voando, bloqueando, turbo, preparo, feminino, mechas, morto, fusao, idade, poder);
    }
}
