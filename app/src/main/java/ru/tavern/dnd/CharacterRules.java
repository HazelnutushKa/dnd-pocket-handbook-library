package ru.tavern.dnd;
import java.util.Arrays;
/** Pure 2024 character-building calculations; no Android or saved-state dependencies. */
public final class CharacterRules {
    private static final int[] STANDARD = {8,10,12,13,14,15};
    private CharacterRules() {}
    public static int proficiency(int level){if(level<1||level>20)throw new IllegalArgumentException("level");return 2+(level-1)/4;}
    public static int modifier(int score){return Math.floorDiv(score-10,2);}
    public static boolean standardArray(int[] values){if(values==null||values.length!=6)return false;int[] copy=values.clone();Arrays.sort(copy);return Arrays.equals(copy,STANDARD);}
    public static int pointBuyCost(int[] values){if(values==null||values.length!=6)throw new IllegalArgumentException("abilities");int[] costs={0,1,2,3,4,5,7,9};int sum=0;for(int score:values){if(score<8||score>15)throw new IllegalArgumentException("score");sum+=costs[score-8];}return sum;}
    public static boolean validBackgroundBonus(int[] base,int[] bonus,boolean[] eligible){if(base==null||bonus==null||eligible==null||base.length!=6||bonus.length!=6||eligible.length!=6)return false;int one=0,two=0;for(int i=0;i<6;i++){if(bonus[i]<0||bonus[i]>2||(!eligible[i]&&bonus[i]!=0)||base[i]+bonus[i]>20)return false;if(bonus[i]==1)one++;if(bonus[i]==2)two++;}return (two==1&&one==1)||(two==0&&one==3);}
    public static int orderSkillBonus(String cls,String order,String skill,int wisdom){
        boolean eligible=("Жрец".equals(cls)&&"Чудотворец".equals(order)&&("arcana".equals(skill)||"religion".equals(skill)))||("Друид".equals(cls)&&"Волхв".equals(order)&&("arcana".equals(skill)||"nature".equals(skill)));
        return eligible?Math.max(1,modifier(wisdom)):0;
    }
    public static int skillProficiencyBonus(int proficiency,int mastery,boolean jackOfAllTrades){if(proficiency<0||mastery<0||mastery>2)throw new IllegalArgumentException("skill proficiency");return mastery>0?proficiency*mastery:jackOfAllTrades?proficiency/2:0;}
    public static int initiativeBonus(int dexterity,int proficiency,boolean alert){return modifier(dexterity)+(alert?proficiency:0);}
    public static int startingHitPoints(int hitDie,int constitution,boolean tough){if(hitDie<4||hitDie>12)throw new IllegalArgumentException("hit die");return Math.max(1,hitDie+modifier(constitution))+(tough?2:0);}
    public static int levelHitPoints(int hitDie,int roll,int constitution,boolean tough){if(hitDie<4||hitDie>12||roll<1||roll>hitDie)throw new IllegalArgumentException("hit die");return Math.max(1,roll+modifier(constitution))+(tough?2:0);}
    public static int fixedHitDieIncrease(int hitDie){if(hitDie<4||hitDie>12||hitDie%2!=0)throw new IllegalArgumentException("hit die");return hitDie/2+1;}

    /** Index 1 is the full first die. Zero entries use the fixed class value. */
    static int hitPoints(int die,int level,int constitution,int[] rolls){
        proficiency(level);
        int hp=startingHitPoints(die,constitution,false);
        for(int i=2;i<=level;i++){
            int rolled=rolls!=null&&i<rolls.length?rolls[i]:0;
            hp+=levelHitPoints(die,rolled==0?fixedHitDieIncrease(die):rolled,constitution,false);
        }
        return hp;
    }

    static int preserveDamage(int oldMax,int current,int newMax){
        if(current<=0)return 0;
        return Math.max(0,newMax-Math.max(0,oldMax-current));
    }
}
