package com.jinryuu.dragonblockc;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModSons {
    public static final DeferredRegister<SoundEvent> SONS = new DeferredRegister<>(ForgeRegistries.SOUND_EVENTS, DragonBlockC.MODID);

    public static final RegistryObject<SoundEvent> DRAGAO_INVOCAR = som("dragao.invocar");
    public static final RegistryObject<SoundEvent> DRAGAO_CONCEDER = som("dragao.conceder");
    public static final RegistryObject<SoundEvent> DRAGAO_PARTIR = som("dragao.partir");

    public static final RegistryObject<SoundEvent> KI_RAJADA = som("ki.rajada");
    public static final RegistryObject<SoundEvent> KI_KAMEHAMEHA_CARGA = som("ki.kamehameha_carga");
    public static final RegistryObject<SoundEvent> KI_KAMEHAMEHA = som("ki.kamehameha");
    public static final RegistryObject<SoundEvent> KI_GALICK_CARGA = som("ki.galick_carga");
    public static final RegistryObject<SoundEvent> KI_GALICK = som("ki.galick");
    public static final RegistryObject<SoundEvent> KI_MAKANKO_CARGA = som("ki.makanko_carga");
    public static final RegistryObject<SoundEvent> KI_MAKANKO = som("ki.makanko");
    public static final RegistryObject<SoundEvent> KI_KIENZAN_CARGA = som("ki.kienzan_carga");
    public static final RegistryObject<SoundEvent> KI_KIENZAN = som("ki.kienzan");
    public static final RegistryObject<SoundEvent> KI_DODONPA = som("ki.dodonpa");
    public static final RegistryObject<SoundEvent> KI_GENKI_CARGA = som("ki.genki_carga");
    public static final RegistryObject<SoundEvent> KI_GENKI = som("ki.genki");
    public static final RegistryObject<SoundEvent> KI_CHUVA = som("ki.chuva");
    public static final RegistryObject<SoundEvent> KI_EXPLOSAO = som("ki.explosao");

    public static final RegistryObject<SoundEvent> MOV_DASH = som("mov.dash");
    public static final RegistryObject<SoundEvent> MOV_TELEPORTE = som("mov.teleporte");
    public static final RegistryObject<SoundEvent> MOV_VOO = som("mov.voo");
    public static final RegistryObject<SoundEvent> MOV_MIRA = som("mov.mira");
    public static final RegistryObject<SoundEvent> MOV_BLOQUEIO = som("mov.bloqueio");
    public static final RegistryObject<SoundEvent> LUTA_SOCO = som("luta.soco");
    public static final RegistryObject<SoundEvent> LUTA_FINALIZADOR = som("luta.finalizador");
    public static final RegistryObject<SoundEvent> FORMA_SUBIR = som("forma.subir");
    public static final RegistryObject<SoundEvent> FORMA_DESCER = som("forma.descer");
    public static final RegistryObject<SoundEvent> FORMA_CARGA = som("forma.carga");
    public static final RegistryObject<SoundEvent> FORMA_PODER = som("forma.poder");
    public static final RegistryObject<SoundEvent> FORMA_EXPLOSAO = som("forma.explosao");
    public static final RegistryObject<SoundEvent> FORMA_RAIO = som("forma.raio");
    public static final RegistryObject<SoundEvent> FORMA_AURA = som("forma.aura");
    public static final RegistryObject<SoundEvent> RACA_BRADO = som("raca.brado");
    public static final RegistryObject<SoundEvent> RACA_TAIYOKEN = som("raca.taiyoken");
    public static final RegistryObject<SoundEvent> RACA_REGENERAR = som("raca.regenerar");
    public static final RegistryObject<SoundEvent> RACA_PSIQUICO = som("raca.psiquico");
    public static final RegistryObject<SoundEvent> RACA_ABSORVER = som("raca.absorver");
    public static final RegistryObject<SoundEvent> KI_FINAL_FLASH_CARGA = som("ki.final_flash_carga");
    public static final RegistryObject<SoundEvent> KI_FINAL_FLASH = som("ki.final_flash");
    public static final RegistryObject<SoundEvent> KI_MASENKO_CARGA = som("ki.masenko_carga");
    public static final RegistryObject<SoundEvent> KI_MASENKO = som("ki.masenko");
    public static final RegistryObject<SoundEvent> KI_SUPERNOVA_CARGA = som("ki.supernova_carga");
    public static final RegistryObject<SoundEvent> KI_SUPERNOVA = som("ki.supernova");
    public static final RegistryObject<SoundEvent> KI_RAIO_MORTE = som("ki.raio_morte");
    public static final RegistryObject<SoundEvent> KI_GRANADA = som("ki.granada");
    public static final RegistryObject<SoundEvent> MUSICA_BATALHA = som("musica.batalha");

    public static final RegistryObject<SoundEvent> FUSAO_COMECO = som("fusao.comeco");
    public static final RegistryObject<SoundEvent> FUSAO_FIM = som("fusao.fim");

    public static final java.util.List<RegistryObject<SoundEvent>> DISCOS = new java.util.ArrayList<>();
    static { for (int i = 1; i <= 5; i++) DISCOS.add(som("disco." + i)); }
    public static final RegistryObject<SoundEvent> OOZARU_RUGIDO = som("oozaru.rugido");
    /** voz, dor e morte de cada bicho, pelo id da especie. */
    public static final java.util.Map<String, RegistryObject<SoundEvent>> DINOS = new java.util.HashMap<>();
    static { for (String b : new String[]{"paozussauro", "parassauro", "triceratope", "dente_de_sabre"}) for (String q : new String[]{"voz", "dor", "morte"}) DINOS.put(b + "." + q, som("dino." + b + "." + q)); }
    public static final RegistryObject<SoundEvent> SCOUTER_LIGAR = som("scouter.ligar");

    /** Toca na posicao da entidade, para todos em volta (use so no servidor). */
    public static void tocar(net.minecraft.entity.Entity e, SoundEvent s, float volume) {
        e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, net.minecraft.util.SoundCategory.PLAYERS, volume, 0.95f + e.world.rand.nextFloat() * 0.1f);
    }

    private static RegistryObject<SoundEvent> som(String nome) {
        return SONS.register(nome, () -> new SoundEvent(new ResourceLocation(DragonBlockC.MODID, nome)));
    }
}
