package com.jinryuu.dragonblockc.client;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/** config/dragonblockc-client.toml: aparencia das barras e efeitos, mudados na pagina Ajustes. */
public class Ajustes {
    static final ForgeConfigSpec.IntValue ENERGIA, CORPO, X, Y, TAMANHO, IMPACTO, MIRA;
    static final ForgeConfigSpec.BooleanValue TEXTOS, TECNICAS, ICONES, SAGA, NUMEROS, CORACOES, CAMERA_VOO, DICAS;
    static final ForgeConfigSpec.IntValue AVISO_LIDO;
    private static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("barras");
        ENERGIA = b.comment("Barra de ki: 0 fina, 1 larga, 2 com esfera, 3 redonda (estilo novo do original)").defineInRange("energia", 0, 0, 3);
        CORPO = b.comment("Barras de vida e vigor: 0 a 3, os quatro desenhos do original").defineInRange("corpo", 0, 0, 3);
        X = b.defineInRange("x", 10, 0, 1000);
        Y = b.defineInRange("y", 10, 0, 1000);
        TAMANHO = b.comment("Tamanho das barras em %").defineInRange("tamanho", 100, 50, 200);
        MIRA = b.comment("Desenho em volta do alvo travado: 1 a 6, 0 = nenhum").defineInRange("mira", 1, 0, 6);
        TEXTOS = b.define("textos", true);
        TECNICAS = b.define("tecnicas", true);
        ICONES = b.define("icones", true);
        SAGA = b.define("saga", true);
        CORACOES = b.comment("Mantem tambem os coracoes do jogo").define("coracoes", false);
        b.pop();
        b.push("efeitos");
        IMPACTO = b.comment("Forca do tremor e do clarao nos golpes, em %").defineInRange("impacto", 100, 0, 200);
        NUMEROS = b.define("numerosDeDano", true);
        CAMERA_VOO = b.comment("A camera inclina nas curvas e abre o campo de visao no voo rapido").define("cameraDoVoo", true);
        DICAS = b.define("dicas", true);
        AVISO_LIDO = b.defineInRange("novidadesLidas", 0, 0, 100000);
        b.pop();
        SPEC = b.build();
    }

    public static void registrar() { ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC); }
    static <T> void mudar(ForgeConfigSpec.ConfigValue<T> c, T v) { c.set(v); c.save(); }
}
