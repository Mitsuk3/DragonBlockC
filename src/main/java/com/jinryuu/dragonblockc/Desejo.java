package com.jinryuu.dragonblockc;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Desejos do mod original (mesmos itens e quantidades de DBCH.wishInit).
 * O nome exibido vem de "dragonblockc.desejo.&lt;id&gt;".
 */
public enum Desejo {
    DIAMANTES("diamantes", () -> Items.DIAMOND, 3, true, true),
    CHIP("chip", () -> ModItems.ALIEN_CHIP_1.get(), 3, true, true),
    WARENAI("warenai", () -> ModItems.WARENAI_CRYSTAL.get(), 5, true, true),
    SENZU("senzu", () -> ModItems.SENZU.get(), 3, true, true),
    KATCHIN("katchin", () -> ModItems.KATCHIN_SHARD.get(), 1, true, true),
    COR_AURA("cor_aura", null, 0, true, true),
    JANEMBA("janemba", () -> ModItems.JANEMBA_ESSENCE.get(), 5, true, true),
    CLAVA("clava", () -> ModItems.SMALL_CLUB.get(), 1, true, true),
    BASTAO("bastao", () -> ModItems.POWER_POLE.get(), 1, true, false),
    LANCA("lanca", () -> ModItems.EVIL_SPEAR.get(), 1, false, true),
    /** Guarda uma vida: a proxima morte e desfeita na hora. */
    REVIVER("reviver", null, 0, true, true),
    /** Volta as cores originais do personagem (no mod antigo, so da forma final arcosiana). */
    CORES("cores", null, 0, true, true),
    /** 25% do que ja foi treinado, em TP. */
    PODER("poder", null, 0, false, true),
    // Etapa 9
    REVIVER_OUTRO("reviver_outro", null, 0, true, true),
    REVIVER_TODOS("reviver_todos", null, 0, false, true),
    CRIANCA("crianca", null, 0, true, true),
    JOVEM("jovem", null, 0, true, true),
    ADULTO("adulto", null, 0, true, true),
    VELHO("velho", null, 0, true, true),
    PLANETA("planeta", null, 0, true, true);

    public final String id;
    public final int quantidade;
    private final Supplier<Item> item;
    private final boolean shenron, porunga;

    Desejo(String id, Supplier<Item> item, int quantidade, boolean shenron, boolean porunga) {
        this.id = id; this.item = item; this.quantidade = quantidade; this.shenron = shenron; this.porunga = porunga;
    }

    public boolean disponivel(boolean ehPorunga) { return ehPorunga ? porunga : shenron; }

    /** Vazio quando o desejo nao e um item. */
    public ItemStack criarItem() { return item == null ? ItemStack.EMPTY : new ItemStack(item.get(), quantidade); }

    public static List<Desejo> lista(boolean ehPorunga) {
        List<Desejo> l = new ArrayList<>();
        for (Desejo d : values()) if (d.disponivel(ehPorunga)) l.add(d);
        return l;
    }

    public static Desejo porOrdinal(int o) { return o >= 0 && o < values().length ? values()[o] : null; }
}
