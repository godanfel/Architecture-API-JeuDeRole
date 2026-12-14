package model.Hero.fixtures;

public final class HeroNameFixture {

    public static final int MINIMUM_LENGTH = 2;
    public static final int MAXIMUM_LENGTH = 30;

    public static final String BELOW_MINIMUM_LENGTH = "a".repeat(MINIMUM_LENGTH - 1);
    public static final String AT_MINIMUM_LENGTH = "a".repeat(MINIMUM_LENGTH);
    public static final String AT_MAXIMUM_LENGTH = "a".repeat(MAXIMUM_LENGTH);
    public static final String ABOVE_MAXIMUM_LENGTH = "a".repeat(MAXIMUM_LENGTH + 1);

    private static final String SOME_NAME = "Aldric";
    public static final String WITH_LEADING_SPACE = " " + SOME_NAME;
    public static final String WITH_TRAILING_SPACE = SOME_NAME + " ";
    public static final String WITH_DIGIT = SOME_NAME + "2";

    public static final String WITH_ACCENTS_AND_INNER_SPACE = "Éloïse Marie";

    private HeroNameFixture() {
    }
}
