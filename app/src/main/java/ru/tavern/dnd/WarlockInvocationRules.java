package ru.tavern.dnd;
import java.util.Set;
/** First-level invocation choices, before any character is persisted. */
public final class WarlockInvocationRules {
    public static final String TOME="Договор гримуара", BLADE="Договор клинка", CHAIN="Договор цепи", ARMOR="Доспех теней", MIND="Мистический разум";
    private WarlockInvocationRules() {}
    public static String bestBondedAbility(String normal,int normalScore,int charismaScore){
        if(!"str".equals(normal)&&!"dex".equals(normal))throw new IllegalArgumentException("normal ability");
        return CharacterRules.modifier(charismaScore)>CharacterRules.modifier(normalScore)?"cha":normal;
    }
    public static boolean validStartingChoice(String name,Set<String> classCantrips,Set<String> classSpells,Set<String> tomeCantrips,Set<String> tomeRituals){
        if(name==null||classCantrips==null||classSpells==null||tomeCantrips==null||tomeRituals==null)return false;
        if(!(name.equals(TOME)||name.equals(BLADE)||name.equals(CHAIN)||name.equals(ARMOR)||name.equals(MIND)))return false;
        if(!name.equals(TOME))return tomeCantrips.isEmpty()&&tomeRituals.isEmpty();
        if(tomeCantrips.size()!=3||tomeRituals.size()!=2)return false;
        for(String spell:tomeCantrips)if(classCantrips.contains(spell))return false;
        for(String spell:tomeRituals)if(classSpells.contains(spell))return false;
        return true;
    }
}
