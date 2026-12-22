package com.jinryuu.dragonblockc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Registra todos os Gis e roupas a partir de data/dragonblockc/outfits.json. */
public class ModRoupas {
    public static final List<RegistryObject<Item>> TINGIVEIS = new ArrayList<>();

    public static void carregar() {
        try (InputStreamReader leitor = new InputStreamReader(
                ModRoupas.class.getResourceAsStream("/data/dragonblockc/outfits.json"), StandardCharsets.UTF_8)) {
            JsonArray lista = new JsonParser().parse(leitor).getAsJsonArray();
            Map<String, RoupaMaterial> materiais = new HashMap<>();
            for (JsonElement el : lista) {
                JsonObject o = el.getAsJsonObject();
                final String id = o.get("id").getAsString();
                final RoupaMaterial material = materiais.computeIfAbsent(o.get("base").getAsString(), RoupaMaterial::new);
                final EquipmentSlotType slot = EquipmentSlotType.valueOf(o.get("slot").getAsString());
                final boolean tingivel = o.get("tingivel").getAsBoolean();
                RegistryObject<Item> obj = ModItems.ITEMS.register(id, () -> {
                    Item.Properties props = new Item.Properties().group(DragonBlockC.ABA);
                    return tingivel ? new RoupaTingivelItem(material, slot, props) : new RoupaItem(material, slot, props);
                });
                if (tingivel) TINGIVEIS.add(obj);
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao ler outfits.json", e);
        }
    }
}
