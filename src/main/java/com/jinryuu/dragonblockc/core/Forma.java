package com.jinryuu.dragonblockc.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Formas de transformacao por raca (valores aproximados). Quem libera e a habilidade racial, como no original; o limiar so ordena a lista. */
public enum Forma {
    KAIOKEN("kaioken", 20, 1.35, 3.0, 0xFF3030, Raca.HUMANO, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN, Raca.NAMEKUSEIJIN, Raca.ARCOSIANO, Raca.MAJIN, Raca.ANDROIDE, Raca.KAIOSHIN),
    SSJ("ssj", 100, 1.7, 0.8, 0xFFE030, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ2("ssj2", 300, 2.2, 1.2, 0xFFF060, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ3("ssj3", 800, 3.0, 2.0, 0xFFD000, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ_BLUE("ssj_blue", 2000, 4.5, 2.5, 0x30B0FF, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    POTENCIAL("potencial", 150, 1.7, 1.0, 0xFFFFFF, Raca.HUMANO),
    MISTICO("mistico", 700, 2.6, 1.4, 0x80D0FF, Raca.HUMANO, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN, Raca.NAMEKUSEIJIN, Raca.ARCOSIANO, Raca.MAJIN, Raca.ANDROIDE, Raca.KAIOSHIN),
    NAMEK_FORCA("namek_forca", 80, 1.4, 0.8, 0x60FF60, Raca.NAMEKUSEIJIN),
    NAMEK_SUPER("namek_super", 400, 2.2, 1.2, 0xB0FF50, Raca.NAMEKUSEIJIN),
    ARCO_2("arco_2", 100, 1.5, 0.6, 0xC080FF, Raca.ARCOSIANO),
    ARCO_3("arco_3", 300, 2.0, 1.0, 0xC080FF, Raca.ARCOSIANO),
    ARCO_FINAL("arco_final", 700, 2.8, 1.4, 0xFFFFFF, Raca.ARCOSIANO),
    ARCO_DOURADA("arco_dourada", 2000, 4.0, 2.0, 0xFFD040, Raca.ARCOSIANO),
    MAJIN_MAIS("majin_mais", 150, 1.6, 0.8, 0xFF90C0, Raca.MAJIN),
    MAJIN_PURO("majin_puro", 700, 2.6, 1.4, 0xFF60A0, Raca.MAJIN),
    // Etapa 7: sempre no fim, porque o numero da forma fica salvo nos mundos.
    KI_TOTAL("ki_total", 1300, 3.4, 1.8, 0xFFF0C0, Raca.HUMANO),
    DIVINO_HUMANO("divino_humano", 2500, 5.0, 2.4, 0xFF4030, Raca.HUMANO),
    FERA("fera", 3500, 6.0, 3.0, 0xD8D0FF, Raca.MEIO_SAIYAJIN),
    NAMEK_ANCESTRAL("namek_ancestral", 1000, 3.2, 1.6, 0x40FFB0, Raca.NAMEKUSEIJIN),
    NAMEK_LARANJA("namek_laranja", 2500, 5.0, 2.4, 0xFF9030, Raca.NAMEKUSEIJIN),
    ARCO_100("arco_100", 1200, 3.4, 2.4, 0xE0B0FF, Raca.ARCOSIANO),
    ARCO_NEGRA("arco_negra", 3500, 6.0, 3.0, 0xA030E0, Raca.ARCOSIANO),
    MAJIN_SUPER("majin_super", 350, 2.1, 1.1, 0xFF70B0, Raca.MAJIN),
    MAJIN_ABSOLUTO("majin_absoluto", 1300, 3.4, 1.8, 0xD040A0, Raca.MAJIN),
    MAJIN_DIVINO("majin_divino", 2500, 5.0, 2.4, 0xFF40FF, Raca.MAJIN),
    // Etapa 8. As duas formas de Oozaru nao pertencem a lista de nenhuma raca: so a lua cheia chega nelas (ver Oozaru).
    SSJ4("ssj4", 1500, 3.9, 1.6, 0xE03050, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    OOZARU("oozaru", 0, 3.0, 0.3, 0x8A5A30),
    OOZARU_DOURADO("oozaru_dourado", 800, 4.5, 0.5, 0xFFD840),
    // Etapa 10.
    SSJ_GOD("ssj_god", 1700, 4.15, 1.6, 0xFF4048, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    ANDROIDE_SOBRECARGA("androide_sobrecarga", 100, 1.6, 0.0, 0x40E0FF, Raca.ANDROIDE),
    ANDROIDE_SUPER("androide_super", 450, 2.4, 0.0, 0x4080FF, Raca.ANDROIDE),
    ANDROIDE_FUSAO("androide_fusao", 1200, 3.6, 0.3, 0xFF9040, Raca.ANDROIDE),
    ANDROIDE_INFINITO("androide_infinito", 2500, 5.0, 0.5, 0xFFF060, Raca.ANDROIDE),
    KAIO_DESPERTAR("kaio_despertar", 150, 1.7, 0.9, 0xC0A0FF, Raca.KAIOSHIN),
    KAIO_RITUAL("kaio_ritual", 600, 2.6, 1.3, 0xFFFFFF, Raca.KAIOSHIN),
    KAIO_LUZ("kaio_luz", 1300, 3.7, 1.8, 0xFFE8A0, Raca.KAIOSHIN),
    KAIO_ROSE("kaio_rose", 2500, 5.0, 2.4, 0xFF60A8, Raca.KAIOSHIN),
    // 0.10.1: os graus do Super Saiyajin que a habilidade racial do original libera nos niveis 2, 3 e 4.
    SSJ_G2("ssj_g2", 140, 1.85, 1.3, 0xFFE030, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ_G3("ssj_g3", 180, 2.05, 2.2, 0xFFE030, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN),
    SSJ_TOTAL("ssj_total", 220, 1.95, 0.3, 0xFFF090, Raca.SAIYAJIN, Raca.MEIO_SAIYAJIN);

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
        l.sort(java.util.Comparator.comparingLong(f -> f.limiar));
        return l;
    }

    /** Posicao da forma na lista da raca, a partir de 1. Usada pela saga, para valer para qualquer raca. */
    public static int nivel(Raca raca, Forma f) {
        if (f == SSJ_G2 || f == SSJ_G3 || f == SSJ_TOTAL) f = SSJ; // os graus contam como Super Saiyajin
        List<Forma> l = da(raca);
        l.removeIf(x -> x == SSJ_G2 || x == SSJ_G3 || x == SSJ_TOTAL);
        if (raca != Raca.HUMANO && raca != Raca.MEIO_SAIYAJIN) l.remove(MISTICO);
        if (raca == Raca.NAMEKUSEIJIN || raca == Raca.ARCOSIANO || raca == Raca.MAJIN || raca == Raca.ANDROIDE) l.remove(KAIOKEN);
        return f == null ? 0 : l.indexOf(f) + 1;
    }

    /** Nivel da habilidade racial que libera a forma. */
    public int racial() {
        switch (this) {
            case SSJ: case POTENCIAL: case NAMEK_FORCA: case ARCO_3: case MAJIN_MAIS: case ANDROIDE_SOBRECARGA: case KAIO_DESPERTAR: return 1;
            case SSJ_G2: case KI_TOTAL: case NAMEK_SUPER: case ARCO_FINAL: case MAJIN_SUPER: case ANDROIDE_SUPER: case KAIO_RITUAL: return 2;
            case SSJ_G3: case ARCO_100: case MAJIN_PURO: return 3;
            case SSJ_TOTAL: case NAMEK_ANCESTRAL: case MAJIN_ABSOLUTO: case ANDROIDE_FUSAO: case KAIO_LUZ: return 4;
            case SSJ2: case DIVINO_HUMANO: case NAMEK_LARANJA: case MAJIN_DIVINO: case ANDROIDE_INFINITO: case KAIO_ROSE: return 5;
            case SSJ3: case ARCO_DOURADA: case ARCO_NEGRA: return 6;
            case SSJ4: case SSJ_GOD: case SSJ_BLUE: case FERA: return 7;
            default: return 0;
        }
    }
    /** Nivel da Forma Divina (Jin e Whis) exigido alem do racial. */
    public int divina() {
        switch (this) {
            case SSJ_GOD: case DIVINO_HUMANO: case NAMEK_LARANJA: case ARCO_NEGRA: case MAJIN_DIVINO: case KAIO_ROSE: return 1;
            case SSJ_BLUE: return 2;
            default: return 0;
        }
    }
    /** Nivel do Potencial Liberado (Senhor Kaioh) exigido. */
    public int mistica() { return this == MISTICO ? 1 : this == FERA ? 5 : 0; }

    /** A habilidade que ainda falta para a forma, ou null. */
    public Habilidade falta(java.util.function.ToIntFunction<Habilidade> nivel) {
        if (this == KAIOKEN && nivel.applyAsInt(Habilidade.KAIOKEN) < 1) return Habilidade.KAIOKEN;
        if (nivel.applyAsInt(Habilidade.RACIAL) < racial()) return Habilidade.RACIAL;
        if (nivel.applyAsInt(Habilidade.DIVINA) < divina()) return Habilidade.DIVINA;
        return nivel.applyAsInt(Habilidade.MISTICA) < mistica() ? Habilidade.MISTICA : null;
    }
    /** O nivel que a habilidade devolvida por falta() precisa ter. */
    public int nivelDe(Habilidade h) { return h == Habilidade.RACIAL ? racial() : h == Habilidade.DIVINA ? divina() : h == Habilidade.MISTICA ? mistica() : 1; }

    /** Fica no caminho da tecla de transformar. Kaioken e Mistico se escolhem no menu X, e o Poder Total ocupa o lugar dos graus. */
    private boolean escada(int racial) { return !(racial >= 1 && (this == KAIOKEN || this == MISTICO)) && !(racial >= 4 && (this == SSJ || this == SSJ_G2 || this == SSJ_G3)); }
    public boolean escada(net.minecraft.entity.player.PlayerEntity p) { return liberada(p) && escada(Habilidade.RACIAL.nivel(p)); }

    public boolean oozaru() { return this == OOZARU || this == OOZARU_DOURADO; }
    public boolean liberada(net.minecraft.entity.player.PlayerEntity p) { return falta(h -> h.nivel(p)) == null && (this != SSJ4 || CoreDados.jaUsou(p, OOZARU_DOURADO)); }

    /** Cor do cabelo durante a forma, ou -1 para manter a do personagem. */
    public int corCabelo() {
        switch (this) {
            case SSJ: case SSJ_G2: case SSJ_G3: case SSJ_TOTAL: case SSJ2: case SSJ3: case SSJ_BLUE: return cor;
            case SSJ_GOD: case DIVINO_HUMANO: return 0xD02840;
            case KAIO_ROSE: return 0xF070B0;
            case ANDROIDE_FUSAO: return 0xF08030;
            case FERA: return 0xE8E8F8;
            case SSJ4: return 0x201418;
            default: return -1;
        }
    }

    /** Cor dos olhos durante a forma, ou -1. */
    public int corOlhos() {
        switch (this) {
            case SSJ: case SSJ_G2: case SSJ_G3: case SSJ_TOTAL: case SSJ2: case SSJ3: return 0x30D0B0;
            case SSJ_BLUE: case ANDROIDE_SUPER: case ANDROIDE_INFINITO: return 0x30A0FF;
            case SSJ_GOD: return 0xE03040;
            case KAIO_ROSE: return 0x909090;
            case KAIO_LUZ: return 0xFFE080;
            case DIVINO_HUMANO: case FERA: case NAMEK_LARANJA: case MAJIN_ABSOLUTO: return 0xE02020;
            case ARCO_NEGRA: return 0xD02060;
            case MAJIN_DIVINO: case SSJ4: return 0xFFE040;
            case OOZARU: case OOZARU_DOURADO: return 0xE02020;
            default: return -1;
        }
    }

    /** Cor da pele durante a forma, ou -1. */
    public int corPele() {
        switch (this) {
            case ARCO_DOURADA: return 0xFFD040;
            case ARCO_NEGRA: return 0x34303C;
            case ANDROIDE_FUSAO: return 0x7088C8;
            case NAMEK_LARANJA: return 0xE88830;
            case MAJIN_ABSOLUTO: return 0xB05080;
            case MAJIN_DIVINO: return 0xF060C8;
            default: return -1;
        }
    }

    /** Tamanho do corpo desenhado (a caixa de colisao nao muda). */
    public float escala() {
        switch (this) {
            case ARCO_2: return 1.2f;
            case SSJ_G2: return 1.05f;
            case SSJ_G3: return 1.13f;
            case ARCO_100: case MAJIN_MAIS: case KI_TOTAL: return 1.08f;
            case NAMEK_LARANJA: case ANDROIDE_FUSAO: return 1.2f;
            case MAJIN_PURO: return 0.88f;
            case OOZARU: case OOZARU_DOURADO: return 4.0f;
            default: return 1.0f;
        }
    }

    public static Forma porOrdinal(int o) {
        return (o >= 0 && o < values().length) ? values()[o] : null;
    }
}
