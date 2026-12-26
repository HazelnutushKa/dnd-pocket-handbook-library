package ru.tavern.dnd;
import org.junit.Test;
import static org.junit.Assert.*;

public class RestRulesTest {
    private int restore(String key,int level,boolean full){
        return RestRules.recover(1,4,RestRules.recovery("grimoire-"+key,level),full);
    }
    @Test public void characterChangesDoNotLeakCounters(){
        assertFalse(RestRules.tableResource("grimoire-barbarian-rage","Волшебник",5));
        assertTrue(RestRules.tableResource("grimoire-barbarian-rage","Варвар",1));
        assertFalse(RestRules.tableResource("grimoire-paladin-divinity","Паладин",2));
        assertTrue(RestRules.tableResource("grimoire-paladin-divinity","Паладин",3));
        assertEquals(RestRules.LONG,RestRules.recovery("grimoire-flare",5));
        assertEquals(RestRules.FULL,RestRules.recovery("grimoire-flare",6));
    }
    @Test public void shortRecovery(){
        for(String key:new String[]{"fighter-second-wind","barbarian-rage","cleric-divinity","paladin-divinity","druid-wild-shape"})
            assertEquals(2,restore(key,5,false));
        for(String key:new String[]{"fighter-action-surge","monk-focus","superiority","warlock-pact-slot","rogue-luck"})
            assertEquals(4,restore(key,20,false));
        assertEquals(1,restore("bard-inspiration",4,false));
        assertEquals(4,restore("bard-inspiration",5,false));
    }
    @Test public void limitsAndManualResources(){
        assertEquals(1,restore("paladin-lay-on-hands",4,false));
        assertEquals(4,restore("sorcerer-points",7,true));
        assertEquals(1,RestRules.recover(1,4,RestRules.recovery("imported",5),true));
        assertEquals(2,RestRules.recover(2,2,RestRules.ONE,false));
        assertEquals(0,RestRules.recover(0,-1,RestRules.FULL,true));
    }
    @Test public void diceDoNotOverheal(){
        assertEquals(0,RestRules.healing(8,3,0));
        assertEquals(1,RestRules.healing(1,-3,20));
        assertEquals(4,RestRules.healing(10,4,4));
        assertEquals(9,RestRules.healing(6,3,15));
    }
    @Test public void defenses(){
        assertEquals(0,Loadout.defense("Наручи защиты",false));
        assertEquals(2,Loadout.defense("Наручи защиты",true));
        assertEquals(1,Loadout.save("Плащ защиты"));
        assertEquals(1,Loadout.check("Камень удачи"));
        assertEquals(0,Loadout.check("Кольцо защиты"));
    }
}
