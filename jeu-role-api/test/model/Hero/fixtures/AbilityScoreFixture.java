package model.Hero.fixtures;

public final class AbilityScoreFixture {

    public static final int MINIMUM = 1;
    public static final int MAXIMUM = 20;
    public static final int BELOW_MINIMUM = MINIMUM - 1;
    public static final int ABOVE_MAXIMUM = MAXIMUM + 1;

    public static final int NEUTRAL_SCORE = 10;
    public static final int NEUTRAL_MODIFIER = 0;

    public static final int ODD_ABOVE_NEUTRAL_SCORE = 11;
    public static final int ODD_ABOVE_NEUTRAL_MODIFIER = 0;

    public static final int ODD_BELOW_NEUTRAL_SCORE = 9;
    public static final int ODD_BELOW_NEUTRAL_MODIFIER = -1;

    public static final int MAXIMUM_MODIFIER = 5;
    public static final int MINIMUM_MODIFIER = -5;

    private AbilityScoreFixture() {
    }
}
