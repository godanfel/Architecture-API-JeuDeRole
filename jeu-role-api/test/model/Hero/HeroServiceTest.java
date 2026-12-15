package model.Hero;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.Map;
import model.Exceptions.HeroNameAlreadyUsedException;
import org.junit.jupiter.api.Test;

class HeroServiceTest {

    private static final String A_NAME = "Aldric";
    private static final String ANOTHER_NAME = "Thorin";
    private static final int SOME_CHARACTERISTIC = 10;

    @Test
    void createHero_withNewName_isStored() {
        HeroService service = new HeroService();

        Hero hero = service.createHero(A_NAME, Species.HUMAIN, HeroClassCategory.GUERRIER, someCharacteristics());

        assertThat(service.findAll()).containsExactly(hero);
    }

    @Test
    void createHero_withNameAlreadyUsed_isRefused() {
        HeroService service = new HeroService();
        service.createHero(A_NAME, Species.HUMAIN, HeroClassCategory.GUERRIER, someCharacteristics());

        assertThrows(HeroNameAlreadyUsedException.class,
                () -> service.createHero(A_NAME, Species.ELFE, HeroClassCategory.MAGE, someCharacteristics()));
    }

    @Test
    void createHero_withNameAlreadyUsed_doesNotAddSecondHero() {
        HeroService service = new HeroService();
        service.createHero(A_NAME, Species.HUMAIN, HeroClassCategory.GUERRIER, someCharacteristics());

        assertThrows(HeroNameAlreadyUsedException.class,
                () -> service.createHero(A_NAME, Species.ELFE, HeroClassCategory.MAGE, someCharacteristics()));

        assertThat(service.findAll()).hasSize(1);
    }

    @Test
    void createHero_withDifferentNames_bothAreStored() {
        HeroService service = new HeroService();

        service.createHero(A_NAME, Species.HUMAIN, HeroClassCategory.GUERRIER, someCharacteristics());
        service.createHero(ANOTHER_NAME, Species.NAIN, HeroClassCategory.CLERC, someCharacteristics());

        assertThat(service.findAll()).hasSize(2);
    }

    @Test
    void createHero_withInvalidName_throwsHeroNameInvalidException() {
        HeroService service = new HeroService();

        assertThrows(HeroNameInvalidException.class,
                () -> service.createHero("Mage123", Species.HUMAIN, HeroClassCategory.MAGE, someCharacteristics()));
    }

    private static Map<HeroCaracteristic, Integer> someCharacteristics() {
        Map<HeroCaracteristic, Integer> characteristics = new EnumMap<>(HeroCaracteristic.class);
        for (HeroCaracteristic characteristic : HeroCaracteristic.values()) {
            characteristics.put(characteristic, SOME_CHARACTERISTIC);
        }
        return characteristics;
    }
}
