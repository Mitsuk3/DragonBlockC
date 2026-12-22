package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** 4 tipos de esfera (terra, Namekusei, e as duas de pedra) x 7 estrelas. */
public class ModEsferas {
    public static final String[] TIPOS = {"dragon_ball", "namek_dragon_ball", "dragon_ball_stone", "namek_dragon_ball_stone"};
    public static final Map<String, RegistryObject<Block>> BLOCOS = new LinkedHashMap<>();

    public static void carregar() {
        for (String tipo : TIPOS) {
            final boolean pedra = tipo.endsWith("_stone");
            final RegistryObject<Block> bloco = ModBlocks.BLOCKS.register(tipo, () -> new EsferaBlock(tipo,
                    Block.Properties.create(Material.ROCK).hardnessAndResistance(3.0f, 1200.0f)
                            .sound(SoundType.STONE).lightValue(pedra ? 0 : 7)));
            BLOCOS.put(tipo, bloco);
            for (int n = 1; n <= 7; n++) {
                final int estrelas = n;
                ModItems.ITEMS.register(tipo + "_" + n, () -> new EsferaItem(bloco.get(), estrelas,
                        new Item.Properties().group(DragonBlockC.ABA)));
            }
        }
    }
}
