package com.jinryuu.dragonblockc.core;

import java.util.Random;

/**
 * Cabelo feito mecha a mecha: 60 mechas em volta da cabeca, 5 letras cada
 * (comprimento 0-15, largura 0-4, inclinacao para tras/frente, para os lados e curva, de 0 a 16 com 8 no centro).
 */
public class Mechas {
    public static final int FRENTE = 0, TOPO = 1, TRAS = 2, ESQUERDA = 3, DIREITA = 4, FACES = 5;
    /** Colunas e linhas de cada face. */
    public static final int[] COLUNAS = {4, 4, 4, 3, 3}, LINHAS = {1, 4, 4, 4, 4};
    public static final int COMPRIMENTO = 0, LARGURA = 1, INCLINA = 2, LADO = 3, CURVA = 4, CAMPOS = 5;
    public static final int[] MAXIMO = {15, 4, 16, 16, 16};
    public static final int TOTAL = 4 + 16 + 16 + 12 + 12, TAMANHO = TOTAL * CAMPOS;
    private static final String LETRAS = "0123456789abcdefghijklmnopqrstuvwxyz";

    public static int inicio(int face) {
        int n = 0;
        for (int i = 0; i < face; i++) n += COLUNAS[i] * LINHAS[i];
        return n;
    }
    public static int indice(int face, int coluna, int linha) { return inicio(face) + linha * COLUNAS[face] + coluna; }

    public static boolean valido(String s) {
        if (s == null || s.length() != TAMANHO) return false;
        for (int i = 0; i < TAMANHO; i++) {
            int v = LETRAS.indexOf(s.charAt(i));
            if (v < 0 || v > MAXIMO[i % CAMPOS]) return false;
        }
        return true;
    }

    /** Vetor de TOTAL x CAMPOS; codigo invalido vira careca. */
    public static int[][] ler(String s) {
        int[][] m = new int[TOTAL][CAMPOS];
        boolean ok = valido(s);
        for (int i = 0; i < TOTAL; i++) for (int c = 0; c < CAMPOS; c++) m[i][c] = ok ? LETRAS.indexOf(s.charAt(i * CAMPOS + c)) : c == LARGURA ? 2 : c >= INCLINA ? 8 : 0;
        return m;
    }

    public static String escrever(int[][] m) {
        StringBuilder b = new StringBuilder(TAMANHO);
        for (int[] a : m) for (int c = 0; c < CAMPOS; c++) b.append(LETRAS.charAt(Math.max(0, Math.min(MAXIMO[c], a[c]))));
        return b.toString();
    }

    /** Pontos de partida do editor: 0 espetado, 1 curto, 2 longo, 3 moicano, 4 ao acaso. */
    public static int[][] modelo(int qual, Random r) {
        int[][] m = ler("");
        for (int f = 0; f < FACES; f++) for (int l = 0; l < LINHAS[f]; l++) for (int c = 0; c < COLUNAS[f]; c++) {
            int[] a = m[indice(f, c, l)];
            boolean meio = c > 0 && c < COLUNAS[f] - 1;
            switch (qual) {
                case 0: // para cima, abrindo nas pontas
                    a[COMPRIMENTO] = f == TOPO ? 8 : f == FRENTE ? 5 : Math.max(2, 7 - l);
                    a[LARGURA] = 3;
                    a[LADO] = f == TOPO || f == TRAS || f == FRENTE ? 8 + (c < 2 ? -2 : 2) : 8;
                    a[INCLINA] = f == TOPO ? 6 + l : f == FRENTE ? 11 : 13 - l;
                    break;
                case 1:
                    a[COMPRIMENTO] = f == TOPO ? 3 : 2;
                    a[LARGURA] = 4;
                    a[INCLINA] = f == TOPO ? 8 : 4;
                    break;
                case 2: // cai pelas costas
                    a[COMPRIMENTO] = f == TRAS ? 13 - l : f == TOPO ? 3 : f == FRENTE ? 4 : 7 - l / 2;
                    a[LARGURA] = 4;
                    a[INCLINA] = f == TOPO ? 14 : 2;
                    a[CURVA] = f == TRAS ? 7 : 8;
                    break;
                case 3:
                    a[COMPRIMENTO] = meio && (f == TOPO || f == TRAS && l < 2) ? 9 : 0;
                    a[LARGURA] = 4;
                    a[INCLINA] = f == TRAS ? 12 : 8;
                    break;
                default:
                    a[COMPRIMENTO] = 2 + r.nextInt(9); a[LARGURA] = 1 + r.nextInt(4); a[INCLINA] = 3 + r.nextInt(11);
                    a[LADO] = 5 + r.nextInt(7); a[CURVA] = 5 + r.nextInt(7);
            }
        }
        return m;
    }
}
