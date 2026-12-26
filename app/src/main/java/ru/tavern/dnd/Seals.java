package ru.tavern.dnd;

/** Shared vector seals. School colors are paired for dark and paper backgrounds. */
final class Seals {
    static int icon(String key){
        switch(key){
            case "Прислужник":return R.drawable.sigil_sun;
            case "Ремесленник":return R.drawable.sigil_gear;
            case "Шарлатан":return R.drawable.sigil_mask;
            case "Преступник":return R.drawable.sigil_hood;
            case "Артист":return R.drawable.sigil_lyre;
            case "Фермер":return R.drawable.sigil_leaf;
            case "Стражник":return R.drawable.sigil_ward;
            case "Проводник":return R.drawable.sigil_compass;
            case "Отшельник":return R.drawable.sigil_peak;
            case "Торговец":return R.drawable.sigil_scales;
            case "Благородный":return R.drawable.sigil_crown;
            case "Мудрец":return R.drawable.sigil_tome;
            case "Моряк":return R.drawable.sigil_trident;
            case "Писец":return R.drawable.sigil_raven;
            case "Солдат":return R.drawable.sigil_helm;
            case "Скиталец":return R.drawable.sigil_wings;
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
            case "Ааракокра":return R.drawable.sigil_eagle;
            case "Автогном":return R.drawable.sigil_automaton;
            case "Астральный эльф":return R.drawable.sigil_moon;
            case "Багбир":return R.drawable.beast_maw;
            case "Ведалкен":return R.drawable.sigil_eye;
            case "Вердан":return R.drawable.sigil_change;
            case "Гибрид Симиков":return R.drawable.beast_gazer;
            case "Гит":return R.drawable.sigil_portal;
            case "Гифф":return R.drawable.sigil_hippo;
            case "Гоблин":return R.drawable.sigil_goblin;
            case "Грунг":return R.drawable.sigil_frog;
            case "Дженази":return R.drawable.beast_vortex;
            case "Зайцегон":return R.drawable.sigil_hare;
            case "Калаштар":return R.drawable.sigil_charm;
            case "Кендер":return R.drawable.ic_nav_pack;
            case "Кенку":return R.drawable.sigil_raven;
            case "Кентавр":return R.drawable.sigil_hoof;
            case "Кобольд":return R.drawable.beast_wyrm;
            case "Кованый":return R.drawable.beast_golem;
            case "Леонин":return R.drawable.sigil_lion;
            case "Локата":return R.drawable.sigil_fish;
            case "Локсодон":return R.drawable.sigil_elephant;
            case "Людоящер":return R.drawable.sigil_scales;
            case "Минотавр":return R.drawable.sigil_bull;
            case "Плазмоид":return R.drawable.beast_slime;
            case "Полуорк":return R.drawable.beast_titan;
            case "Полуэльф":return R.drawable.beast_traveler;
            case "Сатир":return R.drawable.sigil_horns;
            case "Совлин":return R.drawable.sigil_owl;
            case "Тортл":return R.drawable.sigil_shell;
            case "Три-крин":return R.drawable.sigil_insect;
            case "Тритон":return R.drawable.sigil_trident;
            case "Фирболг":return R.drawable.beast_sprout;
            case "Фэйри":return R.drawable.beast_sprite;
            case "Хадози":return R.drawable.sigil_glide;
            case "Хобгоблин":return R.drawable.gear_heavy;
            case "Чейнджлинг":return R.drawable.sigil_mask;
            case "Шифтер":return R.drawable.beast_wolf;
            case "Юань-ти":return R.drawable.sigil_cobra;
            case "Аасимар":return R.drawable.sigil_wings;
            case "Гном":return R.drawable.sigil_gear;
            case "Голиаф":return R.drawable.sigil_peak;
            case "Дварф":return R.drawable.sigil_beard;
            case "Драконорождённый":return R.drawable.sigil_dragon;
            case "Табакси":return R.drawable.sigil_tabaxi;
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
            case "Животное":return R.drawable.beast_wolf;
            case "Дракон":return R.drawable.beast_wyrm;
            case "Аберрация":return R.drawable.beast_gazer;
            case "Бестия":return R.drawable.beast_demon;
            case "Великан":return R.drawable.beast_titan;
            case "Гуманоид":return R.drawable.beast_traveler;
            case "Жижа":return R.drawable.beast_slime;
            case "Конструкция":return R.drawable.beast_golem;
            case "Монстр":return R.drawable.beast_maw;
            case "Небожитель":return R.drawable.beast_halo;
            case "Нежить":return R.drawable.beast_skull;
            case "Растение":return R.drawable.beast_sprout;
            case "Фея":return R.drawable.beast_sprite;
            case "Элементаль":return R.drawable.beast_vortex;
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
            case "Животное":return paper?0xff28603b:0xff92d8a1;
            case "Дракон":return paper?0xffa43424:0xffff9082;
            case "Аберрация":return paper?0xff73419b:0xffd1a2fa;
            case "Бестия":return paper?0xff93234a:0xffff85a4;
            case "Великан":return paper?0xff714833:0xffd9ad86;
            case "Гуманоид":return paper?0xff245c91:0xff93c9ff;
            case "Жижа":return paper?0xff447222:0xffb1dc6b;
            case "Конструкция":return paper?0xff425d70:0xffa3c4d6;
            case "Монстр":return paper?0xff8e4914:0xffffad6e;
            case "Небожитель":return paper?0xff926006:0xffffda81;
            case "Нежить":return paper?0xff485464:0xffc5c6e2;
            case "Растение":return paper?0xff44712c:0xffb6e190;
            case "Фея":return paper?0xff9b3870:0xffffafe3;
            case "Элементаль":return paper?0xff0a6776:0xff74e1f3;
            default:return fallback;
        }
    }
}
