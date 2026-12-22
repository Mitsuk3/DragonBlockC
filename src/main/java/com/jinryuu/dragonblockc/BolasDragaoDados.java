package com.jinryuu.dragonblockc;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashMap;
import java.util.Map;

/**
 * Posicoes das Esferas do Dragao colocadas em cada dimensao (usado pelo Radar) e o momento em que
 * cada esfera de pedra volta a brilhar.
 */
public class BolasDragaoDados extends WorldSavedData {
    private static final String NOME = "dragonblockc_esferas";
    private static final int PEDRA = 10;
    private final Map<Long, Integer> bolas = new HashMap<>();
    private final Map<Long, Long> despertar = new HashMap<>();
    private boolean geradas;

    public BolasDragaoDados() { super(NOME); }

    public static BolasDragaoDados obter(ServerWorld mundo) {
        return mundo.getSavedData().getOrCreate(BolasDragaoDados::new, NOME);
    }

    public void registrar(BlockPos pos, int estrelas) {
        bolas.put(pos.toLong(), estrelas);
        despertar.remove(pos.toLong());
        markDirty();
    }

    public void registrarPedra(BlockPos pos, int estrelas, long quando) {
        bolas.put(pos.toLong(), estrelas + PEDRA);
        despertar.put(pos.toLong(), quando);
        markDirty();
    }

    public void remover(BlockPos pos) {
        despertar.remove(pos.toLong());
        if (bolas.remove(pos.toLong()) != null) markDirty();
    }

    /** Posicao -> codigo; use {@link #estrelas(int)} e {@link #ehPedra(int)} para ler o codigo. */
    public Map<Long, Integer> todas() { return bolas; }

    public static int estrelas(int codigo) { return codigo % PEDRA; }
    public static boolean ehPedra(int codigo) { return codigo >= PEDRA; }

    /** Uma esfera de pedra que ja pode despertar, ou null. */
    public BlockPos proximaADespertar(long agora) {
        for (Map.Entry<Long, Long> e : despertar.entrySet()) {
            if (e.getValue() <= agora) return BlockPos.fromLong(e.getKey());
        }
        return null;
    }

    public boolean jaGeradas() { return geradas || !bolas.isEmpty(); }
    public void marcarGeradas() { geradas = true; markDirty(); }

    @Override
    public void read(CompoundNBT nbt) {
        bolas.clear();
        despertar.clear();
        geradas = nbt.getBoolean("geradas");
        ListNBT lista = nbt.getList("bolas", 10);
        for (int i = 0; i < lista.size(); i++) {
            CompoundNBT c = lista.getCompound(i);
            bolas.put(c.getLong("pos"), c.getInt("e"));
            if (c.contains("d")) despertar.put(c.getLong("pos"), c.getLong("d"));
        }
    }

    @Override
    public CompoundNBT write(CompoundNBT nbt) {
        ListNBT lista = new ListNBT();
        for (Map.Entry<Long, Integer> e : bolas.entrySet()) {
            CompoundNBT c = new CompoundNBT();
            c.putLong("pos", e.getKey());
            c.putInt("e", e.getValue());
            Long d = despertar.get(e.getKey());
            if (d != null) c.putLong("d", d);
            lista.add(c);
        }
        nbt.put("bolas", lista);
        nbt.putBoolean("geradas", geradas);
        return nbt;
    }
}
