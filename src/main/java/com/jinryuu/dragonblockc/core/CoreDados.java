package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Dados do JRMCore guardados no NBT persistente do jogador. Nenhum atributo tem limite maximo. */
public class CoreDados {
    private static final String TAG = "jrmc";
    public static final String[] ATRIBUTOS = {"forca", "destreza", "constituicao", "vontade", "mente", "espirito"};
    public static final String[] ATRIBUTOS_NOME = {"Força", "Destreza", "Constituição", "Vontade", "Mente", "Espírito"};

    public static CompoundNBT dados(PlayerEntity p) {
        CompoundNBT raiz = p.getPersistentData();
        if (!raiz.contains(TAG)) raiz.put(TAG, new CompoundNBT());
        return raiz.getCompound(TAG);
    }

    public static boolean racaEscolhida(PlayerEntity p) { return dados(p).contains("raca"); }
    public static int raca(PlayerEntity p) { return racaEscolhida(p) ? dados(p).getInt("raca") : -1; }
    public static void setRaca(PlayerEntity p, int r) { dados(p).putInt("raca", r); }

    public static long attr(PlayerEntity p, int i) { return dados(p).getLong("attr" + i); }
    public static void setAttr(PlayerEntity p, int i, long v) { dados(p).putLong("attr" + i, Math.max(0, v)); }

    public static long tp(PlayerEntity p) { return dados(p).getLong("tp"); }
    public static void setTp(PlayerEntity p, long v) { dados(p).putLong("tp", Math.max(0, v)); }

    public static long ki(PlayerEntity p) { return dados(p).getLong("ki"); }
    public static void setKi(PlayerEntity p, long v) { dados(p).putLong("ki", Math.max(0, v)); }

    public static int lib(PlayerEntity p) { return dados(p).contains("lib") ? dados(p).getInt("lib") : 100; }
    public static void setLib(PlayerEntity p, int v) { dados(p).putInt("lib", Math.max(5, Math.min(100, v))); }

    public static int forma(PlayerEntity p) { return dados(p).contains("forma") ? dados(p).getInt("forma") : -1; }
    public static void setForma(PlayerEntity p, int o) { dados(p).putInt("forma", o); }

    /** Cor RGB da aura escolhida num desejo, ou -1 se nunca foi escolhida. */
    public static int corAura(PlayerEntity p) { return dados(p).contains("corAura") ? dados(p).getInt("corAura") : -1; }
    public static void setCorAura(PlayerEntity p, int cor) { dados(p).putInt("corAura", cor & 0xFFFFFF); }

    public static long totalPontos(PlayerEntity p) {
        long s = 0;
        for (int i = 0; i < ATRIBUTOS.length; i++) s += attr(p, i);
        return s;
    }
}
