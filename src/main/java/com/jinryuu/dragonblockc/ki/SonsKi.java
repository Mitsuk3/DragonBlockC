package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.ModSons;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;

/** Sons originais que podem ser escolhidos no criador de tecnicas. A ordem fica salva: novos sempre no fim. */
public class SonsKi {
    /** Posicao 0 = silencio. O nome mostrado e "dragonblockc.som.&lt;nome&gt;". */
    public static final String[] CARGA = {"nenhum", "kamehameha", "galick", "makanko", "kienzan", "genki", "final_flash", "masenko", "supernova"};
    public static final String[] DISPARO = {"nenhum", "kamehameha", "rajada", "galick", "makanko", "kienzan", "dodonpa", "genki", "chuva", "final_flash", "masenko", "supernova", "raio_morte", "granada", "taiyoken", "brado"};

    @SuppressWarnings("unchecked")
    private static final RegistryObject<SoundEvent>[] C = new RegistryObject[]{null, ModSons.KI_KAMEHAMEHA_CARGA, ModSons.KI_GALICK_CARGA, ModSons.KI_MAKANKO_CARGA, ModSons.KI_KIENZAN_CARGA,
            ModSons.KI_GENKI_CARGA, ModSons.KI_FINAL_FLASH_CARGA, ModSons.KI_MASENKO_CARGA, ModSons.KI_SUPERNOVA_CARGA};
    @SuppressWarnings("unchecked")
    private static final RegistryObject<SoundEvent>[] D = new RegistryObject[]{null, ModSons.KI_KAMEHAMEHA, ModSons.KI_RAJADA, ModSons.KI_GALICK, ModSons.KI_MAKANKO, ModSons.KI_KIENZAN,
            ModSons.KI_DODONPA, ModSons.KI_GENKI, ModSons.KI_CHUVA, ModSons.KI_FINAL_FLASH, ModSons.KI_MASENKO, ModSons.KI_SUPERNOVA, ModSons.KI_RAIO_MORTE, ModSons.KI_GRANADA,
            ModSons.RACA_TAIYOKEN, ModSons.RACA_BRADO};

    static int valido(int i, int n) { return i >= 0 && i < n ? i : 0; }
    static SoundEvent carga(int i) { RegistryObject<SoundEvent> s = C[valido(i, C.length)]; return s == null ? null : s.get(); }
    static SoundEvent disparo(int i) { RegistryObject<SoundEvent> s = D[valido(i, D.length)]; return s == null ? null : s.get(); }
}
