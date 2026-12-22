package com.jinryuu.dragonblockc.core;

/** Racas do JRMCore. Multiplicadores por atributo: FOR, DES, CON, VON, MEN, ESP (valores aproximados). */
public enum Raca {
    HUMANO("humano", new double[]{1.0, 1.0, 1.0, 1.0, 1.0, 1.0}),
    SAIYAJIN("saiyajin", new double[]{1.3, 1.0, 1.1, 0.9, 0.8, 1.0}),
    MEIO_SAIYAJIN("meio-saiyajin", new double[]{1.1, 1.0, 1.0, 1.2, 1.0, 1.2}),
    NAMEKUSEIJIN("namekuseijin", new double[]{0.9, 0.9, 1.3, 1.2, 1.2, 1.0}),
    ARCOSIANO("arcosiano", new double[]{1.1, 1.3, 1.0, 1.0, 1.0, 1.2}),
    MAJIN("majin", new double[]{1.0, 0.8, 1.4, 0.9, 0.8, 1.3}),
    // Etapa 10: racas novas, que o original nao tem.
    ANDROIDE("androide", new double[]{1.2, 1.1, 1.2, 1.2, 0.9, 0.9}),
    KAIOSHIN("kaioshin", new double[]{0.8, 1.0, 0.9, 1.3, 1.4, 1.3});

    public final String chave;
    public final double[] mult;

    Raca(String chave, double[] mult) { this.chave = chave; this.mult = mult; }

    public static Raca porIndice(int i) {
        Raca[] v = values();
        return (i >= 0 && i < v.length) ? v[i] : HUMANO;
    }
}
