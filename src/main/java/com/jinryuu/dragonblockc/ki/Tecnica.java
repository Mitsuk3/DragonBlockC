package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.ModSons;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;

/** Tecnicas de ki. Nomes, cores e sons do original; numeros de balanceamento aproximados. */
public enum Tecnica {
    //        id           pontos  custo dano  vel  raio  vida preparo perfura explosao forma            cor
    RAJADA("rajada",           0, 0.05, 1.0, 1.6, 0.30, 40,   0, false, 0.0, Forma.ESFERA, -1, null, ModSons.KI_RAJADA),
    DODONPA("dodonpa",        30, 0.12, 2.5, 2.4, 0.20, 40,  10, false, 0.0, Forma.RAIO, 0xFFF080, null, ModSons.KI_DODONPA),
    KAMEHAMEHA("kamehameha",  50, 0.20, 4.0, 1.5, 0.70, 50,  40, false, 3.0, Forma.RAIO, 0x50C8FF, ModSons.KI_KAMEHAMEHA_CARGA, ModSons.KI_KAMEHAMEHA),
    GALICK("galick",          60, 0.20, 4.2, 1.5, 0.70, 50,  40, false, 3.0, Forma.RAIO, 0xC050FF, ModSons.KI_GALICK_CARGA, ModSons.KI_GALICK),
    KIENZAN("kienzan",       100, 0.18, 3.5, 1.3, 0.90, 50,  25, true,  0.0, Forma.DISCO, 0xFFE880, ModSons.KI_KIENZAN_CARGA, ModSons.KI_KIENZAN),
    CHUVA("chuva",           120, 0.22, 0.8, 1.6, 0.30, 40,   0, false, 0.0, Forma.ESFERA, -1, null, ModSons.KI_CHUVA),
    MAKANKO("makanko",       150, 0.25, 6.0, 2.6, 0.30, 40,  50, true,  0.0, Forma.RAIO, 0xFFC050, ModSons.KI_MAKANKO_CARGA, ModSons.KI_MAKANKO),
    GENKI("genki",           800, 0.60, 14.0, 0.6, 2.50, 160, 100, false, 8.0, Forma.ESFERA, 0x80D8FF, ModSons.KI_GENKI_CARGA, ModSons.KI_GENKI);

    public enum Forma { ESFERA, RAIO, DISCO }

    /** Quantos disparos a Chuva de Ki solta (um a cada 2 ticks). */
    public static final int TIROS_CHUVA = 8;

    public final String id;
    /** Soma de pontos de atributo exigida. */
    public final long pontos;
    /** Fracao do ki maximo gasta com liberacao em 100%. */
    public final double custo;
    public final double dano, velocidade, raio, explosao;
    public final int vida, preparo;
    public final boolean perfura;
    public final Forma forma;
    /** -1 = usa a cor da aura do jogador. */
    public final int cor;
    private final RegistryObject<SoundEvent> somCarga, somDisparo;

    Tecnica(String id, long pontos, double custo, double dano, double velocidade, double raio, int vida, int preparo, boolean perfura,
            double explosao, Forma forma, int cor, RegistryObject<SoundEvent> somCarga, RegistryObject<SoundEvent> somDisparo) {
        this.id = id; this.pontos = pontos; this.custo = custo; this.dano = dano; this.velocidade = velocidade; this.raio = raio;
        this.vida = vida; this.preparo = preparo; this.perfura = perfura; this.explosao = explosao; this.forma = forma; this.cor = cor;
        this.somCarga = somCarga; this.somDisparo = somDisparo;
    }

    /** Pode ser null. */
    public SoundEvent somCarga() { return somCarga == null ? null : somCarga.get(); }
    public SoundEvent somDisparo() { return somDisparo.get(); }

    public static Tecnica porOrdinal(int o) { return o >= 0 && o < values().length ? values()[o] : RAJADA; }
}
