package ru.tavern.dnd;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Validation of the choices made before a new character is saved. */
public final class CharacterCreationDraft {
    public enum AbilityMethod { STANDARD, POINT_BUY, ROLLED }
    private CharacterCreationDraft() {}

    public static boolean validAbilities(AbilityMethod method, int[] scores) {
        if (method == null || scores == null || scores.length != 6) return false;
        if (method == AbilityMethod.STANDARD) return CharacterRules.standardArray(scores);
        if (method == AbilityMethod.POINT_BUY) {
            try { return CharacterRules.pointBuyCost(scores) <= 27; }
            catch (IllegalArgumentException ex) { return false; }
        }
        for (int score : scores) if (score < 3 || score > 18) return false;
        return true;
    }

    /** Each class choice must be distinct, permitted by the class, and not already granted by the background. */
    public static boolean validSkillChoices(String[] selected, int required, String[] allowed, String[] background) {
        if (selected == null || allowed == null || background == null || required < 0 || selected.length != required) return false;
        Set<String> allowedSet = new HashSet<>(Arrays.asList(allowed));
        Set<String> used = new HashSet<>(Arrays.asList(background));
        for (String skill : selected) {
            if (skill == null || !allowedSet.contains(skill) || !used.add(skill)) return false;
        }
        return true;
    }
}

