package com.jinryuu.dragonblockc.core;

/** Copia, no cliente, dos dados do jogador enviados pelo servidor (usada pelo HUD). */
public class ClienteEstado {
    public static long ki, kiMax, tp;
    public static int lib = 100, raca = -1, forma = -1;
    public static boolean carregando;

    public static void atualizar(long ki, long kiMax, long tp, int lib, int raca, int forma, boolean carregando) {
        ClienteEstado.ki = ki; ClienteEstado.kiMax = kiMax; ClienteEstado.tp = tp;
        ClienteEstado.lib = lib; ClienteEstado.raca = raca; ClienteEstado.forma = forma; ClienteEstado.carregando = carregando;
    }
}
