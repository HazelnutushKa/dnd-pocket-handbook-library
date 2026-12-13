package ru.tavern.dnd;

/** Rules for a single-class 2024 barbarian. */
public final class BarbarianProgression {
    private BarbarianProgression() {}
    public static int rageUses(int level) {
        checkLevel(level);
        return level < 3 ? 2 : level < 6 ? 3 : level < 12 ? 4 : level < 17 ? 5 : 6;
    }
    public static int rageDamage(int level) {
        checkLevel(level);
        return level < 9 ? 2 : level < 16 ? 3 : 4;
    }
    public static int weaponMasteries(int level) {
        checkLevel(level);
        return level < 4 ? 2 : level < 10 ? 3 : 4;
    }
    public static int zealotDice(int level) {
        checkLevel(level);
        return level < 6 ? 4 : level < 12 ? 5 : level < 17 ? 6 : 7;
    }
    public static boolean validAbilityIncrease(int firstScore, int secondScore, boolean same) {
        if (firstScore < 1 || firstScore > 20 || secondScore < 1 || secondScore > 20) return false;
        return same ? firstScore <= 18 : firstScore < 20 && secondScore < 20;
    }
    public static int constitutionHitPointChange(int oldScore, int newScore, int level) {
        checkLevel(level);
        return (CharacterRules.modifier(newScore) - CharacterRules.modifier(oldScore)) * level;
    }
    private static void checkLevel(int level) {
        if (level < 1 || level > 20) throw new IllegalArgumentException("level");
    }
}
