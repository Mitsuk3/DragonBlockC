package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.mundo.NaveItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Food;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = new DeferredRegister<>(ForgeRegistries.ITEMS, DragonBlockC.MODID);

    private static RegistryObject<Item> simples(String nome) {
        return ITEMS.register(nome, () -> new Item(new Item.Properties().group(DragonBlockC.ABA)));
    }

    private static RegistryObject<Item> carne(String nome, int fome, float saturacao) {
        return ITEMS.register(nome, () -> new Item(new Item.Properties().group(DragonBlockC.ABA)
                .food(new Food.Builder().hunger(fome).saturation(saturacao).meat().build())));
    }

    public static final RegistryObject<Item> JJAY = simples("jjay");
    public static final RegistryObject<Item> DLOG_INGOT = simples("dlog_ingot");
    public static final RegistryObject<Item> LEHNORI_INGOT = simples("lehnori_ingot");
    public static final RegistryObject<Item> DNOMAI_INGOT = simples("dnomai_ingot");
    public static final RegistryObject<Item> WARENAI_CRYSTAL = simples("warenai_crystal");
    public static final RegistryObject<Item> KATCHIN_SHARD = simples("katchin_shard");
    public static final RegistryObject<Item> WARENAI_FABRIC = simples("warenai_fabric");
    public static final RegistryObject<Item> STRONG_FABRIC = simples("strong_fabric");
    public static final RegistryObject<Item> MEDICAL_MOSS = simples("medical_moss");

    public static final RegistryObject<Item> DINO_MEAT = carne("dino_meat", 3, 0.3f);
    public static final RegistryObject<Item> DINO_MEAT_COOKED = carne("dino_meat_cooked", 8, 0.8f);
    public static final RegistryObject<Item> DINO_MEAT_BIG = carne("dino_meat_big", 5, 0.4f);
    public static final RegistryObject<Item> DINO_MEAT_COOKED_BIG = carne("dino_meat_cooked_big", 12, 0.9f);

    public static final RegistryObject<Item> SENZU = ITEMS.register("senzu",
            () -> new SenzuItem(new Item.Properties().group(DragonBlockC.ABA).maxStackSize(16)
                    .food(new Food.Builder().hunger(20).saturation(1.0f).setAlwaysEdible().build())));

    // ---------- Etapa 2: ferramentas, armaduras, armas ----------
    private static Item.Properties p() { return new Item.Properties().group(DragonBlockC.ABA); }

    private static RegistryObject<Item> pico(String n, ModTiers t) {
        return ITEMS.register(n, () -> new PickaxeItem(t, 1, -2.8f, p()));
    }
    private static RegistryObject<Item> machado(String n, ModTiers t) {
        return ITEMS.register(n, () -> new AxeItem(t, 5.0f, -3.0f, p()));
    }
    private static RegistryObject<Item> espada(String n, ModTiers t, int dano, float vel) {
        return ITEMS.register(n, () -> new SwordItem(t, dano, vel, p()));
    }
    private static RegistryObject<Item> armadura(String n, ModArmorMaterials m, EquipmentSlotType s) {
        return ITEMS.register(n, () -> new ArmorItem(m, s, p()));
    }

    public static final RegistryObject<Item> DLOG_PICKAXE = pico("dlog_pickaxe", ModTiers.DLOG);
    public static final RegistryObject<Item> DLOG_AXE = machado("dlog_axe", ModTiers.DLOG);
    public static final RegistryObject<Item> DLOG_SWORD = espada("dlog_sword", ModTiers.DLOG, 3, -2.4f);
    public static final RegistryObject<Item> DLOG_HELMET = armadura("dlog_helmet", ModArmorMaterials.DLOG, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> DLOG_CHESTPLATE = armadura("dlog_chestplate", ModArmorMaterials.DLOG, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> DLOG_LEGGINGS = armadura("dlog_leggings", ModArmorMaterials.DLOG, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> DLOG_BOOTS = armadura("dlog_boots", ModArmorMaterials.DLOG, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> LEHNORI_PICKAXE = pico("lehnori_pickaxe", ModTiers.LEHNORI);
    public static final RegistryObject<Item> LEHNORI_AXE = machado("lehnori_axe", ModTiers.LEHNORI);
    public static final RegistryObject<Item> LEHNORI_SWORD = espada("lehnori_sword", ModTiers.LEHNORI, 3, -2.4f);
    public static final RegistryObject<Item> LEHNORI_HELMET = armadura("lehnori_helmet", ModArmorMaterials.LEHNORI, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> LEHNORI_CHESTPLATE = armadura("lehnori_chestplate", ModArmorMaterials.LEHNORI, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> LEHNORI_LEGGINGS = armadura("lehnori_leggings", ModArmorMaterials.LEHNORI, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> LEHNORI_BOOTS = armadura("lehnori_boots", ModArmorMaterials.LEHNORI, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> DNOMAI_PICKAXE = pico("dnomai_pickaxe", ModTiers.DNOMAI);
    public static final RegistryObject<Item> DNOMAI_AXE = machado("dnomai_axe", ModTiers.DNOMAI);
    public static final RegistryObject<Item> DNOMAI_SWORD = espada("dnomai_sword", ModTiers.DNOMAI, 3, -2.4f);
    public static final RegistryObject<Item> DNOMAI_HELMET = armadura("dnomai_helmet", ModArmorMaterials.DNOMAI, EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> DNOMAI_CHESTPLATE = armadura("dnomai_chestplate", ModArmorMaterials.DNOMAI, EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> DNOMAI_LEGGINGS = armadura("dnomai_leggings", ModArmorMaterials.DNOMAI, EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> DNOMAI_BOOTS = armadura("dnomai_boots", ModArmorMaterials.DNOMAI, EquipmentSlotType.FEET);
    public static final RegistryObject<Item> KATANA = espada("katana", ModTiers.KATANA, 3, -1.8f);
    public static final RegistryObject<Item> BRAVE_SWORD = espada("brave_sword", ModTiers.BRAVE, 3, -2.2f);
    public static final RegistryObject<Item> Z_SWORD = espada("z_sword", ModTiers.Z_SWORD, 4, -2.2f);
    public static final RegistryObject<Item> EVIL_SPEAR = espada("evil_spear", ModTiers.EVIL, 3, -2.4f);
    public static final RegistryObject<Item> DIMENSION_SWORD = espada("dimension_sword", ModTiers.DIMENSION, 4, -2.0f);
    public static final RegistryObject<Item> SMALL_CLUB = espada("small_club", ModTiers.CLAVA, 1, -2.6f);

    public static final RegistryObject<Item> POWER_POLE = espada("power_pole", ModTiers.BASTAO, 3, -2.2f);
    public static final RegistryObject<Item> NAVE_ESPACIAL = ITEMS.register("nave_espacial", () -> new NaveItem(p().maxStackSize(1)));
    public static final RegistryObject<Item> NUVEM_VOADORA = ITEMS.register("nuvem_voadora", () -> new NuvemItem(false, p().maxStackSize(1)));
    public static final RegistryObject<Item> NUVEM_NEGRA = ITEMS.register("nuvem_negra", () -> new NuvemItem(true, p().maxStackSize(1)));
    public static final RegistryObject<Item> POTARA = ITEMS.register("potara", () -> new Item(p().maxStackSize(1)));
    public static final RegistryObject<Item> ALIEN_CHIP_1 = simples("alien_chip_1");

    public static final RegistryObject<Item> KATANA_BLADE = simples("katana_blade");
    public static final RegistryObject<Item> KATANA_HILT = simples("katana_hilt");
    public static final RegistryObject<Item> BRAVE_SWORD_BLADE = simples("brave_sword_blade");
    public static final RegistryObject<Item> BRAVE_SWORD_HILT = simples("brave_sword_hilt");
    public static final RegistryObject<Item> Z_SWORD_HILT = simples("z_sword_hilt");
    public static final RegistryObject<Item> JANEMBA_ESSENCE = simples("janemba_essence");
    public static final RegistryObject<Item> DRAGON_RADAR = ITEMS.register("dragon_radar",
            () -> new RadarItem(new Item.Properties().group(DragonBlockC.ABA).maxStackSize(1)));
    public static final RegistryObject<Item> SCOUTER_RED = simples("scouter_red"); // efeito vem com o JRMCore
    public static final RegistryObject<Item> SCOUTER_BLUE = simples("scouter_blue"); // efeito vem com o JRMCore
    public static final RegistryObject<Item> SCOUTER_GREEN = simples("scouter_green"); // efeito vem com o JRMCore
    public static final RegistryObject<Item> SCOUTER_PINK = simples("scouter_pink"); // efeito vem com o JRMCore
    public static final RegistryObject<Item> SCOUTER_PURPLE = simples("scouter_purple"); // efeito vem com o JRMCore
    public static final RegistryObject<Item> SCOUTER_YELLOW = simples("scouter_yellow"); // efeito vem com o JRMCore
}
