package com.jinryuu.dragonblockc;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/** Roupa de treino pesada: cada 100 kg contam como 1 G a mais (ver mundo.Gravidade). */
public class PesoItem extends VesteItem {
    public final int quilos;

    public PesoItem(IArmorMaterial m, EquipmentSlotType s, String veste, int quilos, Properties p) { super(m, s, veste, p); this.quilos = quilos; }

    /** Os pesos dados pelos mestres tem o peso que o jogador pediu. 0 se nao for um peso. */
    public static int quilos(ItemStack i) {
        if (!(i.getItem() instanceof PesoItem)) return 0;
        return i.hasTag() && i.getTag().contains("dbcPeso") ? i.getTag().getInt("dbcPeso") : ((PesoItem) i.getItem()).quilos;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void addInformation(ItemStack i, @Nullable World m, List<ITextComponent> dicas, ITooltipFlag modo) { dicas.add(new TranslationTextComponent("dragonblockc.peso", quilos(i))); }
}
