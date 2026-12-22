package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.ki.Golpe.Estilo;
import com.jinryuu.dragonblockc.ki.Golpe.Lancamento;
import com.jinryuu.dragonblockc.ki.Golpe.Tipo;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;

/** Tecnicas de ki. Nomes, cores e sons do original; numeros de balanceamento aproximados. */
public enum Tecnica {
    //        id           pontos  custo dano  vel  raio  vida preparo perfura explosao formato, de onde sai, desenho   cor
    RAJADA("rajada",           0, 0.05, 1.0, 1.6, 0.30, 40,   0, false, 0.0, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.PIXEL, -1, null, ModSons.KI_RAJADA),
    DODONPA("dodonpa",        30, 0.12, 2.5, 2.4, 0.20, 40,  10, false, 0.0, Tipo.LASER, Lancamento.DEDO, Estilo.LISO, 0xFFF080, null, ModSons.KI_DODONPA),
    KAMEHAMEHA("kamehameha",  50, 0.20, 4.0, 1.5, 0.70, 50,  40, false, 3.0, Tipo.ONDA, Lancamento.CINTURA, Estilo.PIXEL, 0x50C8FF, ModSons.KI_KAMEHAMEHA_CARGA, ModSons.KI_KAMEHAMEHA),
    GALICK("galick",          60, 0.20, 4.2, 1.5, 0.70, 50,  40, false, 3.0, Tipo.ONDA, Lancamento.CINTURA, Estilo.CHAMA, 0xC050FF, ModSons.KI_GALICK_CARGA, ModSons.KI_GALICK),
    KIENZAN("kienzan",       100, 0.18, 3.5, 1.3, 0.90, 50,  25, true,  0.0, Tipo.DISCO, Lancamento.ACIMA, Estilo.PIXEL, 0xFFE880, ModSons.KI_KIENZAN_CARGA, ModSons.KI_KIENZAN),
    CHUVA("chuva",           120, 0.22, 0.8, 1.6, 0.30, 40,   0, false, 0.0, Tipo.RAJADA, Lancamento.UMA_MAO, Estilo.PIXEL, -1, null, ModSons.KI_CHUVA),
    MAKANKO("makanko",       150, 0.25, 6.0, 2.6, 0.30, 40,  50, true,  0.0, Tipo.ESPIRAL, Lancamento.TESTA, Estilo.RAIO, 0xFFC050, ModSons.KI_MAKANKO_CARGA, ModSons.KI_MAKANKO),
    GENKI("genki",           800, 0.60, 14.0, 0.6, 2.50, 160, 100, false, 8.0, Tipo.GIGANTE, Lancamento.ACIMA, Estilo.GALAXIA, 0x80D8FF, ModSons.KI_GENKI_CARGA, ModSons.KI_GENKI),
    // Etapa 7: tecnicas proprias de cada raca. Sempre no fim: o numero fica salvo nos mundos.
    KIKOHO("kikoho",         180, 0.30, 6.5, 2.0, 1.20, 40,  30, false, 5.0, Tipo.BOLA, Lancamento.DUAS_MAOS, Estilo.CRISTAL, 0xFFFFC0, ModSons.KI_MASENKO_CARGA, ModSons.KI_MASENKO, Raca.HUMANO),
    FINAL_FLASH("final_flash", 300, 0.35, 7.5, 2.0, 1.10, 50, 60, false, 5.0, Tipo.ONDA, Lancamento.BRACOS_ABERTOS, Estilo.RAIO, 0xFFF060, ModSons.KI_FINAL_FLASH_CARGA, ModSons.KI_FINAL_FLASH, Raca.SAIYAJIN),
    MASENKO("masenko",        70, 0.18, 4.2, 1.8, 0.60, 45,  20, false, 2.5, Tipo.ONDA, Lancamento.TESTA, Estilo.PIXEL, 0xFFF0A0, ModSons.KI_MASENKO_CARGA, ModSons.KI_MASENKO, Raca.MEIO_SAIYAJIN),
    GRANADA("granada",       200, 0.28, 1.1, 1.3, 0.40, 60,   0, false, 2.5, Tipo.RAJADA, Lancamento.UMA_MAO, Estilo.CHAMA, 0x80FF60, null, ModSons.KI_GRANADA, Raca.NAMEKUSEIJIN),
    RAIO_MORTE("raio_morte",  40, 0.10, 2.8, 3.0, 0.20, 40,   4, true,  0.0, Tipo.LASER, Lancamento.DEDO, Estilo.RAIO, 0xD060FF, null, ModSons.KI_RAIO_MORTE, Raca.ARCOSIANO),
    SUPERNOVA("supernova",   900, 0.60, 15.0, 0.55, 3.00, 160, 110, false, 10.0, Tipo.GIGANTE, Lancamento.ACIMA, Estilo.CHAMA, 0xFF8030, ModSons.KI_SUPERNOVA_CARGA, ModSons.KI_SUPERNOVA, Raca.ARCOSIANO),
    RAIO_DOCE("raio_doce",    50, 0.12, 2.4, 2.0, 0.30, 40,   8, false, 0.0, Tipo.LASER, Lancamento.TESTA, Estilo.CRISTAL, 0xFF80D0, null, ModSons.RACA_PSIQUICO, Raca.MAJIN),
    BOLA_VINGANCA("bola_vinganca", 600, 0.50, 12.0, 0.9, 1.80, 90, 60, false, 8.0, Tipo.GIGANTE, Lancamento.ACIMA, Estilo.RAIO, 0xFF50B0, ModSons.KI_SUPERNOVA_CARGA, ModSons.KI_SUPERNOVA, Raca.MAJIN),
    /** Nao fere: vira uma lua que transforma saiyajins em Oozaru. */
    LUA_FALSA("lua_falsa",  120, 0.40, 0.0, 0.5, 0.80, 60,  40, true, 0.0, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.LISO, 0xF8F8FF, ModSons.KI_GENKI_CARGA, ModSons.RACA_TAIYOKEN, Raca.SAIYAJIN),
    // Etapa 10: tecnicas-premio, ganhas na saga, nas missoes do Reino Nulo e nos torneios; e as das racas novas.
    SOKIDAN("sokidan",        40, 0.16, 3.4, 1.0, 0.45, 90,  15, false, 1.5, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.GALAXIA, 0xFFD860, null, ModSons.KI_RAJADA),
    BIG_BANG("big_bang",     120, 0.28, 5.6, 1.7, 0.90, 50,  35, false, 6.0, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.CRISTAL, 0x90D8FF, ModSons.KI_GALICK_CARGA, ModSons.KI_FINAL_FLASH),
    HAKAI("hakai",           900, 0.45, 11.0, 1.4, 0.80, 50, 45, true,  0.0, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.GALAXIA, 0xB040FF, ModSons.KI_SUPERNOVA_CARGA, ModSons.RACA_PSIQUICO),
    RUGIDO_GIGANTE("rugido_gigante", 1000, 0.48, 12.0, 2.0, 1.50, 60, 50, false, 8.0, Tipo.ONDA, Lancamento.BOCA, Estilo.CHAMA, 0x80FF50, ModSons.KI_FINAL_FLASH_CARGA, ModSons.KI_SUPERNOVA),
    DISCO_DUPLO("disco_duplo", 500, 0.30, 3.6, 1.5, 0.95, 60, 25, true,  0.0, Tipo.DISCO, Lancamento.DUAS_MAOS, Estilo.RAIO, 0xFF60E0, ModSons.KI_KIENZAN_CARGA, ModSons.KI_KIENZAN),
    CLARAO_JUSTICA("clarao_justica", 700, 0.34, 1.7, 2.2, 0.45, 50, 20, false, 2.0, Tipo.RAJADA, Lancamento.BRACOS_ABERTOS, Estilo.LISO, 0xFF5040, null, ModSons.KI_GRANADA),
    IMPACTO("impacto",      1500, 0.55, 16.0, 2.6, 1.20, 50, 55, false, 9.0, Tipo.BOLA, Lancamento.UMA_MAO, Estilo.CHAMA, 0xFF3020, ModSons.KI_SUPERNOVA_CARGA, ModSons.KI_FINAL_FLASH),
    FOTON("foton",            60, 0.10, 3.4, 2.4, 0.55, 45,  20, false, 2.5, Tipo.ONDA, Lancamento.DUAS_MAOS, Estilo.RAIO, 0x60F0FF, ModSons.KI_GALICK_CARGA, ModSons.KI_GALICK, Raca.ANDROIDE),
    LAMINA_DIVINA("lamina_divina", 200, 0.24, 5.4, 2.4, 0.70, 45, 20, true, 0.0, Tipo.DISCO, Lancamento.ACIMA, Estilo.CRISTAL, 0xE080FF, ModSons.KI_KIENZAN_CARGA, ModSons.KI_KIENZAN, Raca.KAIOSHIN);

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
    public final Tipo tipo;
    public final Lancamento lancamento;
    public final Estilo estilo;
    /** -1 = usa a cor da aura do jogador. */
    public final int cor;
    private final RegistryObject<SoundEvent> somCarga, somDisparo;
    /** null = todas as racas. */
    public final Raca raca;

