package com.jinryuu.dragonblockc.ki;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.SoundEvent;

/**
 * Receita de um ataque de ki. As tecnicas do jogo ({@link Tecnica}) viram um Golpe pronto; as criadas pelo jogador
 * guardam as escolhas da tela e calculam o resto em {@link #calcular()}.
 */
public class Golpe {
    /** Formato do poder. */
    public enum Tipo { ONDA, BOLA, DISCO, LASER, ESPIRAL, GIGANTE, RAJADA, ESCUDO, EXPLOSAO }
    /** De onde sai e com que pose. */
    public enum Lancamento { CINTURA, DUAS_MAOS, UMA_MAO, DEDO, ACIMA, TESTA, BOCA, OLHOS, PEITO, CHUTE, BRACOS_ABERTOS, GIRO }
    /** Caminho depois de solto. */
    public enum Trajetoria { RETA, TELEGUIADA, CONTROLADA, CURVA, ONDULADA, PARAFUSO, BUMERANGUE, METEORO, MINA }
    /** O que acontece com quem e atingido. */
    public enum Efeito { NENHUM, QUEIMAR, CONGELAR, PARALISAR, ENVENENAR, CEGAR, DRENAR, EMPURRAR, LEVITAR }
    /** Desenho em pixels que cobre os blocos do poder. */
    public enum Estilo { LISO, PIXEL, CHAMA, RAIO, GALAXIA, CRISTAL }

    public static final int NIVEL = 10, TIROS = 12, NOME = 24, GRITO = 48;

    // ------------------------------------------------------------------ escolhas do jogador

    public String nome = "", grito = "";
    public Tipo tipo = Tipo.ONDA;
    public Lancamento lancamento = Lancamento.CINTURA;
    public Trajetoria trajetoria = Trajetoria.RETA;
    public Efeito efeito = Efeito.NENHUM;
    public Estilo estilo = Estilo.PIXEL;
    /** nucleo -1 = a mesma cor, mais clara. */
    public int cor = 0x50C8FF, nucleo = -1;
    /** Niveis de 0 a 10. */
    public int nDano = 3, nVelocidade = 4, nTamanho = 3, nExplosao = 2, nPreparo = 4, nAlcance = 4, nEspalha = 0;
    public int tiros = 1;
    /** Posicao em {@link SonsKi}. */
    public int somCarga = 1, somDisparo = 1;
    public boolean perfura, quebra = true, andar = true, aparecer;

    // ------------------------------------------------------------------ resultado

    public double dano, velocidade, raio, explosao, cratera, custo;
    public int vida, preparo, recarga;
    /** Tecnica do jogo que deu origem a este golpe, ou -1. */
    public int origem = -1;

    public static <T extends Enum<T>> T de(T[] v, int i) { return v[Math.max(0, Math.min(v.length - 1, i))]; }

    /** Tecnica do jogo, com os numeros dela. */
    public static Golpe de(Tecnica t, int cor) {
        Golpe g = new Golpe();
        g.origem = t.ordinal();
        g.tipo = t.tipo; g.lancamento = t.lancamento; g.estilo = t.estilo; g.trajetoria = Trajetoria.RETA;
        g.cor = cor;
        g.dano = t.dano; g.velocidade = t.velocidade; g.raio = t.raio; g.explosao = t.explosao; g.cratera = t.cratera();
        g.custo = t.custo; g.vida = t.vida; g.preparo = t.preparo; g.perfura = t.perfura;
        g.tiros = t.rajada() ? Tecnica.TIROS_CHUVA : 1;
        g.nEspalha = t.rajada() ? 3 : 0;
        if (t == Tecnica.SOKIDAN) g.trajetoria = Trajetoria.CONTROLADA;
        if (t == Tecnica.HAKAI) g.trajetoria = Trajetoria.TELEGUIADA;
        if (t == Tecnica.DISCO_DUPLO) { g.tiros = 2; g.trajetoria = Trajetoria.TELEGUIADA; }
        // Etapa 10: tambem as tecnicas do jogo tem recarga, e a rajada simples continua rapida.
        g.recarga = t == Tecnica.RAJADA ? 5 : (int) (6 + t.custo * 170);
        return g;
    }

    public boolean raioContinuo() { return tipo == Tipo.ONDA || tipo == Tipo.LASER || tipo == Tipo.ESPIRAL; }
    public boolean noCorpo() { return tipo == Tipo.ESCUDO || tipo == Tipo.EXPLOSAO; }
    public int corNucleo() { return nucleo >= 0 ? nucleo : clarear(cor, 0.65f); }

