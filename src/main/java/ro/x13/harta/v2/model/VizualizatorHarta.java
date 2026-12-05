package ro.x13.harta.v2.model;

import lombok.SneakyThrows;
import ro.x13.harta.v2.algoritm.GeneratorRegiuniCore;

@FunctionalInterface
public interface VizualizatorHarta {
    void laActualizareHarta(HartaRegiuni hartaCurenta, int pasCurent, int totalPasi, String etapa);


    default void asteaptaCadru(String etapa) {
        int milisecunde = etapa.equals(GeneratorRegiuniCore.ETAPA_UMPLERE) ? 8 : 1;
        pauza(milisecunde);
    }

    @SneakyThrows
    static void pauza(int milisecunde) {
        if (milisecunde > 0) {
            Thread.sleep(milisecunde);
        }
    }
}
