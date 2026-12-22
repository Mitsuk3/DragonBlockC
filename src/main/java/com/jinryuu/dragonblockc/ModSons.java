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

    private static RegistryObject<SoundEvent> som(String nome) {
        return SONS.register(nome, () -> new SoundEvent(new ResourceLocation(DragonBlockC.MODID, nome)));
    }
}
