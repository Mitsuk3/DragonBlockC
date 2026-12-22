package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.core.Raca;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Capitulos da historia. A saga principal segue os 39 capitulos do mod original; o Caminho da Raca e novo, um para cada raca.
 * Textos em dragonblockc.saga.&lt;id&gt;.titulo / .texto / .objetivo.
 */
public class Capitulo {
    public enum Tipo { LUTA, BIOMA, VIAGEM, FORMA, CONVERSA, TREINO }
    public enum Lugar { TERRA, NAMEK, QUALQUER }

    public final String id;
    public final Tipo tipo;
    public final Lugar lugar;
    /** LUTA: cada onda aparece quando a anterior acaba. CONVERSA: um unico NPC. */
    public final List<String[]> ondas;
    /** FORMA: nivel da transformacao (vale para qualquer raca). TREINO: TP a juntar. Senao, numero de inimigos. */
    public final int meta;
    /** BIOMA: nome da categoria do bioma. */
    public final String bioma;
    public final double vida, dano;
    public final long premio;

    private Capitulo(String id, Tipo tipo, Lugar lugar, List<String[]> ondas, int meta, String bioma, double vida, double dano, long premio) {
        this.id = id; this.tipo = tipo; this.lugar = lugar; this.ondas = ondas; this.meta = meta; this.bioma = bioma;
        this.vida = vida; this.dano = dano; this.premio = premio;
    }

    private static Capitulo luta(String id, Lugar l, double vida, double dano, long premio, String... ondas) {
        List<String[]> o = new ArrayList<>();
        int n = 0;
        for (String s : ondas) { String[] q = s.split(" "); o.add(q); n += q.length; }
        return new Capitulo(id, Tipo.LUTA, l, o, n, null, vida, dano, premio);
    }
    private static Capitulo bioma(String id, String categoria, long premio) { return new Capitulo(id, Tipo.BIOMA, Lugar.TERRA, Collections.emptyList(), 1, categoria, 0, 0, premio); }
    private static Capitulo viagem(String id, Lugar l, long premio) { return new Capitulo(id, Tipo.VIAGEM, l, Collections.emptyList(), 1, null, 0, 0, premio); }
    private static Capitulo forma(String id, int nivel, long premio) { return new Capitulo(id, Tipo.FORMA, Lugar.QUALQUER, Collections.emptyList(), nivel, null, 0, 0, premio); }
    private static Capitulo treino(String id, int tp, long premio) { return new Capitulo(id, Tipo.TREINO, Lugar.QUALQUER, Collections.emptyList(), tp, null, 0, 0, premio); }
    private static Capitulo conversa(String id, String npc, long premio) {
        return new Capitulo(id, Tipo.CONVERSA, Lugar.TERRA, Collections.singletonList(new String[]{npc}), 1, null, 0, 0, premio);
    }

    private static final String SAIBA = "saibaiman saibaiman saibaiman", SOLD = "soldier1 soldier2 soldier3";

