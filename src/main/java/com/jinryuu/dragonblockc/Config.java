package com.jinryuu.dragonblockc;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/** config/dragonblockc-common.toml */
public class Config {
    public static final ForgeConfigSpec.BooleanValue DESTRUICAO, CHEFES_DESTROEM, CENAS;
    public static final ForgeConfigSpec.IntValue RAIO_MAXIMO, BLOCOS_POR_TICK;
    private static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("destruicao");
        DESTRUICAO = b.comment("Tecnicas de ki quebram blocos").define("ativa", true);
        CHEFES_DESTROEM = b.comment("Ataques de NPCs e chefes tambem quebram blocos").define("npcs", true);
        RAIO_MAXIMO = b.comment("Raio maximo de uma cratera, em blocos").defineInRange("raioMaximo", 20, 1, 48);
        BLOCOS_POR_TICK = b.comment("Blocos removidos por tick em cada mundo; diminua se o servidor travar").defineInRange("blocosPorTick", 3000, 100, 20000);
        b.pop();
        b.push("cenas");
        CENAS = b.comment("Cena na primeira vez em cada transformacao").define("ativas", true);
        b.pop();
        SPEC = b.build();
    }

    public static void registrar() { ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC); }
}
