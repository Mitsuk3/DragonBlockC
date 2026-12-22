package com.jinryuu.dragonblockc;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lista de NPCs (id -> nome) lida de data/dragonblockc/npcs.json. */
public class Npcs {
    private static Map<String, String> nomes;
    private static final Map<String, String> MODELOS = new java.util.HashMap<>();

    /** Arquivo de geometria do NPC, ou null para usar o modelo do jogador. */
    public static String modelo(String id) { nomes(); return MODELOS.get(id); }

    public static synchronized Map<String, String> nomes() {
        if (nomes == null) {
            nomes = new LinkedHashMap<>();
            try (InputStreamReader r = new InputStreamReader(Npcs.class.getResourceAsStream("/data/dragonblockc/npcs.json"), StandardCharsets.UTF_8)) {
                for (JsonElement el : new JsonParser().parse(r).getAsJsonArray()) {
                    JsonObject o = el.getAsJsonObject();
                    nomes.put(o.get("id").getAsString(), o.get("nome").getAsString());
                    if (o.has("modelo")) MODELOS.put(o.get("id").getAsString(), o.get("modelo").getAsString());
                }
            } catch (Exception e) {
                throw new RuntimeException("Falha ao ler npcs.json", e);
            }
        }
        return nomes;
    }
}