    /** Vida e dano sao o minimo: SagaServidor aumenta conforme o poder do jogador, para a luta nunca ser de um golpe so. */
    public static final List<Capitulo> PRINCIPAL = Collections.unmodifiableList(Arrays.asList(
            luta("p1", Lugar.TERRA, 24, 3, 40, SAIBA, SAIBA),
            luta("p2", Lugar.TERRA, 90, 5, 120, "raditz"),
            luta("p3", Lugar.TERRA, 32, 4, 100, SAIBA + " saibaiman", SAIBA + " saibaiman", SAIBA + " saibaiman"),
            luta("p4", Lugar.TERRA, 170, 7, 300, "nappa", "vegeta"),
            viagem("p5", Lugar.NAMEK, 100),
            luta("p6", Lugar.NAMEK, 60, 6, 200, SOLD, SOLD, SOLD, SOLD),
            luta("p7", Lugar.NAMEK, 260, 9, 250, "cui"),
            luta("p8", Lugar.NAMEK, 320, 10, 300, "dodoria"),
            luta("p9", Lugar.NAMEK, 340, 11, 400, "zarbon", "zarbon2"),
            luta("p10", Lugar.NAMEK, 360, 12, 900, "guldo recoome", "jeice burter", "ginyu"),
            luta("p11", Lugar.NAMEK, 520, 15, 2000, "freeza1", "freeza2", "freeza3", "freeza5", "freeza6"),
            viagem("p12", Lugar.TERRA, 200),
            bioma("p13", "PLAINS", 200),
            luta("p14", Lugar.TERRA, 140, 12, 500, SOLD, SOLD),
            luta("p15", Lugar.TERRA, 800, 18, 1500, "freezam", "kcold"),
            forma("p16", 2, 1000),
            conversa("p17", "kami", 300),
            bioma("p18", "EXTREME_HILLS", 300),
            luta("p19", Lugar.TERRA, 950, 20, 1800, "c19", "c20"),
            treino("p20", 1500, 1000),
            bioma("p21", "PLAINS", 300),
            luta("p22", Lugar.TERRA, 1200, 23, 2000, "c18"),
            luta("p23", Lugar.TERRA, 1500, 26, 2500, "cell1"),
            bioma("p24", "EXTREME_HILLS", 400),
            luta("p25", Lugar.TERRA, 1700, 28, 3000, "c17", "c16"),
            luta("p26", Lugar.TERRA, 2200, 32, 3500, "cell2"),
            forma("p27", 3, 2500),
            bioma("p28", "PLAINS", 500),
            luta("p29", Lugar.TERRA, 3000, 38, 6000, "celljr celljr celljr", "cell3"),
            bioma("p30", "PLAINS", 600),
            luta("p31", Lugar.TERRA, 3200, 40, 4000, "puipui"),
            luta("p32", Lugar.TERRA, 3600, 42, 4500, "yakon"),
            luta("p33", Lugar.TERRA, 4200, 46, 5500, "darbura"),
            luta("p34", Lugar.TERRA, 5000, 50, 6500, "fatmajinbuu"),
            forma("p35", 4, 5000),
            luta("p36", Lugar.TERRA, 6000, 55, 7500, "fatmajinbuu"),
            bioma("p37", "PLAINS", 1000),
            luta("p38", Lugar.TERRA, 7500, 62, 15000, "supermajinbuu", "kidmajinbuu")));

    public static List<Capitulo> daRaca(int raca) {
        switch (Raca.porIndice(raca)) {
            case SAIYAJIN: return SAIYAJIN;
            case MEIO_SAIYAJIN: return MEIO;
            case NAMEKUSEIJIN: return NAMEK;
            case ARCOSIANO: return ARCO;
            case MAJIN: return MAJIN;
            default: return HUMANO;
        }
    }

    private static final List<Capitulo> HUMANO = Arrays.asList(
            luta("humano1", Lugar.TERRA, 80, 5, 200, "yamcha1", "krillin"),
            luta("humano2", Lugar.TERRA, 260, 10, 700, "tien_shinhan chiaotzu_a"),
            forma("humano3", 3, 800),
            luta("humano4", Lugar.TERRA, 900, 20, 2500, "roshi_super"));
    private static final List<Capitulo> SAIYAJIN = Arrays.asList(
            luta("saiyajin1", Lugar.TERRA, 90, 5, 200, "saiyan01 saiyan02"),
            luta("saiyajin2", Lugar.TERRA, 320, 11, 700, "nappa raditz"),
            forma("saiyajin3", 3, 800),
            luta("saiyajin4", Lugar.TERRA, 1100, 22, 2500, "vegeta2", "gokublackrose"));
    private static final List<Capitulo> MEIO = Arrays.asList(
            treino("meio1", 300, 200),
            luta("meio2", Lugar.TERRA, 300, 11, 700, "trunks1", "trunks1_ssj"),
            forma("meio3", 4, 800),
            luta("meio4", Lugar.TERRA, 1100, 22, 2500, "celljr celljr celljr celljr", "gohan2_ssj"));
    private static final List<Capitulo> NAMEK = Arrays.asList(
            viagem("namek1", Lugar.NAMEK, 200),
            luta("namek2", Lugar.NAMEK, 160, 9, 700, SOLD, SOLD, "dodoria"),
            forma("namek3", 2, 800),
            luta("namek4", Lugar.QUALQUER, 1100, 22, 2500, "piccolo1"));
    private static final List<Capitulo> ARCO = Arrays.asList(
            luta("arco1", Lugar.QUALQUER, 60, 5, 200, SOLD, SOLD),
            luta("arco2", Lugar.QUALQUER, 280, 11, 700, "ginyu", "zarbon2"),
            forma("arco3", 3, 800),
            luta("arco4", Lugar.QUALQUER, 1100, 22, 2500, "kcold", "freeza7"));
    private static final List<Capitulo> MAJIN = Arrays.asList(
            treino("majin1", 300, 200),
            luta("majin2", Lugar.TERRA, 300, 11, 700, "babidi", "darbura"),
            forma("majin3", 3, 800),
            luta("majin4", Lugar.TERRA, 1100, 22, 2500, "evilmajinbuu", "supermajinbuu_buffed"));
}
