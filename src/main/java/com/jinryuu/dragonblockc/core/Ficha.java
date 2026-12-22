package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Etapa 10: o resto da ficha original (vigor, classe, alinhamento, dificuldade, nivel) e as opcoes de cada jogador. */
public class Ficha {
    /** Opcoes ligadas por jogador (bits). */
    public static final int SEM_PRESSAO = 0, PROTECAO = 1, PUNHO = 2, TURBO = 3, CENA_SEMPRE = 4, TESTE = 5, SEM_DESTRUICAO = 6, SEM_AVISO = 7;
    public static final int CLASSES = 3, DIFICULDADES = 4;
    private static final double[] DANO_INIMIGO = {0.6, 1.0, 1.5, 2.2}, VIDA_INIMIGO = {0.75, 1.0, 1.3, 1.7}, GANHO_TP = {0.8, 1.0, 1.3, 1.7};

    static CompoundNBT grupo(PlayerEntity p, String nome) {
        CompoundNBT d = CoreDados.dados(p);
        if (!d.contains(nome)) d.put(nome, new CompoundNBT());
        return d.getCompound(nome);
    }

    public static boolean op(PlayerEntity p, int bit) { return (CoreDados.dados(p).getInt("opcoes") >> bit & 1) != 0; }
    public static void op(PlayerEntity p, int bit, boolean liga) {
        int o = CoreDados.dados(p).getInt("opcoes");
        CoreDados.dados(p).putInt("opcoes", liga ? o | 1 << bit : o & ~(1 << bit));
    }

    // ------------------------------------------------------------------ vigor

