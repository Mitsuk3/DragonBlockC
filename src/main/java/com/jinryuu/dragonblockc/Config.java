package com.jinryuu.dragonblockc;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/** config/dragonblockc-common.toml */
public class Config {
    public static final ForgeConfigSpec.BooleanValue DESTRUICAO, CHEFES_DESTROEM, CENAS, OUTRO_MUNDO, CONSTRUCOES, PRESSAO;
    public static final ForgeConfigSpec.IntValue RAIO_MAXIMO, BLOCOS_POR_TICK, ESPERA_ENMA, MINUTOS_SALA, PRESSAO_PONTOS, PRESSAO_RAIO;
    private static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("destruicao");
        DESTRUICAO = b.comment("Tecnicas de ki quebram blocos").define("ativa", true);
        CHEFES_DESTROEM = b.comment("Ataques de NPCs e chefes tambem quebram blocos").define("npcs", true);
        RAIO_MAXIMO = b.comment("Raio maximo de uma cratera, em blocos").defineInRange("raioMaximo", 20, 1, 48);
        BLOCOS_POR_TICK = b.comment("Blocos removidos por tick em cada mundo; diminua se o servidor travar").defineInRange("blocosPorTick", 3000, 100, 20000);
        PRESSAO = b.comment("Carregar o ki quebra o chao em volta de quem passa do limite abaixo").define("pressaoDoKi", true);
        PRESSAO_PONTOS = b.comment("Soma de pontos de atributo a partir da qual isso acontece").defineInRange("pressaoPontos", 1000, 1, Integer.MAX_VALUE);
        PRESSAO_RAIO = b.comment("Raio maximo da cratera de pressao, em blocos").defineInRange("pressaoRaioMaximo", 14, 2, 32);
        b.pop();
        b.push("cenas");
        CENAS = b.comment("Cena na primeira vez em cada transformacao").define("ativas", true);
        b.pop();
        b.push("mundo");
        OUTRO_MUNDO = b.comment("Quem morre acorda no Outro Mundo").define("outroMundo", true);
        ESPERA_ENMA = b.comment("Segundos ate o Enma deixar voltar a vida").defineInRange("esperaEnma", 120, 0, 86400);
        MINUTOS_SALA = b.comment("Minutos por visita a Sala do Tempo").defineInRange("minutosSala", 10, 1, 240);
        CONSTRUCOES = b.comment("Coloca as construcoes originais (Plataforma do Kami perto de 0, 0; casas e arena longe dali)").define("construcoes", true);
        b.pop();
        SPEC = b.build();
    }

    public static void registrar() { ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC); }
}
