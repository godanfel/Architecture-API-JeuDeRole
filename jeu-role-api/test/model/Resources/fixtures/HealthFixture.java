package model.Resources.fixtures;

public final class HealthFixture {

    public static final int MINIMUM_MAXIMUM_HP = 1;
    public static final int BELOW_MINIMUM_MAXIMUM_HP = MINIMUM_MAXIMUM_HP - 1;

    public static final int SOME_MAXIMUM_HP = 10;
    public static final int NO_HP = 0;

    public static final int NO_AMOUNT = 0;
    public static final int NEGATIVE_AMOUNT = NO_AMOUNT - 1;

    public static final int SOME_DAMAGE = 3;
    public static final int HP_AFTER_SOME_DAMAGE = SOME_MAXIMUM_HP - SOME_DAMAGE;
    public static final int DAMAGE_EXCEEDING_MAXIMUM_HP = SOME_MAXIMUM_HP + 1;
    public static final int DAMAGE_REACHING_ZERO = SOME_MAXIMUM_HP;
    public static final int DAMAGE_LEAVING_ONE_HP = SOME_MAXIMUM_HP - 1;

    public static final int SOME_HEAL = 2;
    public static final int HP_AFTER_SOME_DAMAGE_AND_SOME_HEAL = HP_AFTER_SOME_DAMAGE + SOME_HEAL;
    public static final int HEAL_EXCEEDING_MISSING_HP = SOME_DAMAGE + 1;

    private HealthFixture() {
    }
}
