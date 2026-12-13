package ru.tavern.dnd;

import java.util.Set;

/** Read-only values. Situational amounts are hints, never an instruction to spend or roll. */
final class ClassBonuses {
    final int level,prof,str,dex,con,intel,wis,cha;
    final String cls,speed;
    final Set<String> traits;
    ClassBonuses(int level,int prof,String cls,String speed,Set<String> traits,int... mods){
        this.level=Math.max(1,Math.min(20,level));
        this.prof=prof;this.cls=cls;this.speed=speed;this.traits=traits;
        str=mods[0];dex=mods[1];con=mods[2];intel=mods[3];wis=mods[4];cha=mods[5];
    }
    static int minOne(int n){return Math.max(1,n);}
    static String plus(int n){return n<0?String.valueOf(n):"+"+n;}
    static String dice(String die,int n){return die+(n==0?"":plus(n));}
    int dc(int mod){return 8+prof+mod;}
    int aura(){return traits.contains("Аура защиты")?minOne(cha):0;}
    int charismaBonus(){return traits.contains("Потустороннее очарование")?minOne(wis):0;}
    int psionicDie(){return level>=17?12:level>=11?10:level>=5?8:6;}
    int bardDie(){return level>=15?12:level>=10?10:level>=5?8:6;}
    int monkDie(){return level>=17?12:level>=11?10:level>=5?8:6;}
    int superiority(){return level>=18?12:level>=10?10:8;}
    int rogueDice(){return (level+1)/2;}
    int rage(){return BarbarianProgression.rageDamage(level);}
    String uses(int value){return "Использований · "+minOne(value);}
    String value(String t,String pick,String source){
        int n=level;
        String bard="1к"+bardDie(),monk="1к"+monkDie(),psi="1к"+psionicDie();
        switch(t){
            case "Вдохновляющее перемещение":
            case "Тактическое перемещение":
            case "Инстинктивный бросок":
            case "Неумолимый мститель":
            case "Выдающийся атлет":
                return speed.matches("[0-9]{1,6}")?"До "+(Integer.parseInt(speed)/2)+" фт":"";
            case "Повышенная сосредоточенность":return "Терпеливая оборона · временные хиты 2к"+monkDie();
            case "Кара защиты":return "Укрытие наполовину · КД и спасброски Ловкости +2";
            case "Вор заклинаний":return "СЛ спасброска Интеллекта "+dc(intel);
            case "Построение заклинаний":return "Целей · 1 + уровень заклинания";
            case "Бардовское вдохновение":return bard+" · "+uses(cha);
            case "Мастер на все руки":return "Навыки без владения "+plus(prof/2);
            case "Боевое вдохновение":return "КД или урон цели +"+bard;
            case "Острое словцо":return "Вычесть "+bard+" из броска противника";
            case "Непревзойдённый навык":return "Проверка или атака +"+bard;
            case "Мантия вдохновения":return "До "+minOne(cha)+" целей · временные хиты 2 × "+bard;
            case "Совместный танец":return "Инициатива +"+bard;
            case "Ослепительные фуэте":return "КД без доспехов и щита "+(10+dex+cha)+" · безоружный удар "+dice(bard,dex);
            case "Ярость":return "Урон от Силы "+plus(rage())+" · "+uses(BarbarianProgression.rageUses(n));
            case "Защита без доспехов":return "Базовый КД "+(10+dex+("Монах".equals(source)?wis:con));
            case "Быстрое передвижение":return "Без тяжёлых доспехов +10 фт";
            case "Жестокий удар":return "Урон +"+(n>=17?2:1)+"к10";
            case "Улучшенный Жестокий удар":case "Улучшенный Жестокий удар (13)":case "Улучшенный Жестокий удар (17)":
                return "Урон +"+(n>=17?2:1)+"к10 · раскалывающий удар +5 к атаке союзника";
            case "Непреклонная ярость":return "Хиты при успехе · "+2*n;
            case "Неукротимая мощь":return "Нижняя граница · значение Силы";
            case "Дикий чемпион":return "Сила и Телосложение +4, максимум 25";
            case "Бешенство":return "Первое попадание от Силы в свой ход +"+rage()+"к6";
            case "Пугающее присутствие":case "Ветви Древа":return "СЛ спасброска "+dc(str);
            case "Аспект дикой природы":
                if(pick.startsWith("Сова"))return "Тёмное зрение +60 фт";
                if(pick.startsWith("Лосось"))return "Плавание "+speed+" фт";
                if(pick.startsWith("Пантера"))return "Лазание "+speed+" фт";
                return "";
            case "Сила дикой природы":return "При выборе полёта · "+speed+" фт";
            case "Жизненная сила Древа":return "Временные хиты · себе "+n+", союзнику "+rage()+"к6";
            case "Колотящие корни":return "Досягаемость в свой ход +10 фт";
            case "Божественный гнев":return "Первое попадание в свой ход +"+dice("1к6",n/2);
            case "Воин богов":return "Запас лечения · "+BarbarianProgression.zealotDice(n)+"к12";
            case "Концентрация фанатика":return "Повторный спасбросок "+plus(rage());
            case "Ярость богов":return "Полёт "+speed+" фт · восстановление "+n+" хитов";
            case "Второе дыхание":return "Лечение 1к10+"+n+" · "+uses(n>=10?4:n>=4?3:2);
            case "Всплеск действий":return uses(n>=17?2:1);
            case "Тактическое мышление":return "Проверка +1к10";
            case "Упорный":return "Повторный спасбросок +"+n+" · "+uses(n>=17?3:n>=13?2:1);
            case "Дополнительная атака":return "Атак за действие · 2";
            case "Две дополнительные атаки":return "Атак за действие · 3";
            case "Три дополнительные атаки":return "Атак за действие · 4";
            case "Боевое превосходство":case "Улучшенное Боевое превосходство":case "Абсолютное Боевое превосходство":
                return "Кости "+(n>=15?6:n>=7?5:4)+"к"+superiority()+" · СЛ от Силы "+dc(str)+", от Ловкости "+dc(dex);
            case "Неослабевающий":return "Кость приёма 1к8";
            case "Псионическая сила":
                return "Запас "+(4+2*((n-1)/4))+"к"+psionicDie()+
                    ("Пси-воин".equals(source)||"Воин".equals(source)?" · удар и защита "+dice(psi,intel)+" (защита от 1)":" · проверка +"+psi);
            case "Адепт-телекинетик":return "СЛ толчка "+dc(intel);
            case "Оплот силы":return "До "+minOne(intel)+" целей · половинное укрытие (+2 КД и спасброски Ловкости)";
            case "Улучшенные критические попадания":return "Критическое попадание · 19–20";
            case "Превосходные критические попадания":return "Критическое попадание · 18–20";
            case "Уцелевший":return "Восстановление при ранении · "+(5+con)+" хитов";
            case "Магическое восстановление":case "Природное восстановление":return "Сумма уровней ячеек · до "+((n+1)/2);
            case "Усиленное воплощение":return "Один бросок урона школы Воплощения "+plus(intel);
            case "Волшебный оберег":return "Максимум хитов оберега · "+(2*n+intel);
            case "Разрушитель заклинаний":return "Проверка рассеивания "+plus(prof);
            case "Третий глаз":return "Вариант тёмного зрения · 120 фт";
            case "Знамение":case "Великое знамение":return "Кости знамения · "+(n>=14?3:2)+"к20";
            case "Первозданный орден":return pick.startsWith("Волхв")?"Тайная магия и Природа "+plus(minOne(wis)):"";
            case "Божественный орден":return pick.startsWith("Чудотворец")?"Тайная магия и Религия "+plus(minOne(wis)):"";
            case "Дикий облик":return "Временные хиты · "+n+" · "+uses(n>=17?4:n>=6?3:2);
            case "Ярость стихий":case "Улучшенная ярость стихий":
                if(pick.startsWith("Удар природы"))return "Удар природы +"+(n>=15?2:1)+"к8";
                return pick.startsWith("Могущественное")?"Урон заговоров Друида "+plus(wis)+(n>=15?" · дистанция от 10 фт +300 фт":""):"";
            case "Звёздная карта":case "Шаг в лунный свет":case "Боевой священник":
            case "Защищающая вспышка":case "Корона света":case "Шквал исцеления и боли":
            case "Природная завеса":case "Странствующий в туманах":return uses(wis);
            case "Звёздный облик":case "Мерцающие созвездия":
                return "Лучник и Чаша · "+dice((n>=10?2:1)+"к8",wis)+(n>=10?" · полёт Дракона 20 фт":"");
            case "Космическое знамение":return "Поправка ±1к6 · "+uses(wis);
            case "Помощь земли":return "Урон и лечение · "+(n>=14?4:n>=10?3:2)+"к6";
            case "Облики круга":return "В облике · КД до "+(13+wis)+" (если выше), временные хиты "+3*n+", ПО до "+(n/3);
            case "Улучшенные облики круга":return "В облике · спасброски Телосложения "+plus(wis);
            case "Лунный облик":return "Урон в облике +2к10 раз за ход";
            case "Гнев моря":case "Дар океана":return "Урон "+minOne(wis)+"к6 · СЛ "+dc(wis);
            case "Родство с морями":return "Плавание "+speed+" фт · радиус 10 фт";
            case "Бурерождённый":return "В эманации · полёт "+speed+" фт";
            case "Проведение божественности":
                if("Паладин".equals(source))return uses(n>=11?3:2);
                return "Божественная искра "+dice((n>=18?4:n>=13?3:n>=7?2:1)+"к8",wis)+" · СЛ "+dc(wis)+" · "+uses(n>=18?4:n>=6?3:2);
            case "Испепеление нежити":return "Урон "+minOne(wis)+"к8";
            case "Благословлённые удары":case "Улучшенные Благословлённые удары":
                if(pick.startsWith("Божественный удар"))return "Божественный удар +"+(n>=14?2:1)+"к8";
                return pick.startsWith("Могущественное")?"Урон заговоров Жреца "+plus(wis)+(n>=14?" · временные хиты "+Math.max(0,2*wis):""):"";
            case "Направленный удар":return "Бросок атаки +10";
            case "Поборник жизни":case "Благословенный целитель":return "Дополнительное лечение · 2 + уровень ячейки";
            case "Сохранение жизни":return "Запас лечения · "+5*n;
            case "Улучшенная двуличность":return "Лечение · "+n;
            case "Сияние рассвета":return "Урон 2к10+"+n+" · СЛ "+dc(wis);
            case "Улучшенная защищающая вспышка":return "Временные хиты "+dice("2к6",wis);
            case "Магия договора":return "Ячеек "+(n>=17?4:n>=11?3:n>=2?2:1)+" · уровень "+Math.min(5,(n+1)/2);
            case "Магическая изворотливость":return "Восстановление ячеек · "+(n>=11?2:1);
            case "Шаги феи":return "Временные хиты 1к10 · "+uses(cha);
            case "Туманное исчезновение":return "Урон 2к10 · СЛ "+dc(cha);
            case "Пробуждённый разум":case "Телепатическая речь":return "Дальность связи · "+minOne(cha)+" миль";
            case "Создание раба":return "Временные хиты аберрации · "+Math.max(0,n+cha);
            case "Благословение Темнейшего":return "Временные хиты · "+minOne(n+cha);
            case "Удача Темнейшего":return "Проверка или спасбросок +1к10 · "+uses(cha);
            case "Бросок сквозь ад":return "Урон 8к10 · СЛ "+dc(cha);
            case "Лечащий свет":return "Запас "+(n+1)+"к6 · за раз до "+minOne(cha)+" костей";
            case "Сияющая душа":return "Огонь или излучение по одной цели "+plus(cha);
            case "Небесное сопротивление":return "Временные хиты · себе "+Math.max(0,n+cha)+", союзникам "+Math.max(0,n/2+cha);
            case "Жгучее возмездие":return "Урон "+dice("2к8",cha);
            case "Боевые искусства":return "Кость "+monk+" · от Силы "+dice(monk,str)+", от Ловкости "+dice(monk,dex);
            case "Монашеская сосредоточенность":return "Очки "+n+" · СЛ "+dc(wis);
            case "Движение без доспехов":return "Без доспехов и щита +"+(10+5*((n-2)/4))+" фт";
            case "Феноменальный метаболизм":return "Лечение "+dice(monk,n);
            case "Отражение атак":case "Отражение энергий":return "Снижение "+dice("1к10",dex+n)+" · ответ "+dice("2к"+monkDie(),dex)+" · СЛ "+dc(wis);
            case "Медленное падение":return "Снижение урона до "+(5*n);
            case "Ошеломляющий удар":case "Техника открытой ладони":return "СЛ "+dc(wis);
            case "Тело и разум":return "Ловкость и Мудрость +4, максимум 25";
            case "Калечащая рука":return "Урон "+dice(monk,wis);
            case "Исцеляющая рука":case "Здоровое тело":return "Лечение "+dice(monk,wis)+(t.equals("Здоровое тело")?" · "+uses(wis):"");
            case "Рука абсолютного милосердия":return "Лечение "+dice("4к10",wis);
            case "Дрожащая ладонь":return "Урон 10к12 · СЛ "+dc(wis);
            case "Родство со стихиями":return "Досягаемость +10 фт · СЛ "+dc(wis);
            case "Стихийный выброс":return "Урон 3к"+monkDie()+" · СЛ "+dc(wis);
            case "Поступь стихий":return "Полёт и плавание "+speed+" фт";
            case "Воплощение стихий":return "Скорость +20 фт · дополнительный урон "+monk;
            case "Теневые искусства":case "Теневой взор":return "Тёмное зрение +60 фт";
            case "Возложение рук":return "Запас лечения · "+5*n;
            case "Аура защиты":return "Спасброски "+plus(minOne(cha))+" · радиус "+(n>=18?30:10)+" фт";
            case "Порицание врагов":return "До "+minOne(cha)+" целей · СЛ "+dc(cha);
            case "Сияющие удары":return "Рукопашное оружие или безоружный удар +1к8 излучением";
            case "Ангел возмездия":return "Полёт 60 фт · СЛ "+dc(cha);
            case "Гнев природы":return "СЛ "+dc(cha);
            case "Бессмертный страж":return "Восстановление · "+3*n+" хитов";
            case "Священное оружие":return "Атака выбранным оружием "+plus(minOne(cha));
            case "Священный ореол":return "Урон излучением · "+Math.max(0,prof+cha);
            case "Воодушевляющая кара":return "Временные хиты 2к8+"+n;
            case "Несравненный атлет":return "Высота и длина прыжка +10 фт";
            case "Аура рвения":return "Скорость +10 фт";
            case "Блестящая оборона":return "КД против одной атаки "+plus(minOne(cha))+" · "+uses(cha);
            case "Коварная атака":return "Дополнительный урон +"+rogueDice()+"к6";
            case "Хитрый удар":case "Улучшенный Хитрый удар":case "Бесчестные удары":
            case "Раздирание разума":case "Смертельный удар":return "СЛ спасброска "+dc(dex);
            case "Надёжный талант":return "Минимум на к20 при владении · 10";
            case "Форточник":return "Лазание "+speed+" фт";
            case "Воровские рефлексы":return "Второй ход · инициатива −10";
            case "Психические клинки":return "Атака "+plus(prof+Math.max(str,dex))+" · урон "+dice("1к6",Math.max(str,dex))+" или "+dice("1к4",Math.max(str,dex));
            case "Клинки души":return "Поправка к атаке +"+psi;
            case "Ликвидация":return "Коварная атака в первом раунде +"+n;
            case "Покрытое ядом оружие":return "Урон ядом 2к6 · СЛ "+dc(dex);
            case "Избранный враг":return "Метка охотника +"+(n>=20?"1к10":"1к6")+" · "+uses(2+(n-1)/4);
            case "Всепролазность":return "Без тяжёлых доспехов +10 фт · лазание и плавание "+speed+" фт";
            case "Неутомимый":return "Временные хиты "+dice("1к8",wis)+" · "+uses(wis);
            case "Дикие чувства":return "Слепое зрение 30 фт";
            case "Гроза врагов":return "Метка охотника +1к10 вместо 1к6";
            case "Добыча охотника":return pick.startsWith("Убийца колоссов")?"По раненой цели +1к8 раз за ход":"";
            case "Ужасающие удары":return "Раз за ход по цели +"+(n>=11?"1к6":"1к4");
            case "Потустороннее очарование":return "Проверки Харизмы "+plus(minOne(wis));
            case "Грозный налётчик":return "Инициатива "+plus(Math.max(0,wis))+" · на первом ходу +10 фт · удар +"+(n>=11?"2к8":"2к6")+" · "+uses(wis);
            case "Охотничья ярость":return "Ужасающий удар +2к8 · СЛ "+dc(wis);
            case "Врождённое чародейство":return "СЛ заклинаний Чародея +1";
            case "Источник магии":return "Очки чародейства · "+n;
            case "Чародейское восстановление":return "Восстановление до "+n/2+" очков";
            case "Искажающее схлопывание":return "Урон 3к10 · СЛ "+dc(cha);
            case "Драконья устойчивость":return "Базовый КД "+(10+dex+cha)+" · максимум хитов +"+n;
            case "Родство со стихией":return "Урон ("+(pick.isEmpty()?"выбранная стихия":pick)+") "+plus(cha);
            case "Крылья дракона":return "Полёт 60 фт";
            case "Восстановление баланса":return uses(cha);
            case "Бастион закона":return "Снижение урона · от 1к8 до 5к8";
            case "Подчинение удачи":return "Поправка к броску ±1к4";
            case "Боевой стиль":case "Дополнительный Боевой стиль":
                return pick.isEmpty()||pick.equals(t)||pick.endsWith("Боевой стиль")?"":style(pick);
            default:return style(t);
        }
    }

    String style(String t){
        switch(t){
            case "Дуэлянт":return "Одной рукой без второго оружия +2 к урону";
            case "Стрельба":return "Дальнобойное оружие +2 к атаке";
            case "Оборона":return "В доспехах +1 КД";
            case "Сражение метательным оружием":return "При метании +2 к урону";
            case "Сражение вслепую":return "Слепое зрение 10 фт";
            case "Сражение без оружия":return "Урон "+dice("1к6",str)+" или "+dice("1к8",str)+" без оружия и щита";
            case "Перехват":return "Снижение урона 1к10+"+prof;
            default:return "";
        }
    }
}