    public static double vigorMax(PlayerEntity p) { return 100 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.CON) - 5) * 2 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.DES) - 5); }
    public static double vigor(PlayerEntity p) { CompoundNBT d = CoreDados.dados(p); return d.contains("vigor") ? Math.min(vigorMax(p), d.getDouble("vigor")) : vigorMax(p); }
    public static void setVigor(PlayerEntity p, double v) { CoreDados.dados(p).putDouble("vigor", Math.max(0, Math.min(vigorMax(p), v))); }
    /** Gasta uma fracao do maximo; false (com aviso) se nao houver. */
    public static boolean gastarVigor(ServerPlayerEntity p, double fracao) {
        if (p.isCreative()) return true;
        double q = vigorMax(p) * fracao;
        if (vigor(p) < q) { aviso(p, "dragonblockc.sem_vigor"); return false; }
        setVigor(p, vigor(p) - q);
        return true;
    }

    // ------------------------------------------------------------------ classe, alinhamento, dificuldade, nivel

    /** 0 Artista Marcial, 1 Espiritualista, 2 Guerreiro, -1 nenhuma ainda. */
    public static int classe(PlayerEntity p) { return CoreDados.dados(p).contains("classe") ? CoreDados.dados(p).getInt("classe") : -1; }
    public static void setClasse(PlayerEntity p, int c) { if (c >= 0 && c < CLASSES) CoreDados.dados(p).putInt("classe", c); }
    public static double fatorClasse(PlayerEntity p, int atributo) {
        switch (classe(p)) {
            case 0: return atributo == CoreRegras.FOR ? 1.10 : atributo == CoreRegras.DES ? 1.08 : 1;
            case 1: return atributo == CoreRegras.ESP ? 1.10 : atributo == CoreRegras.VON ? 1.12 : 1;
            case 2: return atributo == CoreRegras.CON ? 1.12 : atributo == CoreRegras.FOR ? 1.06 : 1;
            default: return 1;
        }
    }

    /** 0 mau, 50 neutro, 100 bom. */
    public static int alinhamento(PlayerEntity p) { return CoreDados.dados(p).contains("alinhamento") ? CoreDados.dados(p).getInt("alinhamento") : 50; }
    public static void somarAlinhamento(PlayerEntity p, int v) { CoreDados.dados(p).putInt("alinhamento", Math.max(0, Math.min(100, alinhamento(p) + v))); }

    public static int dificuldade(PlayerEntity p) { return CoreDados.dados(p).contains("dificuldade") ? CoreDados.dados(p).getInt("dificuldade") : 1; }
    public static void setDificuldade(PlayerEntity p, int d) { CoreDados.dados(p).putInt("dificuldade", Math.max(0, Math.min(DIFICULDADES - 1, d))); }
    public static double danoInimigo(PlayerEntity p) { return DANO_INIMIGO[dificuldade(p)] * com.jinryuu.dragonblockc.Config.DANO_CHEFES.get(); }
    public static double vidaInimigo(PlayerEntity p) { return VIDA_INIMIGO[dificuldade(p)] * com.jinryuu.dragonblockc.Config.VIDA_CHEFES.get(); }
    public static double ganhoTp(PlayerEntity p) { return GANHO_TP[dificuldade(p)] * com.jinryuu.dragonblockc.Config.GANHO_TP.get(); }

    public static long nivel(PlayerEntity p) { return 1 + CoreDados.totalPontos(p) / 5; }

    public static int liberacaoMax(PlayerEntity p) { return 100 + 5 * Habilidade.POTENCIAL.nivel(p); }

    static void aviso(ServerPlayerEntity p, String chave, Object... x) { p.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent(chave, x), true); }

    private static boolean precisaRadar(ServerPlayerEntity p) {
        return p.getHeldItemMainhand().getItem() instanceof com.jinryuu.dragonblockc.RadarItem || p.getHeldItemOffhand().getItem() instanceof com.jinryuu.dragonblockc.RadarItem
                || p.getItemStackFromSlot(net.minecraft.inventory.EquipmentSlotType.HEAD).getItem() instanceof com.jinryuu.dragonblockc.ScouterItem;
    }

    /** x, z e estrelas de cada esfera ativa ate 1000 blocos. */
    private static long[] esferas(ServerPlayerEntity p) {
        java.util.List<Long> l = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Long, Integer> e : com.jinryuu.dragonblockc.BolasDragaoDados.obter((net.minecraft.world.server.ServerWorld) p.world).todas().entrySet()) {
            if (com.jinryuu.dragonblockc.BolasDragaoDados.ehPedra(e.getValue())) continue;
            net.minecraft.util.math.BlockPos b = net.minecraft.util.math.BlockPos.fromLong(e.getKey());
            if (Math.hypot(b.getX() - p.getPosX(), b.getZ() - p.getPosZ()) > 1000) continue;
            l.add((long) b.getX()); l.add((long) b.getZ()); l.add((long) com.jinryuu.dragonblockc.BolasDragaoDados.estrelas(e.getValue()));
        }
        long[] r = new long[l.size()];
        for (int i = 0; i < r.length; i++) r[i] = l.get(i);
        return r;
    }

    /** Tudo o que as telas e barras do cliente mostram. */
    public static CompoundNBT paraCliente(ServerPlayerEntity p) {
        CompoundNBT n = new CompoundNBT();
        n.putInt("vig", (int) Math.min(Integer.MAX_VALUE, vigor(p))); n.putInt("vigM", (int) Math.min(Integer.MAX_VALUE, vigorMax(p)));
        n.putLong("nivel", nivel(p)); n.putInt("classe", classe(p)); n.putInt("alin", alinhamento(p)); n.putInt("dif", dificuldade(p));
        n.putInt("op", CoreDados.dados(p).getInt("opcoes")); n.putInt("libM", liberacaoMax(p)); n.putLong("poder", CoreRegras.poder(p));
        byte[] h = new byte[Habilidade.values().length];
        for (Habilidade x : Habilidade.values()) h[x.ordinal()] = (byte) x.nivel(p);
        n.putByteArray("hab", h);
        n.putLong("mente", CoreDados.attr(p, CoreRegras.MEN));
        n.putInt("recTec", (int) com.jinryuu.dragonblockc.ki.TecnicasKi.restaRecarga(p));
        n.putBoolean("morto", CoreDados.morto(p));
        n.put("saga", com.jinryuu.dragonblockc.saga.SagaServidor.paraCliente(p));
        n.put("grupo", Grupo.paraCliente(p));
        n.put("treino", com.jinryuu.dragonblockc.treino.Treino.paraCliente(p));
        n.put("premios", com.jinryuu.dragonblockc.ki.TecnicasKi.premios(p).copy());
        CompoundNBT v = new CompoundNBT();
        for (Forma f : Forma.values()) if (CoreDados.jaUsou(p, f)) v.putInt(f.id, (int) CoreDados.maestria(p, f));
        n.put("formas", v);
        if (precisaRadar(p)) n.putLongArray("esferas", esferas(p));
        return n;
    }
}
