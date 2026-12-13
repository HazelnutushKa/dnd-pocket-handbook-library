package ru.tavern.dnd;

/** Shared vector seals. School colors are paired for dark and paper backgrounds. */
final class Seals {
    static int icon(String key){
        switch(key){
            case "Бард":return R.drawable.sigil_lyre;
            case "Варвар":return R.drawable.sigil_horns;
            case "Воин":return R.drawable.sigil_helm;
            case "Волшебник":return R.drawable.sigil_tome;
            case "Друид":return R.drawable.sigil_oak;
            case "Жрец":return R.drawable.sigil_sun;
            case "Колдун":return R.drawable.sigil_pact;
            case "Монах":return R.drawable.sigil_lotus;
            case "Паладин":return R.drawable.sigil_crest;
            case "Плут":return R.drawable.sigil_hood;
            case "Следопыт":return R.drawable.sigil_compass;
            case "Чародей":return R.drawable.sigil_spark;
            case "Аасимар":return R.drawable.sigil_wings;
            case "Гном":return R.drawable.sigil_gear;
            case "Голиаф":return R.drawable.sigil_peak;
            case "Дварф":return R.drawable.sigil_beard;
            case "Драконорождённый":return R.drawable.sigil_dragon;
            case "Орк":return R.drawable.sigil_tusks;
            case "Полурослик":return R.drawable.sigil_clover;
            case "Тифлинг":return R.drawable.sigil_fiend;
            case "Человек":return R.drawable.sigil_crown;
            case "Эльф":return R.drawable.sigil_leaf;
            case "abjuration":return R.drawable.sigil_ward;
            case "conjuration":return R.drawable.sigil_portal;
            case "divination":return R.drawable.sigil_eye;
            case "enchantment":return R.drawable.sigil_charm;
            case "evocation":return R.drawable.sigil_flame;
            case "illusion":return R.drawable.sigil_moon;
            case "necromancy":return R.drawable.sigil_skull;
            case "transmutation":return R.drawable.sigil_change;
            default:return 0;
        }
    }

    static int school(String key,boolean paper,int fallback){
        switch(key){
            case "abjuration":return paper?0xff205f87:0xff91ceff;
            case "conjuration":return paper?0xff10685c:0xff76dfcf;
            case "divination":return paper?0xff895711:0xfff4ce79;
            case "enchantment":return paper?0xff943358:0xffffa4c7;
            case "evocation":return paper?0xffa13816:0xffffac82;
            case "illusion":return paper?0xff664092:0xffc9b0ff;
            case "necromancy":return paper?0xff45692c:0xffb1dc91;
            case "transmutation":return paper?0xff356174:0xff9fd5eb;
            default:return fallback;
        }
    }
}
