package ru.tavern.dnd;

/** Constant AC bonuses while worn. Conditional bonuses stay in the item text. */
final class ArmorRules {
    static boolean accepts(String meta,String name,String category){
        if(meta.contains("(Щит)"))return name.equals("Щит");
        if(category.equals("Щит"))return false;
        if(meta.contains("(любой")){
            if(meta.contains("кроме Шкурного")&&name.equals("Шкурный"))return false;
            return meta.contains(category.split(" ")[0]);
        }
        if(meta.contains("Кольчужный доспех")&&name.equals("Кольчуга"))return true;
        return meta.contains("("+name+")")||meta.contains("("+name+" ")||meta.contains("или "+name+")");
    }
    static int bonus(String name,String label){
        switch(name){
            case "Доспех +1, +2, +3":
            case "Щит +1, +2, +3":
                return label.matches("(Доспех|Щит) [+][123]")?label.charAt(label.length()-1)-'0':0;
            case "Кольчуга ифритов":return 3;
            case "Латы дварфов":
            case "Щит кавалериста":return 2;
            case "Эльфийская кольчуга":
            case "Демонический доспех":
            case "Доспех из драконьей чешуи":
            case "Очарованный проклёпанный кожаный доспех":return 1;
            default:return 0;
        }
    }
}