    Tecnica(String id, long pontos, double custo, double dano, double velocidade, double raio, int vida, int preparo, boolean perfura,
            double explosao, Tipo tipo, Lancamento lancamento, Estilo estilo, int cor, RegistryObject<SoundEvent> somCarga, RegistryObject<SoundEvent> somDisparo) {
        this(id, pontos, custo, dano, velocidade, raio, vida, preparo, perfura, explosao, tipo, lancamento, estilo, cor, somCarga, somDisparo, null);
    }

    Tecnica(String id, long pontos, double custo, double dano, double velocidade, double raio, int vida, int preparo, boolean perfura,
            double explosao, Tipo tipo, Lancamento lancamento, Estilo estilo, int cor, RegistryObject<SoundEvent> somCarga, RegistryObject<SoundEvent> somDisparo, Raca raca) {
        this.id = id; this.pontos = pontos; this.custo = custo; this.dano = dano; this.velocidade = velocidade; this.raio = raio;
        this.vida = vida; this.preparo = preparo; this.perfura = perfura; this.explosao = explosao; this.tipo = tipo; this.lancamento = lancamento; this.estilo = estilo; this.cor = cor;
        this.somCarga = somCarga; this.somDisparo = somDisparo; this.raca = raca;
    }

    public boolean serve(int racaDoJogador) { return raca == null || raca.ordinal() == racaDoJogador || this == LUA_FALSA && racaDoJogador == Raca.MEIO_SAIYAJIN.ordinal(); }
    /** Solta varios tiros em sequencia. */
    public boolean rajada() { return this == CHUVA || this == GRANADA || this == CLARAO_JUSTICA; }
    /** So quem ganhou pode usar. */
    public boolean premio() { return ordinal() >= SOKIDAN.ordinal() && ordinal() <= IMPACTO.ordinal(); }

    /** Tamanho da cratera antes de contar o dano (0 = nao quebra blocos). */
    public double cratera() {
        switch (this) {
            case RAJADA: case CHUVA: return 0.7;
            case GENKI: case SUPERNOVA: return 7.0;
            case BOLA_VINGANCA: case IMPACTO: return 5.0;
            default: return explosao * 0.8;
        }
    }

    /** Pode ser null. */
    public SoundEvent somCarga() { return somCarga == null ? null : somCarga.get(); }
    public SoundEvent somDisparo() { return somDisparo.get(); }

    public static Tecnica porOrdinal(int o) { return o >= 0 && o < values().length ? values()[o] : RAJADA; }
}
