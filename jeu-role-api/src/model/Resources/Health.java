package model.Resources;

public final class Health {

    private int maximum;
    private int current;

    private Health(int maximum) {

        if (maximum < 1) {
            throw new HealthInvalidException(
                    "Les PV maximum doivent être au moins de 1."
            );
        }

        this.maximum = maximum;
        this.current = maximum;
    }

    public static Health startingAt(int maximum) {
        return new Health(maximum);
    }

    public void takeDamage(int damage) {

        if (damage < 0) {
            throw new HealthInvalidException(
                    "Les dégâts ne peuvent pas être négatifs."
            );
        }

        current = Math.max(0, current - damage);
    }

    public void heal(int amount) {

        if (amount < 0) {
            throw new HealthInvalidException(
                    "Les soins ne peuvent pas être négatifs."
            );
        }

        current = Math.min(maximum, current + amount);
    }

    /**
     * Monte le maximum (montée de niveau, §15). Les PV actuels montent du même nombre :
     * le héros garde les mêmes blessures, mais ne perd pas le bénéfice du nouveau niveau.
     */
    public void increaseMaximum(int amount) {
        if (amount < 1) {
            throw new HealthInvalidException("La hausse des PV maximum doit être d'au moins 1.");
        }
        maximum += amount;
        current += amount;
    }

    /** Repos (§15) : tous les PV sont restaurés. */
    public void restoreAll() {
        current = maximum;
    }

    public int getCurrentHp() {
        return current;
    }

    public int getMaximumHp() {
        return maximum;
    }

    public boolean isOutOfCombat() {
        return current == 0;
    }
}