package ru.tavern.dnd;

import java.util.*;

/** A disposable projection. Manual and imported sheet fields remain the source of truth. */
final class GuideEffects {
    static final String[] STATS={"str","dex","con","int","wis","cha"};
    static final String[] NAMES={"Сила","Ловкость","Телосложение","Интеллект","Мудрость","Харизма"};
    static final String[] SKILLS={"acrobatics","animal handling","arcana","athletics","deception","history","insight","intimidation","investigation","medicine","nature","perception","performance","persuasion","religion","sleight of hand","stealth","survival"};
    static final String[] LABELS={"Акробатика","Уход за животными","Тайная магия","Атлетика","Обман","История","Проницательность","Запугивание","Расследование","Медицина","Природа","Восприятие","Выступление","Убеждение","Религия","Ловкость рук","Скрытность","Выживание"};
    final Set<String> training=new LinkedHashSet<>(), saves=new HashSet<>(), notes=new LinkedHashSet<>();
    final Map<String,Integer> skills=new HashMap<>();
    final Map<String,String> spells=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    final Map<String,List<Increase>> increases=new HashMap<>();
    final int level;
    String order="";
    boolean alert,landOverride;
    final Set<String> subclassSpells=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    GuideEffects(int level){this.level=Math.max(1,level);}
    static final class Increase {
        final int index, cap;
        int points;
        Increase(int index,int points,int cap){this.index=index;this.points=points;this.cap=cap;}
    }
    final Map<String,Integer> skillSources=new HashMap<>();
    final Map<String,Integer> saveSources=new HashMap<>();
    private int sourceIndex=-1;
    int score(String key,int base){
        return score(key,base,null);
    }
    // Apply smaller caps first. Report only points actually applied, in the same order.
    int score(String key,int base,Map<Integer,Integer> applied){
        List<Increase> boosts=increases.get(key);
        if(boosts==null)return base;
        int value=base;
        for(Increase boost:boosts){
            int delta=Math.max(0,Math.min(boost.cap-value,boost.points));
            if(applied!=null&&delta>0)applied.merge(boost.index,delta,Integer::sum);
            value+=delta;
        }
        return value;
    }
    private void increase(String key,int amount,int cap){
        List<Increase> boosts=increases.computeIfAbsent(key,k->new ArrayList<>());
        int i=0;
        while(i<boosts.size()&&boosts.get(i).cap<=cap)i++;
        boosts.add(i,new Increase(sourceIndex,amount,cap));
    }
    void spell(String source,String name){if(!name.isEmpty())spells.putIfAbsent(name,source);}
    private void lineage(String source,String cantrip,String third,String fifth){
        spell(source,cantrip);
        if(level>=3)spell(source,third);
        if(level>=5)spell(source,fifth);
    }
    private void skill(String label,int rank){
        int i=Arrays.asList(LABELS).indexOf(label);
        if(i>=0&&rank>skills.getOrDefault(SKILLS[i],0)){skills.put(SKILLS[i],rank);skillSources.put(SKILLS[i],sourceIndex);}
    }
    private void saveTraining(String... keys){for(String key:keys)if(saves.add(key))saveSources.put(key,sourceIndex);}
    static boolean tableGrant(String title){
        return title.startsWith("Заклинания ")||title.endsWith(" заклинания")&&
            Arrays.asList("Заводные заклинания","Псионические заклинания","Драконьи заклинания").contains(title);
    }
    // Resolve upgrades after all ordinary proficiencies, independent of list order.
    final Map<String,Integer> initialTraining=new HashMap<>();
    private final Map<Integer,String> upgrades=new LinkedHashMap<>();
    final Map<Integer,String> featDetails=new LinkedHashMap<>();
    void resolveUpgrades(Map<String,Integer> base){
        for(Map.Entry<Integer,String> item:upgrades.entrySet()){
            int pos=Arrays.asList(LABELS).indexOf(item.getValue());
            if(pos<0)continue;
            String key=SKILLS[pos];
            int rank=Math.max(base.getOrDefault(key,0),skills.getOrDefault(key,0));
            sourceIndex=item.getKey();
            if(rank==1)initialTraining.put(key,base.getOrDefault(key,0)>0?-1:skillSources.get(key));
            if(rank<2)skill(item.getValue(),rank+1);
        }
        upgrades.clear();
    }

