package com.jinryuu.dragonblockc.core;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Copia, no cliente, dos dados do jogador enviados pelo servidor (usada pelo HUD). */
public class ClienteEstado {
    public static long ki, kiMax, tp;
    public static int lib = 100, raca = -1, forma = -1;
    public static boolean carregando;
    public static int tecnica, recargaRacial;
    /** Multiplicador da velocidade de voo e maestria da forma atual (0 a 100). */
    public static float velocidade = 1, maestria;
    /** true depois do primeiro pacote do servidor (antes disso raca = -1 nao quer dizer nada). */
    public static boolean recebido;
    /** Tecnicas criadas pelo proprio jogador e numeros da tela de status (null ate chegarem). */
    public static java.util.List<com.jinryuu.dragonblockc.ki.Golpe> tecnicas = new java.util.ArrayList<>();
    public static com.jinryuu.dragonblockc.rede.PacoteStatus status;
    /** Ficha enviada pelo servidor (ver Ficha.paraCliente). */
    public static net.minecraft.nbt.CompoundNBT ficha = new net.minecraft.nbt.CompoundNBT();
    public static int hab(Habilidade h) { byte[] b = ficha.getByteArray("hab"); return h.ordinal() < b.length ? b[h.ordinal()] : 0; }
    public static long menteLivre() { return ficha.getLong("mente") - Habilidade.menteUsada(raca, ClienteEstado::hab); }
    public static boolean op(int bit) { return (ficha.getInt("op") >> bit & 1) != 0; }
    public static final Map<UUID, Visual> VISUAIS = new HashMap<>();

    /** Ao sair do mundo. */
    public static void limpar() { recebido = false; raca = -1; forma = -1; tecnica = 0; carregando = false; VISUAIS.clear(); tecnicas = new java.util.ArrayList<>(); status = null; ficha = new net.minecraft.nbt.CompoundNBT(); }

    public static void atualizar(long ki, long kiMax, long tp, int lib, int raca, int forma, boolean carregando, int tecnica, int recarga, float velocidade, float maestria) {
        recargaRacial = recarga; ClienteEstado.velocidade = velocidade; ClienteEstado.maestria = maestria;
        recebido = true; ClienteEstado.tecnica = tecnica;
        ClienteEstado.ki = ki; ClienteEstado.kiMax = kiMax; ClienteEstado.tp = tp;
        ClienteEstado.lib = lib; ClienteEstado.raca = raca; ClienteEstado.forma = forma; ClienteEstado.carregando = carregando;
    }
}
