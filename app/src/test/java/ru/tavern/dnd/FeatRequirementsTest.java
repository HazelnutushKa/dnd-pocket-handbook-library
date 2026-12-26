package ru.tavern.dnd;

import org.junit.Test;
import static org.junit.Assert.*;

public class FeatRequirementsTest {
    private String reason(FeatRequirements build,String condition){
        return build.missing(4,"Универсальная черта (Требования: уровень 4+, "+condition+")");
    }

    @Test public void abilityAlternativesRequireAtLeastThirteen(){
        FeatRequirements build=new FeatRequirements(4);
        build.scores[0]=12;build.scores[2]=16;
        assertFalse(reason(build,"Сила или Ловкость 13+").isEmpty());
        build.scores[1]=13;
        assertEquals("",reason(build,"Сила или Ловкость 13+"));
        assertFalse(reason(build,"Сила 13+").isEmpty());
        build.scores[5]=13;
        assertEquals("",build.missing(4,"(Требования: уровень 4+; Интеллект, Мудрость или Харизма 13+)"));
    }
    @Test public void levelAppliesEvenIfAbilityIsHigh(){
        FeatRequirements build=new FeatRequirements(3);
        build.scores[0]=20;
        assertFalse(reason(build,"Сила 13+").isEmpty());
        assertFalse(build.missing(19,"").isEmpty());
        assertEquals("",build.missing(1,"Черта происхождения"));
    }
    @Test public void pactDoesNotGrantSpellcasting(){
        FeatRequirements build=new FeatRequirements(19);
        build.pact=true;
        assertEquals("",reason(build,"умение Сотворение заклинаний или Магия договора"));
        assertFalse(reason(build,"умение Сотворение заклинаний").isEmpty());
        build.casting=true;
        assertEquals("",reason(build,"умение Сотворение заклинаний"));
    }
    @Test public void armorShieldAndStylesAreIndependent(){
        FeatRequirements build=new FeatRequirements(6);
        build.training.add("armor-light");
        assertEquals("",reason(build,"навык обращения с Лёгкими доспехами"));
        assertFalse(reason(build,"навык обращения с Щитами").isEmpty());
        assertFalse(reason(build,"навык обращения со Средними доспехами").isEmpty());
        assertFalse(reason(build,"навык обращения с Тяжёлыми доспехами").isEmpty());
        assertFalse(reason(build,"умение Боевой стиль").isEmpty());
        build.style=true;
        assertEquals("",reason(build,"умение Боевой стиль"));
    }
}
