package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.PesoItem;
import com.jinryuu.dragonblockc.RoupaItem;
import com.jinryuu.dragonblockc.ScouterItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;

/** Os espacos extras do original (Ctrl + inventario): 0 peso, 1 corpo, 2 cabeca e 3 a 10 enfeites. Ficam guardados com a ficha e nao caem ao morrer. */
public class Espacos extends Inventory {
    public static final int TAMANHO = 11, PESO = 0, CORPO = 1, CABECA = 2, ENFEITES = 3;
    private final PlayerEntity dono;

    /** So no servidor: cada mudanca ja e gravada na ficha. */
    public Espacos(PlayerEntity p) {
        super(TAMANHO);
        for (int i = 0; i < TAMANHO; i++) setInventorySlotContents(i, ler(p, i));
        dono = p;
    }

    public static ItemStack ler(PlayerEntity p, int i) {
        CompoundNBT d = CoreDados.dados(p);
        return d.contains("espacos") && d.getCompound("espacos").contains("i" + i) ? ItemStack.read(d.getCompound("espacos").getCompound("i" + i)) : ItemStack.EMPTY;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (dono == null) return; // ainda carregando
        CompoundNBT n = new CompoundNBT();
        for (int i = 0; i < TAMANHO; i++) if (!getStackInSlot(i).isEmpty()) n.put("i" + i, getStackInSlot(i).write(new CompoundNBT()));
        CoreDados.dados(dono).put("espacos", n);
    }

    @Override public int getInventoryStackLimit() { return 1; }
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return serve(i, s); }

    public static boolean serve(int i, ItemStack s) {
        Item t = s.getItem();
        if (i == PESO) return t instanceof PesoItem;
        if (!(t instanceof RoupaItem) || t instanceof PesoItem) return false;
        EquipmentSlotType onde = ((RoupaItem) t).getEquipmentSlot();
        return i == CORPO ? onde == EquipmentSlotType.CHEST : i == CABECA ? onde == EquipmentSlotType.HEAD : i < TAMANHO;
    }

    /** O scouter vale tanto no capacete quanto no espaco da cabeca. */
    public static ItemStack scouter(PlayerEntity p) {
        ItemStack s = p.getItemStackFromSlot(EquipmentSlotType.HEAD);
        if (s.getItem() instanceof ScouterItem) return s;
        if (p.world.isRemote) {
            Visual v = ClienteEstado.VISUAIS.get(p.getUniqueID());
            s = v == null || v.espacos == null ? ItemStack.EMPTY : v.espacos[CABECA];
        } else s = ler(p, CABECA);
        return s.getItem() instanceof ScouterItem ? s : ItemStack.EMPTY;
    }
}
