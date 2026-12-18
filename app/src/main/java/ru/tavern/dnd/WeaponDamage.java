package ru.tavern.dnd;
import java.util.Locale;
import java.util.regex.*;
import java.util.Random;
/** Bounded parser and roller for one dice pool plus a flat modifier. */
public final class WeaponDamage {
    static final Pattern INLINE=Pattern.compile("(?i)(?<![\\p{L}0-9])[0-9]{1,3}[кkдd][0-9]{1,4}(?:[ \\u00a0]*[+−-][ \\u00a0]*[0-9]{1,6}(?![0-9кkдd]))?(?![\\p{L}0-9])");
    public final int count, sides, modifier;
    private WeaponDamage(int count,int sides,int modifier){this.count=count;this.sides=sides;this.modifier=modifier;}
    public static WeaponDamage parse(String raw){if(raw==null)return null;String s=raw.replace((char)160,' ').toLowerCase(Locale.ROOT).replace('−','-').replaceAll("\\s+","");Matcher m=Pattern.compile("^(?:(\\d+)[кkдd](\\d+)([+-]\\d+)?|([+-]?\\d+))$").matcher(s);if(!m.matches())return null;try{if(m.group(4)!=null){int v=Integer.parseInt(m.group(4));return Math.abs((long)v)<=1000000?new WeaponDamage(0,0,v):null;}int n=Integer.parseInt(m.group(1)),sides=Integer.parseInt(m.group(2)),bonus=m.group(3)==null?0:Integer.parseInt(m.group(3));if(n<1||n>100||sides<2||sides>1000||Math.abs((long)bonus)>1000000)return null;return new WeaponDamage(n,sides,bonus);}catch(NumberFormatException e){return null;}}
    public Roll roll(Random random,boolean critical){int n=count*(critical?2:1),sum=0;StringBuilder dice=new StringBuilder();for(int i=0;i<n;i++){int v=random.nextInt(sides)+1;sum+=v;if(i>0)dice.append(", ");dice.append(v);}return new Roll(Math.max(0,sum+modifier),dice.toString(),sum);}
    public static final class Roll {public final int total,diceSum;public final String dice;private Roll(int total,String dice,int sum){this.total=total;this.dice=dice;this.diceSum=sum;}}
}
