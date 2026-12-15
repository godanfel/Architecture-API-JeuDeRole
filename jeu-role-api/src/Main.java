
import java.util.Map;
import model.Hero.*;

public class Main {

    public static void main(String[] args) {

        // =====================================
        // 1. CREATION DU HEROS
        // =====================================

        HeroName daniel = new HeroName("James");

        Hero humain = new Hero(
                daniel,
                Species.HUMAIN,
                HeroClassCategory.MAGE,
                Map.of(
                        HeroCaracteristic.DEXTERITE, 9,
                        HeroCaracteristic.INTELLIGENCE, 16,
                        HeroCaracteristic.FORCE, 12,
                        HeroCaracteristic.CHARISME, 13,
                        HeroCaracteristic.SAGESSE, 11,
                        HeroCaracteristic.CONSTITUTION, 17
                )
        );

        // =====================================
        // 2. INFORMATIONS GENERALES
        // =====================================

        System.out.println("===== INFORMATIONS DU HEROS =====");

        System.out.println("Nom : " + humain.getName());
        System.out.println("Classe : " + humain.getHeroClass());

        // =====================================
        // 3. POINTS DE VIE
        // =====================================

        System.out.println("\n===== POINTS DE VIE =====");

        System.out.println("PV maximum : " + humain.getMaxHP());
        System.out.println("PV actuels : " + humain.getCurrentHP());

        // =====================================
        // 4. POINTS DE MAGIE
        // =====================================

        System.out.println("\n===== POINTS DE MAGIE =====");

        System.out.println("PM maximum : " + humain.getMaxMagicPoints());
        System.out.println("PM actuels : " + humain.getCurrentMagicPoints());

        // =====================================
        // 5. ARMES
        // =====================================

        System.out.println("\n===== ARMEMENT =====");

        System.out.println("Arme équipée : " + humain.getEquippedWeapon());
        System.out.println("Catégories d'armes autorisées : "
                + humain.getAllowedWeaponCategories());

        // =====================================
        // 6. ARMURE
        // =====================================

        System.out.println("\n===== ARMURE =====");

        System.out.println("Armure équipée : " + humain.getEquippedArmour());
        System.out.println("Catégories d'armures autorisées : "
                + humain.getAllowedArmourCategories());

        // =====================================
        // 7. CARACTERISTIQUES
        // =====================================

        System.out.println("\n===== CARACTERISTIQUES =====");

        System.out.println(humain.getCharacteristics());
    }
}
