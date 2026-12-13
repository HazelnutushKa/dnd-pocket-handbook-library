package ru.tavern.dnd;

/** Calculations for a single-class level increase; never mutates a saved character. */
public final class LevelUpRules {
    private LevelUpRules() {}
    public static int hitPointIncrease(int hitDie, int rolledOrFixed, int constitution, int extra) {
        if (extra < 0 || extra > 100) throw new IllegalArgumentException("extra hit points");
        return CharacterRules.levelHitPoints(hitDie, rolledOrFixed, constitution, false) + extra;
    }
    public static int fixedRoll(int hitDie) { return CharacterRules.fixedHitDieIncrease(hitDie); }
    /** Preserve manually edited slot totals; -1 means the slot entry is absent. */
    public static boolean canUpdateSpellSlots(int existing, int previousRule, int nextRule) {
        if (previousRule < 0 || nextRule < 0 || existing < -1) throw new IllegalArgumentException("spell slots");
        return nextRule != previousRule && (existing == previousRule || (existing == -1 && previousRule == 0));
    }
    public static boolean validWildShapeNames(String[] names) {
        if (names == null || names.length != 4) return false;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String name : names) {
            if (name == null || name.trim().isEmpty() || !seen.add(name.trim().toLowerCase(java.util.Locale.ROOT))) return false;
        }
        return true;
    }
}
