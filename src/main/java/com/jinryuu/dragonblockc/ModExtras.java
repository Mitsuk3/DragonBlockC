package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.bicho.DinoEntity;
import com.jinryuu.dragonblockc.planta.Arvores;
import com.jinryuu.dragonblockc.planta.MudaBlock;
import com.jinryuu.dragonblockc.planta.MusgoBlock;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.fml.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Etapa 9: o que ainda faltava do original e segue sempre o mesmo molde (madeiras, pedras, pesos, scouters, discos, ovos). */
public class ModExtras {
    private static final Map<String, RegistryObject<Block>> BLOCOS = new LinkedHashMap<>();
    public static final List<RegistryObject<Item>> OVOS = new ArrayList<>();
    /** Desenhados com recorte de transparencia. */
    public static final List<String> RECORTADOS = new ArrayList<>();
    public static final String[] CORES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    private static final String[] SCOUTERS = {"red", "blue", "green", "pink", "purple", "yellow"};

    public static Block bloco(String nome) { return BLOCOS.get(nome).get(); }

    private static Item.Properties p() { return new Item.Properties().group(DragonBlockC.ABA); }

    private static RegistryObject<Block> semItem(String nome, Supplier<Block> b) {
        RegistryObject<Block> r = ModBlocks.BLOCKS.register(nome, b);
        BLOCOS.put(nome, r);
        return r;
    }

    private static RegistryObject<Block> reg(String nome, Supplier<Block> b) {
        RegistryObject<Block> r = semItem(nome, b);
        ModItems.ITEMS.register(nome, () -> new BlockItem(r.get(), p()));
        return r;
    }

    private static Block.Properties pedra(float dureza, float resistencia) {
        return Block.Properties.create(Material.ROCK).hardnessAndResistance(dureza, resistencia).harvestTool(ToolType.PICKAXE).sound(SoundType.STONE);
    }
    private static Block.Properties madeira() { return Block.Properties.create(Material.WOOD).hardnessAndResistance(2.0f, 3.0f).harvestTool(ToolType.AXE).sound(SoundType.WOOD); }
    private static Block.Properties planta() { return Block.Properties.create(Material.PLANTS).doesNotBlockMovement().tickRandomly().hardnessAndResistance(0.0f).sound(SoundType.PLANT); }

