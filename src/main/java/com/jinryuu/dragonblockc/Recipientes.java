package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.mundo.GravidadeTile;
import com.jinryuu.dragonblockc.core.Espacos;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** As duas telas com espacos de item do original: espacos extras e aparelho de gravidade. */
public class Recipientes {
    public static final DeferredRegister<ContainerType<?>> TIPOS = new DeferredRegister<>(ForgeRegistries.CONTAINERS, DragonBlockC.MODID);
    public static final RegistryObject<ContainerType<Extras>> EXTRAS = TIPOS.register("espacos", () -> IForgeContainerType.create((id, inv, b) -> new Extras(id, inv, new Inventory(Espacos.TAMANHO))));
    public static final RegistryObject<ContainerType<Gravidade>> GRAVIDADE = TIPOS.register("gravidade", () -> IForgeContainerType.create((id, inv, b) -> new Gravidade(id, inv, new Inventory(1), new IntArray(3), null)));

    public static void abrirExtras(ServerPlayerEntity p) {
        NetworkHooks.openGui(p, new SimpleNamedContainerProvider((id, inv, j) -> new Extras(id, inv, new Espacos(j)), new TranslationTextComponent("dragonblockc.espacos")));
    }

    /** Desenho original (gui/ci.png): armadura, peso, corpo, cabeca e duas colunas de enfeites. */
    public static class Extras extends Container {
        private static final EquipmentSlotType[] ARMADURA = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET};

        Extras(int id, PlayerInventory inv, IInventory e) {
            super(EXTRAS.get(), id);
            for (int i = 0; i < Espacos.TAMANHO; i++) {
                int n = i;
                addSlot(new Slot(e, i, i < 3 ? 80 : i < 7 ? 136 : 154, i < 3 ? 62 - i * 18 : 62 - (i - 3) % 4 * 18) {
                    @Override public boolean isItemValid(ItemStack s) { return Espacos.serve(n, s); }
                    @Override public int getSlotStackLimit() { return 1; }
                });
            }
            for (int i = 0; i < 4; i++) {
                EquipmentSlotType onde = ARMADURA[i];
                addSlot(new Slot(inv, 39 - i, 8, 8 + i * 18) {
                    @Override public boolean isItemValid(ItemStack s) { return s.canEquip(onde, inv.player); }
                    @Override public int getSlotStackLimit() { return 1; }
                });
            }
            mochila(inv);
        }
        private void mochila(PlayerInventory inv) {
            for (int l = 0; l < 3; l++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        }

        @Override public boolean canInteractWith(PlayerEntity p) { return true; }

        @Override
        public ItemStack transferStackInSlot(PlayerEntity p, int i) {
            Slot s = inventorySlots.get(i);
            if (s == null || !s.getHasStack()) return ItemStack.EMPTY;
            ItemStack a = s.getStack(), copia = a.copy();
            if (i < 15 ? !mergeItemStack(a, 15, 51, false) : !mergeItemStack(a, 0, 15, false)) return ItemStack.EMPTY;
            if (a.isEmpty()) s.putStack(ItemStack.EMPTY); else s.onSlotChanged();
            return copia;
        }
    }

    /** Aparelho de gravidade (gui/ArtGravDev.png): combustivel e quanto falta queimar. */
    public static class Gravidade extends Container {
        /** 0 queima, 1 total do combustivel atual, 2 gravidade escolhida. */
        public final IIntArray numeros;
        public final IInventory combustivel;
        /** null no cliente. */
        public final GravidadeTile aparelho;

        public Gravidade(int id, PlayerInventory inv, IInventory c, IIntArray n, GravidadeTile a) {
            super(GRAVIDADE.get(), id);
            numeros = n; combustivel = c; aparelho = a;
            addSlot(new Slot(c, 0, 5, 53) { @Override public boolean isItemValid(ItemStack s) { return ForgeHooks.getBurnTime(s) > 0; } });
            for (int l = 0; l < 3; l++) for (int k = 0; k < 9; k++) addSlot(new Slot(inv, k + l * 9 + 9, 8 + k * 18, 84 + l * 18));
            for (int k = 0; k < 9; k++) addSlot(new Slot(inv, k, 8 + k * 18, 142));
            trackIntArray(n);
        }

        @Override public boolean canInteractWith(PlayerEntity p) { return aparelho == null || !aparelho.isRemoved() && p.getDistanceSq(aparelho.getPos().getX() + 0.5, aparelho.getPos().getY() + 0.5, aparelho.getPos().getZ() + 0.5) < 64; }

        @Override
        public ItemStack transferStackInSlot(PlayerEntity p, int i) {
            Slot s = inventorySlots.get(i);
            if (s == null || !s.getHasStack()) return ItemStack.EMPTY;
            ItemStack a = s.getStack(), copia = a.copy();
            if (i == 0 ? !mergeItemStack(a, 1, 37, false) : !mergeItemStack(a, 0, 1, false)) return ItemStack.EMPTY;
            if (a.isEmpty()) s.putStack(ItemStack.EMPTY); else s.onSlotChanged();
            return copia;
        }
    }
}
