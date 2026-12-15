package model.Hero;

import model.Exceptions.ExperienceInvalidException;

import model.Combat.Ability;
import model.Combat.Ally;
import model.Combat.Spell;
import model.Combat.Fighter;
import model.Combat.SpellCaster;
import model.Combat.Weapon;
import model.Dice.DiceRoller;
import model.Exceptions.ParticipantOutOfCombatException;
import model.Inventory.*;
import model.Resources.Health;
import model.Resources.MagicPoints;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Hero implements Ally, SpellCaster {
    private static final int PROFICIENCY_BONUS = 2;
    private static final int DEFENSE_BONUS = 2;
    private static final int BLESSING_BONUS = 1;

    private HeroName name;
    private Species species;
    private HeroClass heroClass;
    private Map<HeroCaracteristic, AbilityScore> characteristics;
    private final int MAX_ABILITY_VALUE = 18;
    private final int MIN_ABILITY_VALUE = 3;

    private ArmourCategory equippedArmour;
    private WeaponCategory equippedWeapon;

    private Set<ArmourCategory> allowedArmourCategories;
    private Set<WeaponCategory> allowedWeaponCategories;


    private Level level;
    private Experience xp;

    private Health hp;
    private MagicPoints magicPoints;


    private Inventory inventory;

    private int defenseBonus;
    /** +1 CA de Bénédiction ; 0 sans Bénédiction (§12). */
    private int blessingBonus;
    /** Vrai quand le tour qui suit la Bénédiction a commencé : elle prend fin à la fin de ce tour. */
    private boolean blessedTurnStarted;

    public Hero(HeroName name, Species species, HeroClass heroClass, Map<HeroCaracteristic, Integer> rawCharacteristics){
        this.name = name;
        this.species = species;
        this.heroClass = heroClass;

        this.characteristics = new HashMap<>();
        for (HeroCaracteristic caracteristic : HeroCaracteristic.values()){
            int raw = rawCharacteristics.get(caracteristic);
            if (raw > MAX_ABILITY_VALUE || raw < MIN_ABILITY_VALUE){
                throw new AbilityScoreInvalidException ("An ability Score outside is beyond accepted parameters");
            }
            int bonus = species.getCharacteristicsBonuses().getOrDefault(caracteristic, 0);
            this.characteristics.put(caracteristic, new AbilityScore(raw + bonus));
        }

        this.level = Level.initial();
        this.xp = Experience.initial();

        //ceci assure que le MaxHp deviens pas 0, en fait, Math.max prends le maximum des deux valeurs, si jamais le hero finis par avoir un HP de -1
        //(on sait jamais) on peut le corriger ici. En deuxieme on sait que si le MaxHp est >1 il serait choisi comme valeur finale
        this.hp = Health.startingAt((Math.max(1, heroClass.getBaseHp() + (characteristics.get(HeroCaracteristic.CONSTITUTION)).getModifier()))); //;
        this.magicPoints = MagicPoints.startingAt(heroClass.getBaseMagic());


        this.equippedArmour = heroClass.startingArmour();
        this.equippedWeapon = heroClass.startingWeapon();

        this.inventory = new Inventory();

        this.inventory.addItem(this.equippedArmour);
        this.inventory.addItem(this.equippedWeapon);
    }

    public HeroName getName() {
        return name;
    }

    public Species getSpecies() {
        return species;
    }

    public HeroClass getHeroClass() {
        return heroClass;
    }

    //on retourne unmodifiableMap pour eviter que n'importe qui peut modifier le Hashmap a force avec
    //.put(HeroCaracteristic.FORCE, uneAutreValeur)

    public Map<HeroCaracteristic, AbilityScore> getCharacteristics() {
        return Collections.unmodifiableMap(characteristics);
    }

    public Level getLevel() {
        return level;
    }

    public Experience getXp() {
        return xp;
    }

    public int getCurrentHP() {
        return hp.getCurrentHp();
    }

    public int getMaxHP() {
        return hp.getMaximumHp();
    }

    public int getCurrentMagicPoints() {
        return magicPoints.getCurrentMagicPoints();
    }

    public int getMaxMagicPoints() {
        return magicPoints.getMaximumMagicPoints();
    }

    public ArmourCategory getEquippedArmour() {
        return equippedArmour;
    }

    public WeaponCategory getEquippedWeapon() {
        return equippedWeapon;
    }

    public void equipWeapon(WeaponCategory weapon){
        if(!heroClass.canUseWeapon(weapon)){
            throw new ItemInvalidException("La classe " + heroClass.getName() + " ne peut pas utiliser cette arme : " + weapon + ".");
        }
        if(!inventory.contains(weapon)){
            throw new InventoryInvalidException(name() + " ne possède pas cette arme : " + weapon + ".");
        }
        equippedWeapon = weapon;

    }

    public void equipArmour(ArmourCategory armour){
        if(!heroClass.canUseArmour(armour)) {
            throw new ItemInvalidException("La classe " + heroClass.getName() + " ne peut pas porter cette armure : " + armour + ".");
        }
        if(!inventory.contains(armour)){
            throw new InventoryInvalidException(name() + " ne possède pas cette armure : " + armour + ".");
        }
        equippedArmour = armour;

    }

    public void gain(int amount) {
        if (amount < 0) {
            throw new ExperienceInvalidException(
                    "Le gain d'expérience ne peut pas être négatif."
            );
        }

        this.xp = this.xp.add(amount);
        while (level.canLevelUpWith(xp)) {
            levelUp();
        }
    }

    /**
     * Gagne un niveau (§15) : PV maximum + (PV de base de la classe / 2 + modificateur
     * de Constitution), avec une hausse minimale de 1 PV.
     */
    private void levelUp() {
        level = level.next();
        int constitutionModifier = characteristics.get(HeroCaracteristic.CONSTITUTION).getModifier();
        hp.increaseMaximum(Math.max(1, heroClass.getBaseHp() / 2 + constitutionModifier));
    }

    /** Repos entre les combats (§15) : PV et magie restaurés, effets temporaires retirés. */
    public void rest() {
        hp.restoreAll();
        magicPoints.restore(magicPoints.getMaximumMagicPoints());
        removeDefenseBonus();
        removeBlessing();
    }

    public Set<ArmourCategory> getAllowedArmourCategories() {
        return Set.copyOf(heroClass.getAllowedArmourCategories());
    }

    public Set<WeaponCategory> getAllowedWeaponCategories() {
        return Set.copyOf(heroClass.getAllowedWeaponCategories());
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void heal(int amount){
        hp.heal(amount);
    }

    /**
     * Le héros boit une de ses potions de soin (§7) : elle rend 2d4 + 2 PV sans dépasser
     * le maximum, puis disparaît de l'inventaire.
     *
     * @return les PV réellement récupérés
     * @throws ParticipantOutOfCombatException si le héros est à 0 PV : il ne peut plus agir (§6)
     * @throws InventoryInvalidException si le héros n'a aucune potion
     */
    public int drinkPotion(DiceRoller dice) {
        if (isOutOfCombat()) {
            throw new ParticipantOutOfCombatException(name() + " est hors combat et ne peut pas boire de potion.");
        }
        Potion potion = inventory.first(Potion.class)
                .orElseThrow(() -> new InventoryInvalidException(name() + " n'a aucune potion de soin."));

        int before = getCurrentHP();
        heal(potion.rollHealing(dice));
        inventory.remove(potion);
        return getCurrentHP() - before;
    }

    // ---- Fighter : ce que le combat demande à un héros (§10 et §11) ----

    @Override
    public String name() {
        return name.value();
    }

    @Override
    public int currentHealth() {
        return hp.getCurrentHp();
    }

    /** Classe d'armure : armure portée, bonus de Dextérité si l'armure le permet, bonus de défense. */
    @Override
    public int armorClass() {
        int armorClass = equippedArmour.getArmourClass();
        if (equippedArmour.hasDexterityBonus()) {
            armorClass += abilityModifier(Ability.DEXTERITE);
        }
        return armorClass + defenseBonus + blessingBonus;
    }

    /** Initiative : modificateur de Dextérité (le d20 est lancé par le combat). */
    @Override
    public int initiativeBonus() {
        return abilityModifier(Ability.DEXTERITE);
    }

    /** Bonus d'attaque : modificateur de la caractéristique de l'arme équipée plus bonus de maîtrise. */
    @Override
    public int attackBonus() {
        return abilityModifier(combatWeapon().ability()) + PROFICIENCY_BONUS;
    }

    /** À 0 PV, le héros est hors combat et ne peut plus agir (§6). */
    @Override
    public boolean isOutOfCombat() {
        return hp.isOutOfCombat();
    }

    @Override
    public void takeDamage(int damage) {
        hp.takeDamage(damage);
    }

    @Override
    public int abilityModifier(Ability ability) {
        return characteristics.get(HeroCaracteristic.valueOf(ability.name())).getModifier();
    }

    /** Se défendre : +2 CA jusqu'au début du prochain tour (§11). */
    @Override
    public void defend() {
        defenseBonus = DEFENSE_BONUS;
    }

    @Override
    public void removeDefenseBonus() {
        defenseBonus = 0;
    }

    /** Bénédiction : +1 CA jusqu'à la fin de son prochain tour (§12). Ne se cumule pas. */
    @Override
    public void bless() {
        blessingBonus = BLESSING_BONUS;
        blessedTurnStarted = false;
    }

    @Override
    public void startTurn() {
        removeDefenseBonus();
        if (blessingBonus > 0) {
            blessedTurnStarted = true;
        }
    }

    @Override
    public void endTurn() {
        if (blessingBonus > 0 && blessedTurnStarted) {
            removeBlessing();
        }
    }

    private void removeBlessing() {
        blessingBonus = 0;
        blessedTurnStarted = false;
    }

    // ---- SpellCaster ----

    @Override
    public boolean knows(Spell spell) {
        return heroClass.getSpells().contains(spell);
    }

    /** Dépense de la magie ; refuse si le héros n'en a pas assez (§6). */
    @Override
    public void spendMagic(int amount) {
        magicPoints.spend(amount);
    }

    /** L'arme équipée, vue par le moteur de combat. */
    public Weapon combatWeapon() {
        return switch (equippedWeapon) {
            case EPEE_LONGUE -> Weapon.LONG_SWORD;
            case HACHE -> Weapon.AXE;
            case MASSE -> Weapon.MACE;
            case DAGUE -> Weapon.DAGGER;
            case ARC -> Weapon.BOW;
            case BATON -> Weapon.STAFF;
        };
    }

}