    public static int clarear(int c, float q) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        return (int) (r + (255 - r) * q) << 16 | (int) (g + (255 - g) * q) << 8 | (int) (b + (255 - b) * q);
    }

    /** Deixa tudo dentro das faixas (os dados vem do cliente) e recalcula os numeros. */
    public Golpe limitar() {
        nome = limpo(nome, NOME); grito = limpo(grito, GRITO);
        cor &= 0xFFFFFF; nucleo = nucleo < 0 ? -1 : nucleo & 0xFFFFFF;
        nDano = faixa(nDano, 1); nVelocidade = faixa(nVelocidade, 1); nTamanho = faixa(nTamanho, 1); nExplosao = faixa(nExplosao, 0);
        nPreparo = faixa(nPreparo, 0); nAlcance = faixa(nAlcance, 1); nEspalha = faixa(nEspalha, 0);
        tiros = Math.max(1, Math.min(TIROS, tiros));
        if (noCorpo()) { tiros = 1; trajetoria = Trajetoria.RETA; }
        somCarga = SonsKi.valido(somCarga, SonsKi.CARGA.length); somDisparo = SonsKi.valido(somDisparo, SonsKi.DISPARO.length);
        origem = -1;
        return calcular();
    }

    private static int faixa(int v, int min) { return Math.max(min, Math.min(NIVEL, v)); }
    private static String limpo(String s, int max) {
        StringBuilder b = new StringBuilder();
        for (char c : (s == null ? "" : s).toCharArray()) if (c >= ' ' && c != '\u00a7' && c != 127 && b.length() < max) b.append(c);
        return b.toString().trim();
    }

    private double fatorTipo() {
        switch (tipo) {
            case ONDA: return 1.15;
            case DISCO: return 1.05;
            case LASER: return 0.9;
            case ESPIRAL: return 1.2;
            case GIGANTE: return 1.6;
            case RAJADA: return 0.55;
            case EXPLOSAO: return 1.3;
            case ESCUDO: return 2.0; // quanto o escudo aguenta
            default: return 1.0;
        }
    }

    public Golpe calcular() {
        // Preparar por mais tempo deixa mais forte; varios tiros dividem o dano.
        dano = (0.5 + nDano * 0.6) * fatorTipo() * (1 + nPreparo * 0.07) / Math.pow(tiros, 0.75);
        velocidade = tipo == Tipo.GIGANTE ? 0.3 + nVelocidade * 0.1 : 0.6 + nVelocidade * 0.24;
        switch (tipo) {
            case GIGANTE: raio = 0.8 + nTamanho * 0.32; break;
            case LASER: raio = 0.08 + nTamanho * 0.035; break;
            case RAJADA: raio = 0.15 + nTamanho * 0.05; break;
            case EXPLOSAO: raio = 2.5 + nTamanho * 0.8; break;
            case ESCUDO: raio = 1.3 + nTamanho * 0.12; break;
            default: raio = 0.2 + nTamanho * 0.12;
        }
        explosao = tipo == Tipo.EXPLOSAO ? raio : tipo == Tipo.ESCUDO ? 0 : nExplosao * 0.8;
        cratera = !quebra || tipo == Tipo.ESCUDO ? 0 : tipo == Tipo.EXPLOSAO ? raio * 0.6 : 0.4 + explosao * 0.8;
        vida = tipo == Tipo.ESCUDO ? 60 + nAlcance * 30 : trajetoria == Trajetoria.MINA ? 200 + nAlcance * 60 : 20 + nAlcance * 12;
        if (trajetoria == Trajetoria.METEORO) vida = Math.max(vida, (int) ((22 + velocidade * 4) / velocidade) + 10); // sempre da tempo de chegar ao chao
        preparo = nPreparo * 10;
        double c = 0.03 + nDano * 0.014 + nVelocidade * 0.004 + nTamanho * 0.006 + nExplosao * 0.008 + nAlcance * 0.002 + (tiros - 1) * 0.008;
        c += trajetoria == Trajetoria.RETA ? 0 : trajetoria == Trajetoria.TELEGUIADA || trajetoria == Trajetoria.CONTROLADA ? 0.05 : 0.025;
        if (efeito != Efeito.NENHUM) c += 0.035;
        if (perfura) c += 0.03;
        if (aparecer) c += 0.05;
        if (tipo == Tipo.GIGANTE) c *= 1.4;
        custo = Math.max(0.03, c - nPreparo * 0.004);
        recarga = (int) (8 + custo * 180);
        return this;
    }

    /** Peso da tecnica: decide o preco em TP e os pontos de atributo pedidos. */
    public int peso() {
        int n = nDano * 3 + nVelocidade + nTamanho * 2 + nExplosao * 2 + nAlcance + (tiros - 1);
        if (trajetoria != Trajetoria.RETA) n += 5;
        if (efeito != Efeito.NENHUM) n += 5;
        if (perfura) n += 4;
        if (aparecer) n += 6;
        if (tipo == Tipo.GIGANTE) n += 8;
        return n;
    }
    public long precoTp() { return 40 + peso() * 6L; }
    public long pontos() { return Math.max(20, (long) (Math.pow(peso(), 1.7) / 1.6)); }

    // ------------------------------------------------------------------ guardar e enviar

    public CompoundNBT nbt() {
        CompoundNBT n = new CompoundNBT();
        n.putString("nome", nome); n.putString("grito", grito);
        n.putInt("tipo", tipo.ordinal()); n.putInt("lanc", lancamento.ordinal()); n.putInt("traj", trajetoria.ordinal());
        n.putInt("efeito", efeito.ordinal()); n.putInt("estilo", estilo.ordinal()); n.putInt("cor", cor); n.putInt("nucleo", nucleo);
        n.putInt("dano", nDano); n.putInt("vel", nVelocidade); n.putInt("tam", nTamanho); n.putInt("expl", nExplosao);
        n.putInt("prep", nPreparo); n.putInt("alc", nAlcance); n.putInt("esp", nEspalha); n.putInt("tiros", tiros);
        n.putInt("somC", somCarga); n.putInt("somD", somDisparo);
        n.putInt("marcas", (perfura ? 1 : 0) | (quebra ? 2 : 0) | (andar ? 4 : 0) | (aparecer ? 8 : 0));
        return n;
    }

    public static Golpe ler(CompoundNBT n) {
        Golpe g = new Golpe();
        g.nome = n.getString("nome"); g.grito = n.getString("grito");
        g.tipo = de(Tipo.values(), n.getInt("tipo")); g.lancamento = de(Lancamento.values(), n.getInt("lanc")); g.trajetoria = de(Trajetoria.values(), n.getInt("traj"));
        g.efeito = de(Efeito.values(), n.getInt("efeito")); g.estilo = de(Estilo.values(), n.getInt("estilo")); g.cor = n.getInt("cor"); g.nucleo = n.getInt("nucleo");
        g.nDano = n.getInt("dano"); g.nVelocidade = n.getInt("vel"); g.nTamanho = n.getInt("tam"); g.nExplosao = n.getInt("expl");
        g.nPreparo = n.getInt("prep"); g.nAlcance = n.getInt("alc"); g.nEspalha = n.getInt("esp"); g.tiros = n.getInt("tiros");
        g.somCarga = n.getInt("somC"); g.somDisparo = n.getInt("somD");
        int m = n.getInt("marcas");
        g.perfura = (m & 1) != 0; g.quebra = (m & 2) != 0; g.andar = (m & 4) != 0; g.aparecer = (m & 8) != 0;
        return g.limitar();
    }

    /** So o que o cliente precisa para desenhar e mover o poder. */
    public void escreverVisual(PacketBuffer b) {
        b.writeByte(tipo.ordinal()); b.writeByte(lancamento.ordinal()); b.writeByte(trajetoria.ordinal()); b.writeByte(estilo.ordinal());
        b.writeInt(cor); b.writeInt(nucleo); b.writeFloat((float) raio); b.writeFloat((float) velocidade); b.writeFloat((float) explosao);
        b.writeInt(preparo); b.writeInt(vida); b.writeInt(origem);
    }

    public static Golpe lerVisual(PacketBuffer b) {
        Golpe g = new Golpe();
        g.tipo = de(Tipo.values(), b.readByte()); g.lancamento = de(Lancamento.values(), b.readByte());
        g.trajetoria = de(Trajetoria.values(), b.readByte()); g.estilo = de(Estilo.values(), b.readByte());
        g.cor = b.readInt(); g.nucleo = b.readInt(); g.raio = b.readFloat(); g.velocidade = b.readFloat(); g.explosao = b.readFloat();
        g.preparo = b.readInt(); g.vida = b.readInt(); g.origem = b.readInt();
        return g;
    }

    public Golpe copiar() { return ler(nbt()); }

    /** Podem ser null. */
    public SoundEvent somDaCarga() { return origem >= 0 ? Tecnica.porOrdinal(origem).somCarga() : SonsKi.carga(somCarga); }
    public SoundEvent somDoDisparo() { return origem >= 0 ? Tecnica.porOrdinal(origem).somDisparo() : SonsKi.disparo(somDisparo); }
}
