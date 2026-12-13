package ru.tavern.dnd;
import java.util.Set;
/** Rules for a new single-class wizard's book and prepared spells. */
public final class WizardSpellbookRules {
    private static final int[] PREPARED={4,5,6,7,9,10,11,12,14,15,16,16,17,18,19,21,22,23,24,25};
    private WizardSpellbookRules() {}
    public static boolean validStartingChoices(Set<String> cantrips,Set<String> book,Set<String> prepared) {
        return cantrips!=null&&book!=null&&prepared!=null&&cantrips.size()==3&&book.size()==6&&prepared.size()==4&&book.containsAll(prepared);
    }
    public static boolean validSecondLevelChoices(Set<String> existingBook,Set<String> alreadyPrepared,Set<String> newBookSpells,Set<String> newlyPrepared) {
        if(existingBook==null||alreadyPrepared==null||newBookSpells==null||newlyPrepared==null||newBookSpells.size()!=2||newlyPrepared.size()!=1)return false;
        for(String spell:newBookSpells)if(existingBook.contains(spell))return false;
        String selected=newlyPrepared.iterator().next();
        return !alreadyPrepared.contains(selected)&&(existingBook.contains(selected)||newBookSpells.contains(selected));
    }
    public static int preparedLimit(int level) {
        if(level<1||level>20)throw new IllegalArgumentException("level");
        return PREPARED[level-1];
    }
}
