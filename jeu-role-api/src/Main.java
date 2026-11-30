
import model.*;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        HeroService heroService = new HeroService();

        System.out.println("Entrez le nom de votre héros :");
        String nom = scanner.nextLine();

        Map<HeroCaracteristic, Integer> characteristics = Map.of(
                HeroCaracteristic.DEXTERITE, 9,
                HeroCaracteristic.INTELLIGENCE, 16,
                HeroCaracteristic.FORCE, 12,
                HeroCaracteristic.CHARISME, 13,
                HeroCaracteristic.SAGESSE, 11,
                HeroCaracteristic.CONSTITUTION, 17
        );

        try {
            Hero humain = heroService.createHero(
                    nom,
                    Species.HUMAIN,
                    HeroClassCategory.MAGE,
                    characteristics
            );

            System.out.println("Héros créé : " + humain.getName());
            System.out.println(humain.getHeroClass());
            System.out.println(humain.getMaxHP());
            System.out.println(humain.getCurrentHP());
            System.out.println(humain.getMaxMagicPoints());
            System.out.println(humain.getEquippedWeapon());
            System.out.println(humain.getAllowedWeaponCategories());
            System.out.println(humain.getEquippedArmour());
            System.out.println(humain.getAllowedArmourCategories());
            System.out.println(humain.getCharacteristics());

        } catch (IllegalArgumentException e) {
            System.out.println("Impossible de créer le héros : " + e.getMessage());
        }

        scanner.close();
    }
}
