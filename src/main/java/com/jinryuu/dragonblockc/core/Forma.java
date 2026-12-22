package com.jinryuu.dragonblockc.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Formas de transformacao por raca (valores aproximados). Requisito = soma dos pontos de atributo. */
public enum Forma {
    KAIOKEN("kaioken", 20, 1.8, 3.0, 0xFF3030, Raca.HUMANO, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ("ssj", 100, 1.6, 0.8, 0xFFE030, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ2("ssj2", 300, 2.2, 1.2, 0xFFF060, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ3("ssj3", 800, 3.0, 2.0, 0xFFD000, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ_BLUE("ssj_blue", 2000, 4.5, 2.5, 0x30B0FF, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    POTENCIAL("potencial", 150, 1.7, 1.0, 0xFFFFFF, Raca.HUMANO),
    MISTICO("mistico", 700, 2.6, 1.4, 0x80D0FF, Raca.HUMANO),
    NAMEK_FORCA("namek_forca", 80, 1.4, 0.8, 0x60FF60, Raca.NAMEKUSEIJIN),
    NAMEK_SUPER("namek_super", 400, 2.2, 1.2, 0xB0FF50, Raca.NAMEKUSEIJIN),
    ARCO_2("arco_2", 100, 1.5, 0.6, 0xC080FF, Raca.ARCOSIANO),
    ARCO_3("arco_3", 300, 2.0, 1.0, 0xC080FF, Raca.ARCOSIANO),
    ARCO_FINAL("arco_final", 700, 2.8, 1.4, 0xFFFFFF, Raca.ARCOSIANO),
    ARCO_DOURADA("arco_dourada", 2000, 4.0, 2.0, 0xFFD040, Raca.ARCOSIANO),
    MAJIN_MAIS("majin_mais", 150, 1.6, 0.8, 0xFF90C0, Raca.MAJIN),
    MAJIN_PURO("majin_puro", 700, 2.6, 1.4, 0xFF60A0, Raca.MAJIN);

    public final String id;
    public final long limiar;
    public final double mult;
    /** Consumo de ki em % do ki maximo por segundo. */
    public final double consumo;
    public final int cor;
    private final Set<Raca> racas = EnumSet.noneOf(Raca.class);

    Forma(String id, long limiar, double mult, double consumo, int cor, Raca... racas) {
        this.id = id; this.limiar = limiar; this.mult = mult; this.consumo = consumo; this.cor = cor;
        this.racas.addAll(Arrays.asList(racas));
    }

    public static List<Forma> da(Raca raca) {
        List<Forma> l = new ArrayList<>();
        for (Forma f : values()) if (f.racas.contains(raca)) l.add(f);
        return l;
    }

    public static Forma porOrdinal(int o) {
        return (o >= 0 && o < values().length) ? values()[o] : null;
    }
}
