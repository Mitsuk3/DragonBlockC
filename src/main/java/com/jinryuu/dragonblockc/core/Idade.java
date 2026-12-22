package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;

/** Idade do corpo, mudada pelos desejos do dragao (no original vinha do mod Years C). */
public class Idade {
    public static final int ADULTO = 0, CRIANCA = 1, JOVEM = 2, VELHO = 3;

    public static float tamanho(int idade) { return idade == CRIANCA ? 0.62f : idade == JOVEM ? 0.86f : idade == VELHO ? 0.96f : 1; }

    /** Crianca e agil e fraca; jovem e equilibrado; velho perde corpo e ganha tecnica. */
    static double fator(PlayerEntity p, int atributo) {
        switch (CoreDados.dados(p).getInt("idade")) {
            case CRIANCA: return atributo == CoreRegras.DES ? 1.2 : atributo == CoreRegras.FOR || atributo == CoreRegras.CON ? 0.9 : 1;
            case JOVEM: return atributo == CoreRegras.DES || atributo == CoreRegras.FOR ? 1.05 : atributo == CoreRegras.MEN ? 0.95 : 1;
            case VELHO: return atributo == CoreRegras.ESP || atributo == CoreRegras.MEN ? 1.15 : atributo == CoreRegras.FOR || atributo == CoreRegras.DES ? 0.92 : 1;
            default: return 1;
        }
    }
}
