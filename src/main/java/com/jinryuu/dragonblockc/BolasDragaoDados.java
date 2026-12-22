package com.jinryuu.dragonblockc;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashMap;
import java.util.Map;

/** Posicoes das Esferas do Dragao colocadas em cada dimensao (usado pelo Radar). */
public class BolasDragaoDados extends WorldSavedData {
    private static final String NOME = "dragonblockc_esferas";
    private final Map<Long, Integer> bolas = new HashMap<>();

    public BolasDragaoDados() { super(NOME); }

    public static BolasDragaoDados obter(ServerWorld mundo) {
        return mundo.getSavedData().getOrCreate(BolasDragaoDados::new, NOME);
    }

    public void registrar(BlockPos pos, int estrelas) { bolas.put(pos.toLong(), estrelas); markDirty(); }

    public void remover(BlockPos pos) { if (bolas.remove(pos.toLong()) != null) markDirty(); }

    public Map<Long, Integer> todas() { return bolas; }

    @Override
    public void read(CompoundNBT nbt) {
        bolas.clear();
        ListNBT lista = nbt.getList("bolas", 10);
        for (int i = 0; i < lista.size(); i++) {
            CompoundNBT c = lista.getCompound(i);
            bolas.put(c.getLong("pos"), c.getInt("e"));
        }
    }

    @Override
    public CompoundNBT write(CompoundNBT nbt) {
        ListNBT lista = new ListNBT();
        for (Map.Entry<Long, Integer> e : bolas.entrySet()) {
            CompoundNBT c = new CompoundNBT();
            c.putLong("pos", e.getKey());
            c.putInt("e", e.getValue());
            lista.add(c);
        }
        nbt.put("bolas", lista);
        return nbt;
    }
}
