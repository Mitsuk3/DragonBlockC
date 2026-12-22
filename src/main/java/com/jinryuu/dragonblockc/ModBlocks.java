package com.jinryuu.dragonblockc;

import net.minecraft.block.Block;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = new DeferredRegister<>(ForgeRegistries.BLOCKS, DragonBlockC.MODID);

    private static Block.Properties pedra(float dureza, int nivel) {
        return Block.Properties.create(Material.ROCK).hardnessAndResistance(dureza, 6.0f)
                .harvestTool(ToolType.PICKAXE).harvestLevel(nivel).sound(SoundType.STONE);
    }

    private static Block.Properties metal(int nivel) {
        return Block.Properties.create(Material.IRON).hardnessAndResistance(5.0f, 6.0f)
                .harvestTool(ToolType.PICKAXE).harvestLevel(nivel).sound(SoundType.METAL);
    }

    private static RegistryObject<Block> reg(String nome, Supplier<Block> bloco) {
        RegistryObject<Block> obj = BLOCKS.register(nome, bloco);
        ModItems.ITEMS.register(nome, () -> new BlockItem(obj.get(), new Item.Properties().group(DragonBlockC.ABA)));
        return obj;
    }

    public static final RegistryObject<Block> ALIEN_STONE = reg("alien_stone", () -> new Block(pedra(1.5f, 0)));
    public static final RegistryObject<Block> ALIEN_COBBLESTONE = reg("alien_cobblestone", () -> new Block(pedra(2.0f, 0)));
    public static final RegistryObject<Block> NAMEK_DIRT = reg("namek_dirt", () -> new Block(
            Block.Properties.create(Material.EARTH).hardnessAndResistance(0.5f).harvestTool(ToolType.SHOVEL).sound(SoundType.GROUND)));
    public static final RegistryObject<Block> NAMEK_STONE = reg("namek_stone", () -> new Block(pedra(1.5f, 0)));
    public static final RegistryObject<Block> NAMEK_GRASS = reg("namek_grass", () -> new Block(
            Block.Properties.create(Material.ORGANIC).hardnessAndResistance(0.6f).harvestTool(ToolType.SHOVEL).sound(SoundType.PLANT)));
    public static final RegistryObject<Block> NAMEK_LOG = reg("namek_log", () -> new RotatedPillarBlock(
            Block.Properties.create(Material.WOOD).hardnessAndResistance(2.0f).harvestTool(ToolType.AXE).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> NAMEK_LEAVES = reg("namek_leaves", () -> new LeavesBlock(
            Block.Properties.create(Material.LEAVES).hardnessAndResistance(0.2f).tickRandomly().sound(SoundType.PLANT).notSolid()));

    public static final RegistryObject<Block> JJAY_ORE = reg("jjay_ore", () -> new Block(pedra(3.0f, 0)));
    public static final RegistryObject<Block> DLOG_ORE = reg("dlog_ore", () -> new Block(pedra(3.0f, 1)));
    public static final RegistryObject<Block> LEHNORI_ORE = reg("lehnori_ore", () -> new Block(pedra(3.0f, 1)));
    public static final RegistryObject<Block> DNOMAI_ORE = reg("dnomai_ore", () -> new Block(pedra(3.0f, 2)));
    public static final RegistryObject<Block> WARENAI_ORE = reg("warenai_ore", () -> new Block(pedra(3.0f, 2)));

    public static final RegistryObject<Block> JJAY_BLOCK = reg("jjay_block", () -> new Block(metal(0)));
    public static final RegistryObject<Block> DLOG_BLOCK = reg("dlog_block", () -> new Block(metal(1)));
    public static final RegistryObject<Block> LEHNORI_BLOCK = reg("lehnori_block", () -> new Block(metal(1)));
    public static final RegistryObject<Block> DNOMAI_BLOCK = reg("dnomai_block", () -> new Block(metal(2)));

    public static final RegistryObject<Block> HEALING_POD = reg("healing_pod", () -> new VagemCuraBlock(
            Block.Properties.create(Material.IRON).hardnessAndResistance(4.0f, 8.0f).harvestTool(ToolType.PICKAXE).sound(SoundType.METAL).lightValue(6)));
    public static final RegistryObject<Block> YELLOW_CLOUD = reg("yellow_cloud", () -> new Block(
            Block.Properties.create(Material.GLASS).hardnessAndResistance(0.3f).sound(SoundType.CLOTH).notSolid()));

    /** Mar de nuvens do Outro Mundo: nao segura ninguem. */
    public static final RegistryObject<Block> NUVEM_ALEM = reg("nuvem_alem", () -> new com.jinryuu.dragonblockc.mundo.NuvemAlemBlock(
            Block.Properties.create(Material.GLASS).hardnessAndResistance(0.1f).doesNotBlockMovement().sound(SoundType.CLOTH).notSolid()));
    public static final RegistryObject<Block> PORTA_DO_TEMPO = reg("porta_do_tempo", () -> new com.jinryuu.dragonblockc.mundo.PortaTempoBlock(
            Block.Properties.create(Material.PORTAL).hardnessAndResistance(-1.0f, 3600000.0f).doesNotBlockMovement().sound(SoundType.GLASS).lightValue(12).notSolid()));
}
