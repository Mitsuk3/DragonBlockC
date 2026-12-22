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

    private static RegistryObject<SoundEvent> som(String nome) {
        return SONS.register(nome, () -> new SoundEvent(new ResourceLocation(DragonBlockC.MODID, nome)));
    }
}