    public static void carregar() {
        for (Arvores a : Arvores.values()) {
            String n = a.name().toLowerCase(java.util.Locale.ROOT);
            RECORTADOS.add(n + "_sapling");
            reg(n + "_sapling", () -> new MudaBlock(a, planta()));
            if (a == Arvores.AJISA) continue; // tronco e folhas ja existiam
            reg(n + "_log", () -> new RotatedPillarBlock(madeira()));
            RegistryObject<Block> tabuas = reg(n + "_planks", () -> new Block(madeira()));
            RECORTADOS.add(n + "_leaves");
            reg(n + "_leaves", () -> new LeavesBlock(Block.Properties.create(Material.LEAVES).hardnessAndResistance(0.2f).tickRandomly().sound(SoundType.PLANT).notSolid()));
            reg(n + "_slab", () -> new SlabBlock(madeira()));
            reg(n + "_stairs", () -> new StairsBlock(() -> tabuas.get().getDefaultState(), madeira()));
            reg(n + "_fence", () -> new FenceBlock(madeira()));
            if (a == Arvores.BORDO) continue; // no original as ferramentas de bordo nao tem textura
            ModItems.ITEMS.register(n + "_sword", () -> new SwordItem(ModTiers.MADEIRA_NOBRE, 3, -2.4f, p()));
            ModItems.ITEMS.register(n + "_pickaxe", () -> new PickaxeItem(ModTiers.MADEIRA_NOBRE, 1, -2.8f, p()));
            ModItems.ITEMS.register(n + "_axe", () -> new AxeItem(ModTiers.MADEIRA_NOBRE, 6.0f, -3.2f, p()));
            ModItems.ITEMS.register(n + "_shovel", () -> new ShovelItem(ModTiers.MADEIRA_NOBRE, 1.5f, -3.0f, p()));
            ModItems.ITEMS.register(n + "_hoe", () -> new HoeItem(ModTiers.MADEIRA_NOBRE, -2.0f, p()));
        }
        ModItems.ITEMS.register("sakura_hammer", () -> new SwordItem(ModTiers.MADEIRA_NOBRE, 6, -3.2f, p()));
        reg("sakura_stone", () -> new Block(pedra(1.5f, 6)));

        // Kachi-katchin nao quebra com poder nenhum (resistencia acima do limite de ki.Destruicao).
        for (int i = 0; i < 16; i++) reg("kachi_katchin_" + i, () -> new Block(pedra(60, 6000).harvestLevel(3)));
        for (int i = 0; i < 3; i++) reg("katchin_block_" + i, () -> new Block(pedra(50, 2400).harvestLevel(3)));
        for (String c : CORES) { reg("colored_stone_" + c, () -> new Block(pedra(1.5f, 6))); reg("colored_stone2_" + c, () -> new Block(pedra(1.5f, 6))); }

        RECORTADOS.add("medical_moss_crop"); RECORTADOS.add("wild_medical_moss");
        semItem("medical_moss_crop", () -> new MusgoBlock(false, planta()));
        reg("wild_medical_moss", () -> new MusgoBlock(true, planta()));
        ModItems.ITEMS.register("medical_moss", () -> new MusgoItem(p()));
        Medicinal.registrar();
        // Pedras com padrao do original: nao se quebram com poder; uma tinta muda a cor.
        for (int i = 1; i <= 5; i++) for (int k = 0; k < 16; k++) { int n = i, cor = k; reg("pattern_stone" + i + "_" + CORES[k], () -> new PadraoBlock(n, cor, pedra(3, 6000000).harvestLevel(1))); }
        reg("namekian_throne", () -> new TronoBlock(pedra(3, 30).notSolid()));

        reg("gravity_device", () -> new com.jinryuu.dragonblockc.mundo.GravidadeBlock(Block.Properties.create(Material.IRON).hardnessAndResistance(4, 10).harvestTool(ToolType.PICKAXE).sound(SoundType.METAL)));

        for (int i = 2; i <= 3; i++) ModItems.ITEMS.register("alien_chip_" + i, () -> new Item(p()));
        for (int i = 0; i < SCOUTERS.length; i++) for (int n = 1; n <= 3; n++) {
            int cor = ScouterItem.CORES[i], nivel = n;
            String nome = "scouter_" + SCOUTERS[i];
            ModItems.ITEMS.register(n == 1 ? nome : nome + "_" + n, () -> new ScouterItem(nome, cor, nivel, p()));
        }

        peso("weight_shirt", EquipmentSlotType.CHEST, "", 100);
        peso("weight_bands", EquipmentSlotType.LEGS, "pulseiras", 200);
        peso("weight_shell", EquipmentSlotType.CHEST, "casco", 400);
        peso("weight_cape", EquipmentSlotType.CHEST, "capa", 1000);
        peso("weight_suit", EquipmentSlotType.CHEST, "", 5000);

        veste("vanity_coat", EquipmentSlotType.CHEST, "casaco21");
        veste("vanity_boots", EquipmentSlotType.FEET, "botas21");
        veste("vanity_halo", EquipmentSlotType.HEAD, "aureola");
        veste("vanity_angel_halo", EquipmentSlotType.CHEST, "anel_anjo");
        veste("vanity_barrier", EquipmentSlotType.CHEST, "barreira");
        veste("vanity_xmas_hat", EquipmentSlotType.HEAD, "natal_gorro");
        veste("vanity_xmas_sweater", EquipmentSlotType.CHEST, "natal_sueter");
        veste("vanity_xmas_long_sweater", EquipmentSlotType.CHEST, "natal_sueter_longo");
        veste("vanity_xmas_pants", EquipmentSlotType.LEGS, "natal_calca");
        veste("vanity_xmas_boots", EquipmentSlotType.FEET, "natal_botas");

        for (int i = 1; i <= 5; i++) {
            int n = i;
            ModItems.ITEMS.register("record_dbc" + i, () -> new MusicDiscItem(n, ModSons.DISCOS.get(n - 1), p().maxStackSize(1).rarity(Rarity.RARE)));
        }
        ovo("paozussauro", 0x8A6418, 0x3A2A10, DinoEntity.Especie.PAOZUSSAURO);
        ovo("parassauro", 0xC09838, 0xC8B888, DinoEntity.Especie.PARASSAURO);
        ovo("triceratope", 0x3A5070, 0xE89060, DinoEntity.Especie.TRICERATOPE);
        ovo("dente_de_sabre", 0xFF8000, 0xFFFFFF, DinoEntity.Especie.DENTE_DE_SABRE);
    }

    private static void peso(String id, EquipmentSlotType s, String veste, int kg) {
        ModItems.ITEMS.register(id, () -> new PesoItem(new RoupaMaterial("roupa_" + id), s, veste, kg, p()));
    }
    private static void veste(String id, EquipmentSlotType s, String veste) {
        ModItems.ITEMS.register(id, () -> new VesteItem(new RoupaMaterial("roupa_vazia"), s, veste, p()));
    }
    private static void ovo(String id, int a, int b, DinoEntity.Especie e) {
        OVOS.add(ModItems.ITEMS.register(id + "_spawn_egg", () -> new OvoItem(a, b, m -> DinoEntity.TIPOS.get(e).get().create(m), p())));
    }
}
