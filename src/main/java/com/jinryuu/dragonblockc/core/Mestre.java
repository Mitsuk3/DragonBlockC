package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.ki.Tecnica;

import static com.jinryuu.dragonblockc.core.Habilidade.*;
import static com.jinryuu.dragonblockc.ki.Tecnica.*;

/** Os mestres do original: o que cada um ensina, para quem (alinhamento) e o peso de treino que empresta. */
public enum Mestre {
    ROSHI("master_roshi", 33, 100, "weight_shell", h(PULO, DASH, VOO), RAJADA, KAMEHAMEHA),
    KARIN("karin", 33, 100, "", h(PULO, VOO)),
    KAMI("kami", 0, 100, "weight_shirt", h(PULO, VOO, Habilidade.POTENCIAL, RESISTENCIA, MEDITACAO, SENTIR_KI)),
    KAIOH("kaionorth", 34, 100, "weight_bands", h(Habilidade.KAIOKEN, VOO, IMPULSO, MISTICA), RAJADA, GENKI),
    PICCOLO("piccolo1", 33, 100, "weight_cape", h(VOO, Habilidade.POTENCIAL, MEDITACAO, SENTIR_KI, PROTECAO, PUNHO), RAJADA, KIENZAN, MAKANKO, MASENKO),
    VEGETA("vegeta2", 33, 100, "", h(DASH, Habilidade.POTENCIAL, RESISTENCIA), RAJADA, BIG_BANG, FINAL_FLASH, GALICK, LUA_FALSA),
    TRUNKS("trunks1", 33, 100, "", h(VOO, PENETRACAO, PUNHO, INFUSAO), RAJADA, KAMEHAMEHA, CHUVA),
    FREEZA("freeza1", 0, 32, "", h(PULO, DASH, VOO, Habilidade.POTENCIAL, RESISTENCIA), RAJADA, RAIO_MORTE, SUPERNOVA),
    CELL("cell3", 0, 32, "", h(Habilidade.POTENCIAL, RESISTENCIA, SENTIR_KI, PROTECAO, PUNHO, TELEPORTE), RAJADA, KAMEHAMEHA, KIENZAN, MAKANKO, MASENKO, BIG_BANG, FINAL_FLASH, GALICK, SUPERNOVA),
    GOKU("goku", 33, 100, "", h(Habilidade.POTENCIAL, SENTIR_KI, FUSAO, PENETRACAO, PUNHO, TELEPORTE), RAJADA, KAMEHAMEHA, GENKI, KIENZAN),
    GOHAN("gohan1", 33, 100, "", h(VOO, SENTIR_KI, PROTECAO, INFUSAO), RAJADA, KAMEHAMEHA, MAKANKO, MASENKO),
    BABIDI("babidi", 0, 65, "", h(PULO, DASH, VOO, Habilidade.POTENCIAL, RESISTENCIA), RAJADA),
    JIN("jin", 34, 100, "", h(IMPULSO, PENETRACAO, DIVINA)),
    GURU("guru", 34, 100, "", h(Habilidade.POTENCIAL)),
    WHIS("whis", 34, 100, "weight_suit", h(MEDITACAO, TELEPORTE, DIVINA), HAKAI),
    ENMA("enma", 0, 100, "", h());

    public final String npc, peso;
    /** So ensina a quem tem o alinhamento nesta faixa. */
    public final int de, ate;
    public final Habilidade[] habilidades;
    public final Tecnica[] tecnicas;

    Mestre(String npc, int de, int ate, String peso, Habilidade[] h, Tecnica... t) { this.npc = npc; this.de = de; this.ate = ate; this.peso = peso; habilidades = h; tecnicas = t; }
    private static Habilidade[] h(Habilidade... x) { return x; }

    public static Mestre de(String npc) { for (Mestre m : values()) if (m.npc.equals(npc)) return m; return null; }
    public boolean ensina(int alinhamento) { return alinhamento >= de && alinhamento <= ate; }
    public boolean tem(Habilidade h) { for (Habilidade x : habilidades) if (x == h) return true; return false; }
    public boolean tem(Tecnica t) { for (Tecnica x : tecnicas) if (x == t) return true; return false; }
    /** 0 bom, 1 neutro, 2 mau. */
    public static int lado(int alinhamento) { return alinhamento > 66 ? 0 : alinhamento >= 33 ? 1 : 2; }

    /** Com um mestre a tecnica custa TP, mas dispensa o total de pontos. */
    public static long preco(Tecnica t) { return 40 + t.pontos * 3; }
}