    void applyFeat(String title,List<String> picks,int index){
        sourceIndex=index;
        int cap=title.startsWith("Дар ")?30:20;
        for(String choice:picks){
            int stat=Arrays.asList(NAMES).indexOf(choice);
            if(stat<0)continue;
            if(!"Посвящённый в магию".equals(title))increase(STATS[stat],1,cap);
            if("Устойчивый".equals(title))saveTraining(STATS[stat]);
        }
        switch(title){
            case "Внимательный":case "Острый ум":
                if(picks.size()>1)upgrades.put(index,picks.get(1));
                break;
            case "Эксперт в навыке":
                if(picks.size()>1)skill(picks.get(1),1);
                if(picks.size()>2)skill(picks.get(2),2);
                break;
            case "Дебошир":featDetails.put(index,"Импровизированное оружие");break;
            case "Отравитель":featDetails.put(index,"Инструменты отравителя");break;
            case "Шеф-повар":featDetails.put(index,"Инструменты повара");break;
            case "Музыкант":case "Самоделкин":
                if(!picks.isEmpty())featDetails.put(index,String.join(", ",picks));
                break;
            case "Мастер оружия":
                if(picks.size()>1)featDetails.put(index,"Искусность · "+picks.get(1));
                break;
            case "Дар сопротивления энергии":
                if(picks.size()>2)featDetails.put(index,"Сопротивление · "+picks.get(1)+", "+picks.get(2));
                break;
            case "Затронутый тенью":spell(title,"Невидимость");break;
            case "Затронутый феями":spell(title,"Туманный шаг");break;
            case "Телекинетик":spell(title,"Волшебная рука");break;
            case "Телепат":spell(title,"Обнаружение мыслей");break;
            case "Одарённый":
                for(String pick:picks)if(pick.startsWith("Инструмент · "))featDetails.merge(index,pick,(a,b)->a+", "+b);else skill(pick,1);
                break;
            case "Дар умелости":
                for(String label:LABELS)skill(label,1);
                if(picks.size()>1)skill(picks.get(1),2);
                break;
            case "Воинская подготовка":training.add("weapon-martial");break;
            case "Знаток лёгких доспехов":Collections.addAll(training,"armor-light","armor-label");break;
            case "Знаток средних доспехов":training.add("armor-medium");break;
            case "Знаток тяжёлых доспехов":training.add("armor-heavy");break;
        }
    }
    void apply(String title,List<String> picks){apply(title,picks,-1);}
    void apply(String title,List<String> picks,int index){
        sourceIndex=index;
        String first=picks.isEmpty()?"":picks.get(0);
        switch(title){
            case "Дикий чемпион": increase("str",4,25);increase("con",4,25);break;
            case "Тело и разум": increase("dex",4,25);increase("wis",4,25);break;
            case "Увеличение характеристик":case "Эпический дар":
                for(String choice:picks){
                    int i=Arrays.asList(NAMES).indexOf(choice);
                    if(i>=0)increase(STATS[i],1,title.equals("Эпический дар")?30:20);
                }
                break;
            case "Экспертность":case "Академические знания":
                for(String choice:picks)skill(choice,2);break;
            case "Искусный исследователь":
                skill(first,2);if(picks.size()>1)notes.add("Языки · "+picks.get(1));break;
            case "Ученик войны":
                if(!first.isEmpty())notes.add("Инструменты · "+first);
                if(picks.size()>1)skill(picks.get(1),1);break;
            case "Умелый":case "Первобытное знание":case "Обострённые чувства":
            case "Потустороннее очарование":case "Бонусные владения":
                for(String choice:picks)skill(choice,1);break;
            case "Звёздные чувства":case "Древесная бдительность":case "Длинные уши":
                skill("Восприятие",1);break;
            case "Скрытность багбира":case "Тихие перья":skill("Скрытность",1);break;
            case "Убедительный":skill("Убеждение",1);break;
            case "Наблюдательный и спортивный":skill("Восприятие",1);skill("Атлетика",1);break;
            case "Угрожающий вид":skill("Запугивание",1);break;
            case "Гуляка":skill("Выступление",1);skill("Убеждение",1);
                if(!first.isEmpty())notes.add("Инструменты · "+first);break;
            case "Особая сборка":case "Владение инструментами":
                for(String pick:picks)notes.add("Инструменты · "+pick);break;
            case "Астральный транс":case "Неустанная скрупулёзность":case "Специальная сборка":
                skill(first,1);
                if(picks.size()>1)notes.add(title+" · "+picks.get(1));break;
            case "Уцелевший":case "Любопытство кендеров":case "Подготовка кенку":case "Инстинкты охотника":
            case "Знания охотника":case "Впечатляющий вид":case "Универсальность навыков":
            case "Инстинкты чейнджлинга":
                for(String pick:picks)skill(pick,1);break;
            case "Астральное пламя":if(!first.isEmpty())spell(title,first);break;
            case "Воровской жаргон":notes.add(title);if(!first.isEmpty())notes.add("Языки · "+first);break;
            case "Подготовка гиффа":notes.add("Огнестрельное оружие");break;
            case "Воздух":spell(title,"Левитация");break;
            case "Земля":spell(title,"Бесследное передвижение");break;
            case "Вода":if(level>=3)spell(title,"Сотворение или уничтожение воды");break;
            case "Огонь":spell(title,"Сотворение пламени");if(level>=3)spell(title,"Огненные ладони");break;
            case "Управление воздухом и водой":
                spell(title,"Туманное облако");if(level>=3)spell(title,"Порыв ветра");break;
            case "Врождённая магия юань-ти":
                spell(title,"Ядовитые брызги");if(level>=3)spell(title,"Внушение");break;
            case "Магия фей":lineage(title,"Искусство друидов","Огонь фей","Увеличение/уменьшение");break;
            case "Гитцерай":lineage(title,"Волшебная рука","Щит","Обнаружение мыслей");break;
            case "Гитъянки":
                lineage(title,"Волшебная рука","Прыжок","Туманный шаг");
                Collections.addAll(training,"armor-light","armor-medium");
                notes.add("Оружие · Короткий меч, Длинный меч, Двуручный меч");
                if(Arrays.asList(LABELS).contains(first))skill(first,1);
                else if(!first.isEmpty())notes.add("Инструменты · "+first);
                if(picks.size()>1)notes.add("Языки · "+picks.get(1));break;
            case "Инстинкт выживания":skill("Выживание",1);break;
            case "Подготовка хобгоблина":training.add("armor-light");for(String pick:picks)notes.add("Оружие · "+pick);break;
            case "Кошачьи способности":skill("Восприятие",1);skill("Скрытность",1);break;
            case "Орудия милосердия":skill("Проницательность",1);skill("Медицина",1);notes.add("Набор травника");break;
            case "Инструменты Убийцы":notes.add("Набор для грима");notes.add("Набор отравителя");break;
            case "Скользкий ум":saveTraining("wis","cha");break;
            case "Обученный выживать":saveTraining(STATS);break;
            case "Железный разум":saveTraining(first.equals("Харизма")?"cha":first.equals("Интеллект")?"int":"wis");break;
            case "Боевая подготовка":Collections.addAll(training,"weapon-martial","armor-medium","armor-label");break;
            case "Божественный орден":case "Первозданный орден":
                order=first;
                if(first.equals("Защитник"))Collections.addAll(training,"weapon-martial","armor-heavy");
                if(first.equals("Смотритель"))Collections.addAll(training,"weapon-martial","armor-medium");
                break;
            case "Универсальность":
                alert="Бдительный".equals(first);
                if("Одарённый".equals(first))for(String pick:picks){
                    if(pick.startsWith("Инструмент · "))notes.add(pick);
                    else skill(pick,1);
                }
                break;
            case "Таинственные воззвания":
                for(String pick:picks){
                    if("Договор цепи".equalsIgnoreCase(pick))spell(pick,"Обретение фамильяра");
                    if("Доспех теней".equalsIgnoreCase(pick))spell(pick,"Доспехи мага");
                }
                break;
            case "Несущий свет":spell(title,"Свет");break;
            case "Потустороннее присутствие":spell(title,"Чудотворство");break;
            case "Гномья родословная":
                if(first.equals("Лесной гном")){spell(first,"Малая иллюзия");spell(first,"Разговор с животными");}
                if(first.equals("Скальный гном")){spell(first,"Починка");spell(first,"Фокусы");}break;
            case "Эльфийская родословная":
                if(first.equals("Дроу"))lineage(first,"Пляшущие огоньки","Огонь фей","Тьма");
                if(first.equals("Высший эльф"))lineage(first,"Фокусы","Обнаружение магии","Туманный шаг");
                if(first.equals("Лесной эльф"))lineage(first,"Искусство друидов","Скороход","Бесследное передвижение");break;
            case "Наследие Исчадия":
                if(first.equals("Наследие Бездны"))lineage(first,"Ядовитые брызги","Луч болезни","Удержание личности");
                if(first.equals("Хтоническое наследие"))lineage(first,"Леденящее прикосновение","Псевдожизнь","Луч слабости");
                if(first.equals("Инфернальное наследие"))lineage(first,"Огненный снаряд","Адское возмездие","Тьма");break;
            case "Говорящий с животными":spell(title,"Животные чувства");spell(title,"Разговор с животными");break;
            case "Говорящий с природой":spell(title,"Общение с природой");break;
            case "Избранный враг":spell(title,"Метка охотника");break;
            case "Друидический язык":notes.add(title);spell(title,"Разговор с животными");break;
            case "Слова Творения":spell(title,"Слово силы: исцеление");spell(title,"Слово силы: смерть");break;
            case "Кара Паладина":spell(title,"Божественная кара");break;
            case "Верный скакун":spell(title,"Обретение скакуна");break;
            case "Улучшенная Волшебная рука":spell(title,"Волшебная рука");break;
            case "Теневые искусства":spell(title,"Малая иллюзия");spell(title,"Тьма");break;
            case "Родство со стихиями":spell(title,"Стихийность");break;
            case "Улучшенные иллюзии":spell(title,"Малая иллюзия");break;
            case "Мастер телекинеза":spell(title,"Телекинез");break;
            case "Звёздная карта":spell(title,"Наставление");spell(title,"Направляющий снаряд");break;
            case "Разрушитель заклинаний":spell(title,"Контрзаклинание");spell(title,"Рассеивание магии");break;
            case "Иллюзорные существа":spell(title,"Вызов Зверя");spell(title,"Вызов Феи");break;
            case "Чарующая магия":spell(title,"Очарование личности");spell(title,"Отражения");break;
            case "Мантия величия":spell(title,"Приказ");break;
            case "Мастерство заклинателя":case "Фирменные заклинания":case "Магические открытия":
            case "Таинственный арканум":case "Сотворение заклинаний":case "Магия договора":
                for(String value:picks)spell(title,value);break;
            default:if(title.startsWith("Специалист школы "))for(String value:picks)spell(title,value);
        }
    }
}
