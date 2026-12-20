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
            try { return CharacterRules.pointBuyCost(scores) == 27; }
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

    static boolean adjust(int[] scores,int index,int delta,AbilityMethod method){
        int next=scores[index]+delta;
        if(method==AbilityMethod.STANDARD||Math.abs(delta)!=1)return false;
        int min=method==AbilityMethod.POINT_BUY?8:3,max=method==AbilityMethod.POINT_BUY?15:18;
        if(next<min||next>max)return false;
        int[] copy=scores.clone();
        copy[index]=next;
        if(method==AbilityMethod.POINT_BUY&&CharacterRules.pointBuyCost(copy)>27)return false;
        scores[index]=next;
        return true;
    }

    static void swap(int[] scores,int index,int other){
        int prior=scores[index];scores[index]=scores[other];scores[other]=prior;
    }

    // STR, DEX, CON, INT, WIS, CHA. PHB 2024, Standard Array by Class.
    static int[] standardFor(String id){
        switch(id){
            case "barbarian":return new int[]{15,13,14,10,12,8};
            case "bard":return new int[]{8,14,12,13,10,15};
            case "cleric":return new int[]{14,8,13,10,15,12};
            case "druid":return new int[]{8,12,14,13,15,10};
            case "fighter":return new int[]{15,14,13,8,10,12};
            case "monk":return new int[]{12,15,13,10,14,8};
            case "paladin":return new int[]{15,10,13,8,12,14};
            case "ranger":return new int[]{12,15,13,8,14,10};
            case "rogue":return new int[]{12,15,13,14,10,8};
            case "sorcerer":return new int[]{10,13,14,8,12,15};
            case "warlock":return new int[]{8,14,13,12,10,15};
            case "wizard":return new int[]{8,12,13,15,14,10};
            default:return new int[]{15,14,13,12,10,8};
        }
    }
}
