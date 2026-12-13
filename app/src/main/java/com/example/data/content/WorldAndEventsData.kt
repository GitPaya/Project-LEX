package com.example.data.content

import com.example.domain.model.AchievementDef
import com.example.domain.model.BackgroundOption
import com.example.domain.model.CareerAspirationOption
import com.example.domain.model.CareerPathNode
import com.example.domain.model.EventChoice
import com.example.domain.model.GameEvent
import com.example.domain.model.InterestOption
import com.example.domain.model.LocationAction
import com.example.domain.model.LocationActionType
import com.example.domain.model.NpcCharacter
import com.example.domain.model.NpcDialogue
import com.example.domain.model.NpcDialogueChoice
import com.example.domain.model.StatDelta
import com.example.domain.model.UniversityOption
import com.example.domain.model.WorldLocation

object WorldAndEventsData {

    val universities: List<UniversityOption> = listOf(
        UniversityOption(
            id = "msal",
            shortName = "МГЮА им. О.Е. Кутафина",
            fullName = "Московский государственный юридический университет им. О.Е. Кутафина",
            programName = "Гражданско-правовой профиль",
            city = "Москва",
            stipendRub = 4500,
            description = "Сильнейшая практико-ориентированная школа гражданского права и активная юридическая клиника.",
            bonusLabel = "+4 Практика, +3 Переговоры",
            statBonus = StatDelta(practicalExp = 4, negotiation = 3, legalKnowledge = 2)
        ),
        UniversityOption(
            id = "msu",
            shortName = "Юрфак МГУ",
            fullName = "Юридический факультет МГУ им. М.В. Ломоносова",
            programName = "Частное право и цивилистика",
            city = "Москва",
            stipendRub = 4800,
            description = "Фундаментальная академическая подготовка, глубокая теория права и богатейшая научная библиотека.",
            bonusLabel = "+5 Юр. знания, +4 Аналитика",
            statBonus = StatDelta(legalKnowledge = 5, analytics = 4, logic = 2)
        ),
        UniversityOption(
            id = "spbu",
            shortName = "Юрфак СПбГУ",
            fullName = "Юридический факультет Санкт-Петербургского государственного университета",
            programName = "Право и правоприменение",
            city = "Санкт-Петербург",
            stipendRub = 4400,
            description = "Знаменитая петербургская школа цивилистики, внимание к риторике, логике и судебной практике.",
            bonusLabel = "+4 Логика, +4 Красноречие",
            statBonus = StatDelta(logic = 4, eloquence = 4, literacy = 3)
        )
    )

    val backgrounds: List<BackgroundOption> = listOf(
        BackgroundOption(
            id = "regional_scholar",
            title = "Стипендиат из региона",
            subtitle = "Упорство, бюджетное место и жизнь в общежитии",
            bioSnippet = "Поступил(а) на бюджет благодаря высоким баллам ЕГЭ и привык(ла) рассчитывать на собственную дисциплину.",
            statBonus = StatDelta(logic = 4, literacy = 4, ethics = 5, money = 9500)
        ),
        BackgroundOption(
            id = "legal_dynasty",
            title = "Семья юристов",
            subtitle = "Домашняя библиотека кодексов и первые связи",
            bioSnippet = "С детства слышал(а) за ужином обсуждения договоров и судебных процессов, но предстоит доказать собственную состоятельность.",
            statBonus = StatDelta(legalKnowledge = 4, connections = 8, reputation = 4, money = 18000)
        ),
        BackgroundOption(
            id = "debate_captain",
            title = "Капитан школьных дебатов",
            subtitle = "Уверенная речь и хладнокровие в споре",
            bioSnippet = "Побеждал(а) в городских дебатах и олимпиадах по обществознанию, мечтает блистать в зале судебных заседаний.",
            statBonus = StatDelta(eloquence = 6, negotiation = 5, connections = 4, money = 12500)
        ),
        BackgroundOption(
            id = "tech_analyst",
            title = "Технарь-аналитик",
            subtitle = "Структурное мышление и внимание к деталям",
            bioSnippet = "Перешёл(ла) от математики и алгоритмов к праву, видя в законах точную логическую систему.",
            statBonus = StatDelta(analytics = 6, logic = 5, literacy = 2, money = 13500)
        )
    )

    val interests: List<InterestOption> = listOf(
        InterestOption(
            id = "consumer_protection",
            title = "Защита прав граждан",
            subtitle = "Споры потребителей, аренда и социальная справедливость",
            statBonus = StatDelta(ethics = 5, negotiation = 3)
        ),
        InterestOption(
            id = "corporate_deals",
            title = "Договоры и бизнес",
            subtitle = "Сделки, корпоративные структуры и правовые риски",
            statBonus = StatDelta(analytics = 4, negotiation = 3)
        ),
        InterestOption(
            id = "court_rhetoric",
            title = "Судебная риторика",
            subtitle = "Выступления, прения и убедительная аргументация",
            statBonus = StatDelta(eloquence = 5, logic = 2)
        ),
        InterestOption(
            id = "legal_science",
            title = "Теория и наука права",
            subtitle = "История права, римские источники и доктрина",
            statBonus = StatDelta(legalKnowledge = 4, literacy = 4)
        )
    )

    val aspirations: List<CareerAspirationOption> = listOf(
        CareerAspirationOption("advocacy", "Адвокатура", "Защита доверителей, независимость и судебные победы"),
        CareerAspirationOption("judiciary", "Судебная система", "Беспристрастная оценка доказательств и вынесение решений"),
        CareerAspirationOption("notary", "Нотариат", "Бесспорная юрисдикция, сделки и наследственные права"),
        CareerAspirationOption("corporate", "Корпоративный юрист", "Сопровождение бизнеса, контракты и сложные переговоры"),
        CareerAspirationOption("law_firm", "Собственная юрфирма", "Команда, стратегия и масштабные гражданские споры"),
        CareerAspirationOption("academia", "Наука и преподавание", "Исследования, доктрина и воспитание нового поколения юристов")
    )

    val locations: List<WorldLocation> = listOf(
        WorldLocation(
            id = "university",
            name = "Главный корпус и аудитории",
            subtitle = "Лекции, семинары, зачёты",
            description = "Мраморный вестибюль, расписание потоков и строгий взгляд преподавателей. Здесь закладывается фундамент правового мышления.",
            iconKey = "university",
            unlockHint = "Доступно с 1-го дня",
            npcIds = listOf("prof_sokolov", "doc_morozova"),
            actions = listOf(
                LocationAction("act_attend_class", "Пойти на занятие", "Выберите лекцию, семинар или экзамен", 0, false, LocationActionType.ATTEND_CLASS),
                LocationAction("act_campus_event", "Осмотреться в коридорах", "Учебные события и неожиданные ситуации", 10, true, LocationActionType.TRIGGER_EVENT)
            )
        ),
        WorldLocation(
            id = "library",
            name = "Научная библиотека",
            subtitle = "Кодексы, конспекты и глоссарий",
            description = "Тихий читальный зал с зелёными лампами, собраниями ГК РФ, Дигестами Юстиниана и доступом к судебной практике.",
            iconKey = "library",
            unlockHint = "Доступно с 1-го дня",
            npcIds = listOf("marina_starosta"),
            actions = listOf(
                LocationAction("act_library_drill", "Заняться по кодексам и терминам", "+Знания, +Аналитика, закрепление понятий", 14, true, LocationActionType.LIBRARY_DRILL)
            )
        ),
        WorldLocation(
            id = "dorm",
            name = "Общежитие / Дом",
            subtitle = "Отдых, сон, бюджет и самоподготовка",
            description = "Ваша комната: письменный стол с закладками в ГК РФ, тишина для самоподготовки и полноценный отдых для восстановления сил.",
            iconKey = "dorm",
            unlockHint = "Доступно с 1-го дня",
            npcIds = listOf("artyom_classmate"),
            actions = listOf(
                LocationAction("act_sleep", "Отдохнуть и лечь спать", "Восстанавливает энергию и переводит на следующее утро", 0, false, LocationActionType.REST_AND_SLEEP),
                LocationAction("act_self_study", "Повторить конспекты дома", "Спокойное повторение тем (+Грамотность, +Логика)", 10, true, LocationActionType.SELF_STUDY_HOME)
            )
        ),
        WorldLocation(
            id = "legal_clinic",
            name = "Юридическая клиника",
            subtitle = "Живые дела граждан под кураторством",
            description = "Приёмная бесплатной правовой помощи при факультете. Реальные обращения граждан, работа с документами и разбор ошибок с куратором.",
            iconKey = "clinic",
            unlockHint = "Открывается при Юр. знаниях ≥ 16 или после первого занятия",
            npcIds = listOf("ksenia_mentor"),
            actions = listOf(
                LocationAction("act_open_cases", "Взять дело на разбор", "6-этапная симуляция юридического дела", 0, false, LocationActionType.OPEN_CLINIC_CASES)
            )
        ),
        WorldLocation(
            id = "moot_court",
            name = "Учебный зал суда (Moot Court)",
            subtitle = "Дебаты, прения и гостевые лекции",
            description = "Зал с трибунами и судейским креслом. Студенческий клуб дебатов оттачивает аргументацию и знакомит с юридическими профессиями.",
            iconKey = "court",
            unlockHint = "Доступно с 1-го дня",
            npcIds = listOf("doc_volkov"),
            actions = listOf(
                LocationAction("act_moot_debate", "Выступить в учебных прениях", "+Красноречие, +Логика, +Репутация", 16, true, LocationActionType.MOOT_DEBATE)
            )
        ),
        WorldLocation(
            id = "campus_cafe",
            name = "Студенческая кофейня",
            subtitle = "Общение с группой и отдых",
            description = "Уютная кофейня напротив факультета. Здесь одногруппники делятся конспектами, обсуждают преподавателей и снимают напряжение после пар.",
            iconKey = "cafe",
            unlockHint = "Доступно с 1-го дня",
            npcIds = listOf("marina_starosta", "artyom_classmate"),
            actions = listOf(
                LocationAction("act_cafe_social", "Пообщаться с одногруппниками (350 ₽)", "+Самочувствие, +Связи, восстановление энергии", 0, true, LocationActionType.SOCIALIZE_CAFE)
            )
        ),
        WorldLocation(
            id = "law_firm_guest",
            name = "Юридическая фирма «Аспект»",
            subtitle = "День открытых дверей и знакомство с практикой",
            description = "Современный офис гражданско-правовой практики в центре города. Возможность увидеть работу юристов бизнеса и получить первую рекомендацию.",
            iconKey = "firm",
            unlockHint = "Открывается при Репутации ≥ 18 или Практике ≥ 15",
            npcIds = listOf("ksenia_mentor", "doc_volkov"),
            actions = listOf(
                LocationAction("act_firm_visit", "Посетить разбор бизнес-кейса", "+Практика, +Переговоры, +Связи, +Репутация", 18, true, LocationActionType.GUEST_FIRM_VISIT)
            )
        )
    )

    val npcs: List<NpcCharacter> = listOf(
        NpcCharacter(
            id = "prof_sokolov",
            name = "Проф. Аркадий Львович Соколов",
            role = "Кафедра ТГП • Доктор юр. наук",
            locationId = "university",
            trait = "Ценит точность формулировок и логику",
            greeting = "«Право — не набор лозунгов, коллега. Это точная архитектура норм. С каким вопросом вы подошли?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_sokolov_1",
                    prompt = "Профессор спрашивает: «Как вы считаете, зачем первокурснику учить сухую теорию, если можно сразу открыть Гражданский кодекс?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "sok_opt_1",
                            label = "«Кодексы меняются каждый год, а ТГП даёт метод толкования любых норм и коллизий».",
                            response = "«Точный и зрелый ответ! Юрист без теории — всего лишь читатель текста, который теряется при первой коллизии. Запомню вас на семинаре».",
                            relationDelta = 12,
                            statDelta = StatDelta(logic = 3, legalKnowledge = 2, reputation = 4, connections = 3),
                            chronicleNote = "Впечатлил(а) профессора Соколова пониманием роли ТГП."
                        ),
                        NpcDialogueChoice(
                            id = "sok_opt_2",
                            label = "«Честно говоря, я пока хочу быстрее перейти к практике и реальным судам».",
                            response = "«Прямота похвальна, но без фундамента строение рухнет при первом возражении оппонента. Начните с разбора структуры нормы».",
                            relationDelta = 4,
                            statDelta = StatDelta(ethics = 2, practicalExp = 1),
                            chronicleNote = "Честно обсудил(а) баланс теории и практики с проф. Соколовым."
                        )
                    )
                )
            )
        ),
        NpcCharacter(
            id = "doc_morozova",
            name = "Доц. Елена Викторовна Морозова",
            role = "Кафедра гражданского и римского права",
            locationId = "university",
            trait = "Увлечена римской классикой и ясностью речи",
            greeting = "«Salve! Римские юристы решили большинство гражданских споров ещё две тысячи лет назад. Обсудим казус?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_morozova_1",
                    prompt = "Доцент Морозова улыбается: «Если человек нашёл на улице чужое кольцо и честно думает, что оно ничьё — становится ли он сразу собственником?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "mor_opt_1",
                            label = "«Нет: находку нужно заявить, а собственность по давности (usucapio) требует длительного владения — и по ст. 227 ГК РФ действуют строгие правила о находке».",
                            requiredStatLabel = "Юр. знания ≥ 14",
                            minStatCheck = { it.legalKnowledge >= 14 },
                            response = "«Блестяще! Вы связали римское usucapio с действующей ст. 227 ГК РФ. Приглашаю вас выступить с докладом на кружке цивилистики!»",
                            relationDelta = 15,
                            statDelta = StatDelta(legalKnowledge = 4, analytics = 3, reputation = 5, connections = 4),
                            chronicleNote = "Получил(а) высокую оценку от доц. Морозовой за связь римского права и ГК РФ."
                        ),
                        NpcDialogueChoice(
                            id = "mor_opt_2",
                            label = "«Нет, вещь остаётся чужой, нужно попытаться вернуть её собственнику».",
                            response = "«Верное правовое чутьё! Обязательно посмотрите ст. 227–228 ГК РФ и римские правила о добросовестном владении».",
                            relationDelta = 8,
                            statDelta = StatDelta(legalKnowledge = 2, ethics = 2),
                            chronicleNote = "Разобрал(а) правовой статус находки с доц. Морозовой."
                        )
                    )
                )
            )
        ),
        NpcCharacter(
            id = "doc_volkov",
            name = "Доц. Дмитрий Сергеевич Волков",
            role = "Адвокат, преподаватель риторики и этики",
            locationId = "moot_court",
            trait = "Практик, сторонник профессиональной чести",
            greeting = "«В зале суда выигрывает не самый громкий голос, а самая стройная позиция. Готовы к разбору?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_volkov_1",
                    prompt = "Волков спрашивает: «Что важнее для юриста в переговорах — задавить оппонента или услышать интерес обеих сторон?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "vol_opt_1",
                            label = "«Услышать интересы и подкрепить свою позицию твёрдыми нормами права — так достигаются устойчивые мировые соглашения».",
                            response = "«Золотые слова. Именно так работают сильные адвокаты и корпоративные юристы. Жду вас в клубе учебных прений».",
                            relationDelta = 14,
                            statDelta = StatDelta(negotiation = 4, eloquence = 3, ethics = 3, connections = 4),
                            chronicleNote = "Обсудил(а) культуру переговоров с адвокатом Д.С. Волковым."
                        ),
                        NpcDialogueChoice(
                            id = "vol_opt_2",
                            label = "«Главное — запугать оппонента судом и добиться капитуляции».",
                            response = "«Блеф рассыпается при встрече с опытным коллегой и портит репутацию на годы. Учитесь убеждать фактами, а не давлением».",
                            relationDelta = -3,
                            statDelta = StatDelta(eloquence = 1, ethics = -3),
                            chronicleNote = "Получил(а) строгий урок профессиональной сдержанности от доц. Волкова."
                        )
                    )
                )
            )
        ),
        NpcCharacter(
            id = "marina_starosta",
            name = "Марина Ковалёва",
            role = "Староста группы 101-Ю",
            locationId = "library",
            trait = "Организованная, надёжная, ведёт идеальные конспекты",
            greeting = "«Привет! У нас скоро семинар по римскому праву и дебаты в зале суда. Хочешь подготовиться вместе?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_marina_1",
                    prompt = "Марина предлагает: «Я собрала таблицу отличий виндикационного и негаторного исков. Давай сверим конспекты и проверим друг друга?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "mar_opt_1",
                            label = "«Отличная идея! Разберём вместе и дополним примерами из ГК РФ».",
                            response = "«Здорово! С тобой действительно приятно учиться — вдвоём мы гораздо быстрее разбираем сложные статьи».",
                            relationDelta = 12,
                            statDelta = StatDelta(legalKnowledge = 3, literacy = 3, connections = 4, wellbeing = 4),
                            chronicleNote = "Провел(а) совместную подготовку в библиотеке со старостой Мариной."
                        ),
                        NpcDialogueChoice(
                            id = "mar_opt_2",
                            label = "«Просто скинь мне готовые шпаргалки, мне некогда разбираться».",
                            response = "«Обидно... Я думала, мы готовимся всерьёз. На экзамене шпаргалка не спасёт, когда Соколов задаст уточняющий вопрос».",
                            relationDelta = -6,
                            statDelta = StatDelta(ethics = -3, reputation = -2),
                            chronicleNote = "Попросил(а) готовые шпаргалки у Марины, испортив впечатление."
                        )
                    )
                )
            )
        ),
        NpcCharacter(
            id = "artyom_classmate",
            name = "Артём Громов",
            role = "Одногруппник • Любитель лёгких путей",
            locationId = "campus_cafe",
            trait = "Общительный, прагматичный, склонен к риску",
            greeting = "«Эй, коллега! Зачем сидеть над учебником три часа, когда можно всё решить хитрее? Берёшь кофе?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_artyom_1",
                    prompt = "Артём понижает голос: «Слушай, у старшекурсников есть готовые доклады по ТГП. Можно просто поменять титульник и сдать. Ты в деле?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "art_opt_1",
                            label = "«Нет, я напишу сам(а) — и тебе советую, Соколов моментально ловит чужие тексты на первом вопросе».",
                            response = "«Ладно-ладно, правильный ты наш! Но, пожалуй, ты прав — пересдавать ему неохота. Поможешь набросать план?»",
                            relationDelta = 6,
                            statDelta = StatDelta(ethics = 5, reputation = 3, logic = 2),
                            chronicleNote = "Отказался(ась) от плагиата и отговорил(а) одногруппника Артёма."
                        ),
                        NpcDialogueChoice(
                            id = "art_opt_2",
                            label = "«Звучит удобно, скидывай — сэкономлю вечер».",
                            response = "«Вот это деловой подход! Держи файл... только аккуратнее, если спросят источники».",
                            relationDelta = 8,
                            statDelta = StatDelta(ethics = -10, energy = 10, reputation = -4),
                            chronicleNote = "Взял(а) чужой доклад ради экономии времени (риск для этики и репутации)."
                        )
                    )
                )
            )
        ),
        NpcCharacter(
            id = "ksenia_mentor",
            name = "Ксения Орлова",
            role = "Куратор Юридической клиники • Практикующий юрист",
            locationId = "legal_clinic",
            trait = "Внимательная наставница, требует опоры на закон",
            greeting = "«Рада видеть в клинике! Здесь за каждой папкой — живой человек и его проблема. Готов(а) к практике?»",
            dialogues = listOf(
                NpcDialogue(
                    id = "dlg_ksenia_1",
                    prompt = "Ксения спрашивает: «Клиент приходит на эмоциях и рассказывает полчаса про обиды, но путает даты. Что юрист делает в первую очередь?»",
                    options = listOf(
                        NpcDialogueChoice(
                            id = "kse_opt_1",
                            label = "«Спокойно выслушать, проявить уважение, а затем задать точные вопросы и проверить все документы и сроки».",
                            response = "«Абсолютно верно! Эмпатия без опоры на факты не поможет, а сухость оттолкнёт доверителя. Ты готов(а) вести дела в клинике».",
                            relationDelta = 14,
                            statDelta = StatDelta(practicalExp = 4, analytics = 3, negotiation = 3, connections = 4),
                            chronicleNote = "Получил(а) одобрение куратора Ксении Орловой в юридической клинике."
                        ),
                        NpcDialogueChoice(
                            id = "kse_opt_2",
                            label = "«Сразу пообещать выиграть дело и попросить подписать доверенность».",
                            response = "«Опасная ошибка! Не изучив документы и сроки исковой давности, нельзя оценивать перспективы. Разбери сначала базовые правила приёма».",
                            relationDelta = -2,
                            statDelta = StatDelta(ethics = -3, practicalExp = 1),
                            chronicleNote = "Получил(а) замечание куратора клиники за поспешные выводы."
                        )
                    )
                )
            )
        )
    )

    // 12 содержательных игровых событий (ТЗ требует >= 10)
    val events: List<GameEvent> = listOf(
        GameEvent(
            id = "ev_first_day_orientation",
            title = "Посвящение в первокурсники",
            locationTag = "Актовый зал",
            description = "Декан факультета приветствует первый курс и напоминает: «Через несколько лет от вашей грамотности и честности будут зависеть судьбы людей и компаний». После речи старшие студенты зовут на экскурсию в Юридическую клинику или на неформальную встречу потока.",
            choices = listOf(
                EventChoice(
                    id = "ev1_c1",
                    title = "Пойти на ознакомительный визит в Юридическую клинику",
                    subtitle = "Открывает доступ в клинику и даёт первое понимание практики",
                    outcomeText = "Куратор Ксения Орлова показала реальные архивные дела и пригласила на стажировку после первых лекций.",
                    statDelta = StatDelta(practicalExp = 4, legalKnowledge = 2, connections = 3, energy = -8),
                    relationNpcId = "ksenia_mentor",
                    relationDelta = 8,
                    unlocksLocationId = "legal_clinic"
                ),
                EventChoice(
                    id = "ev1_c2",
                    title = "Познакомиться с одногруппниками на встрече потока",
                    subtitle = "+Связи, +Самочувствие, поддержка группы",
                    outcomeText = "Вы быстро нашли общий язык с Мариной и Артёмом и добавились в учебный чат группы.",
                    statDelta = StatDelta(connections = 6, wellbeing = 8, eloquence = 2, energy = -5),
                    relationNpcId = "marina_starosta",
                    relationDelta = 8
                )
            )
        ),
        GameEvent(
            id = "ev_dorm_neighbor_order",
            title = "Сосед по общежитию и бракованный ноутбук",
            locationTag = "Общежитие",
            description = "Сосед по этажу стучится вечером: он заказал ноутбук в интернет-магазине, но передумал через 4 дня — ноутбук полностью исправен, плёнка на месте, а продавец отказывает в возврате, ссылаясь на перечень технически сложных товаров.",
            choices = listOf(
                EventChoice(
                    id = "ev2_c1",
                    title = "Сослаться на ст. 26.1 ЗоЗПП (дистанционная продажа — возврат 7 дней!)",
                    subtitle = "Верный юридический совет • +Знания, +Репутация",
                    outcomeText = "Вы блестяще вспомнили особенность дистанционной торговли: по п. 4 ст. 26.1 ЗоЗПП покупатель вправе отказаться от ЛЮБОГО товара (даже технически сложного!) в течение 7 дней после получения при сохранении товарного вида. Сосед благодарен и угощает вас ужином!",
                    statDelta = StatDelta(legalKnowledge = 5, practicalExp = 4, reputation = 5, wellbeing = 5)
                ),
                EventChoice(
                    id = "ev2_c2",
                    title = "Сказать, что сложную электронику вернуть вообще нельзя",
                    subtitle = "Распространённое заблуждение • Разбор ошибки",
                    outcomeText = "Позже в библиотеке вы выяснили, что перепутали обычную розницу (ст. 25) с дистанционной продажей (ст. 26.1 ЗоЗПП). Зато запомнили это отличие навсегда!",
                    statDelta = StatDelta(legalKnowledge = 2, analytics = 1)
                )
            )
        ),
        GameEvent(
            id = "ev_sokolov_colloquium",
            title = "Неожиданный экспресс-коллоквиум",
            locationTag = "Аудитория 304",
            description = "В середине недели профессор Соколов объявляет внезапный устный опрос по признакам правового государства. У вас есть 10 минут на перерыве.",
            choices = listOf(
                EventChoice(
                    id = "ev3_c1",
                    title = "Систематизировать три ключевых признака: верховенство права, разделение властей, гарантия прав личности",
                    subtitle = "Проверка логики и спокойствия",
                    outcomeText = "Ваш структурированный ответ без лишней воды впечатлил всю аудиторию — профессор поставил плюс в журнал допуска.",
                    statDelta = StatDelta(legalKnowledge = 4, logic = 4, eloquence = 3, reputation = 5, energy = -10),
                    relationNpcId = "prof_sokolov",
                    relationDelta = 10
                ),
                EventChoice(
                    id = "ev3_c2",
                    title = "Попытаться спрятаться на последней парте и не тянуть руку",
                    subtitle = "Сохраняет силы, но без прогресса",
                    outcomeText = "Вас не вызвали, но чувство упущенной возможности осталось.",
                    statDelta = StatDelta(wellbeing = -3, reputation = -2)
                )
            )
        ),
        GameEvent(
            id = "ev_ethical_essay_offer",
            title = "Соблазн «быстрого зачёта»",
            locationTag = "Студенческая кофейня",
            description = "В чате потока всплывает объявление о продаже «уникальных курсовых и эссе под ключ за 2 500 ₽». На этой неделе у вас мало сил и много заданий.",
            choices = listOf(
                EventChoice(
                    id = "ev4_c1",
                    title = "Отказаться и написать работу самостоятельно по первоисточникам",
                    subtitle = "+Этика, +Грамотность, +Знания (-энергия)",
                    outcomeText = "Вы потратили вечер на разбор реальной судебной практики, но теперь свободно ориентируетесь в теме и чисты перед собой.",
                    statDelta = StatDelta(ethics = 6, literacy = 5, legalKnowledge = 4, energy = -14)
                ),
                EventChoice(
                    id = "ev4_c2",
                    title = "Купить готовый текст за 2 500 ₽",
                    subtitle = "Экономит энергию, но серьёзный удар по этике и знаниям",
                    outcomeText = "Текст оказался с устаревшими ссылками на отменённые редакции законов. Вы получили лишь формальную отметку и тревожный опыт.",
                    statDelta = StatDelta(money = -2500, ethics = -12, reputation = -5, energy = 8)
                )
            )
        ),
        GameEvent(
            id = "ev_guest_notary_lecture",
            title = "Гостевая лекция: один день нотариуса",
            locationTag = "Конференц-зал",
            description = "На факультет приехала действующий нотариус Москвы. Она рассказывает о бесспорной юрисдикции, удостоверении сделок с долями, наследственных делах и строгих требованиях ст. 2 Основ о нотариате.",
            choices = listOf(
                EventChoice(
                    id = "ev5_c1",
                    title = "Задать вопрос о цифровых сделках и ответственности нотариуса",
                    subtitle = "+Знания, +Связи, знакомство с профессией нотариуса",
                    outcomeText = "Нотариус подробно объяснила, что нотариус несёт полную имущественную ответственность за ошибки и обязательно страхует деятельность. Вы узнали, чем нотариат отличается от адвокатуры.",
                    statDelta = StatDelta(legalKnowledge = 4, connections = 5, eloquence = 3, energy = -10)
                ),
                EventChoice(
                    id = "ev5_c2",
                    title = "Просто записать требования к профессии в блокнот",
                    subtitle = "Спокойное участие • +Грамотность",
                    outcomeText = "Вы зафиксировали карьерные ориентиры: высшее юр. образование, стажировка от 1 года, возраст от 25 лет и квалификационный экзамен.",
                    statDelta = StatDelta(literacy = 3, legalKnowledge = 2, energy = -6)
                )
            )
        ),
        GameEvent(
            id = "ev_part_time_legal_gig",
            title = "Подработка: систематизация архива договоров",
            locationTag = "Юридическая фирма «Аспект»",
            description = "Старшекурсник передал разовую подработку на вечер — помочь младшему юристу систематизировать реестр договоров поставки и проверить даты действия доверенностей. Оплата — 3 500 ₽.",
            choices = listOf(
                EventChoice(
                    id = "ev6_c1",
                    title = "Взять подработку и внимательно проверить все сроки",
                    subtitle = "+3 500 ₽, +Практика, +Аналитика (-18 энергии)",
                    outcomeText = "Вы нашли две просроченные доверенности! Старший юрист поблагодарил вас, заплатил 3 500 ₽ и пригласил на день открытых дверей фирмы «Аспект».",
                    statDelta = StatDelta(money = 3500, practicalExp = 5, analytics = 4, reputation = 4, energy = -18),
                    unlocksLocationId = "law_firm_guest"
                ),
                EventChoice(
                    id = "ev6_c2",
                    title = "Вежливо отказаться, чтобы сберечь силы для учёбы",
                    subtitle = "Сохраняет баланс и самочувствие",
                    outcomeText = "Вы сохранили энергию для ключевых занятий и избежали переутомления.",
                    statDelta = StatDelta(wellbeing = 6, energy = 5)
                )
            )
        ),
        GameEvent(
            id = "ev_moot_club_tryout",
            title = "Отбор в команду студенческих дебатов",
            locationTag = "Учебный зал суда",
            description = "Клуб судебной риторики проводит открытый раунд: нужно за 3 минуты защитить тезис «Досудебное урегулирование эффективнее судебной тяжбы в потребительских спорах».",
            choices = listOf(
                EventChoice(
                    id = "ev7_c1",
                    title = "Выступить с опорой на сроки (10 дней по ст. 22 ЗоЗПП) и судебные издержки",
                    subtitle = "+Красноречие, +Переговоры, +Репутация",
                    outcomeText = "Жюри отметило конкретику и точность ссылок! Вас зачислили в резерв сборной факультета.",
                    statDelta = StatDelta(eloquence = 6, negotiation = 4, reputation = 6, connections = 4, energy = -14),
                    relationNpcId = "doc_volkov",
                    relationDelta = 10
                ),
                EventChoice(
                    id = "ev7_c2",
                    title = "Понаблюдать из зала и разобрать ошибки выступающих",
                    subtitle = "+Аналитика, меньшая трата сил",
                    outcomeText = "Вы заметили, как часто новички путают эмоции с аргументами, и сделали полезные пометки.",
                    statDelta = StatDelta(analytics = 4, logic = 2, energy = -6)
                )
            )
        ),
        GameEvent(
            id = "ev_burnout_warning",
            title = "Ночь перед семинаром: зубрёжка или сон?",
            locationTag = "Общежитие / Дом",
            description = "На часах полночь. Перед вами раскрытые Дигесты Юстиниана и горячий чай. Голова уже гудит от латинских терминов, а завтра важный день.",
            choices = listOf(
                EventChoice(
                    id = "ev8_c1",
                    title = "Закрыть учебник и выспаться 8 часов",
                    subtitle = "Здоровый баланс • +Энергия, +Самочувствие",
                    outcomeText = "Утром голова ясная: вы повторили главные тезисы за 20 минут и усвоили их намного лучше, чем в полусне.",
                    statDelta = StatDelta(energy = 24, wellbeing = 14, logic = 2)
                ),
                EventChoice(
                    id = "ev8_c2",
                    title = "Учить всю ночь на кофе",
                    subtitle = "+Знания, но сильный удар по самочувствию",
                    outcomeText = "Вы выучили пару латинских формул, но утром чувствуете разбитость и рассеянность.",
                    statDelta = StatDelta(legalKnowledge = 3, energy = -22, wellbeing = -16)
                )
            )
        ),
        GameEvent(
            id = "ev_rare_commentary",
            title = "Забытые пометки на полях кодекса",
            locationTag = "Научная библиотека",
            description = "В читальном зале вам достался экземпляр Комментария к ГК РФ с аккуратными карандашными схемами сделок, оставленными бывшим отличником факультета.",
            choices = listOf(
                EventChoice(
                    id = "ev9_c1",
                    title = "Разобрать логику схем и перенести в свои конспекты",
                    subtitle = "+Аналитика, +Грамотность, +Знания",
                    outcomeText = "Схема разграничения оспоримых и ничтожных сделок (ст. 166 ГК РФ) мгновенно расставила всё по местам!",
                    statDelta = StatDelta(legalKnowledge = 4, analytics = 4, literacy = 3, energy = -8)
                ),
                EventChoice(
                    id = "ev9_c2",
                    title = "Аккуратно вернуть книгу библиотекарю и поблагодарить за редкое издание",
                    subtitle = "+Репутация, +Этика",
                    outcomeText = "Библиотекарь запомнила вашу аккуратность и пообещала бронировать для вас свежие сборники Пленума ВС РФ.",
                    statDelta = StatDelta(reputation = 4, ethics = 3, connections = 3)
                )
            )
        ),
        GameEvent(
            id = "ev_pro_bono_elderly",
            title = "Просьба о помощи без гонорара",
            locationTag = "Юридическая клиника",
            description = "В конце рабочего дня в клинику зашёл пожилой ветеран труда с путанным письмом от управляющей компании о перерасчёте ЖКХ. Официальный приём уже закрыт, а за углом ждёт оплачиваемая подработка.",
            choices = listOf(
                EventChoice(
                    id = "ev10_c1",
                    title = "Остаться на 40 минут и бесплатно помочь составить запрос в УК",
                    subtitle = "+Этика, +Репутация, +Практика (Pro Bono)",
                    outcomeText = "Вы спокойно разобрали платёжки и составили грамотное заявление на перерасчёт. В глазах человека — искренняя благодарность. Вот зачем существует наша профессия.",
                    statDelta = StatDelta(ethics = 9, reputation = 7, practicalExp = 4, wellbeing = 6, energy = -12),
                    relationNpcId = "ksenia_mentor",
                    relationDelta = 10
                ),
                EventChoice(
                    id = "ev10_c2",
                    title = "Вежливо записать на следующий приём и пойти на подработку (+2 000 ₽)",
                    subtitle = "Соблюдение границ и доход",
                    outcomeText = "Вы корректно объяснили график клиники, записали пенсионера на завтра и заработали на текущие расходы.",
                    statDelta = StatDelta(money = 2000, negotiation = 2, energy = -10)
                )
            )
        ),
        GameEvent(
            id = "ev_olympiad_invite",
            title = "Студенческая олимпиада по основам права",
            locationTag = "Главный корпус",
            description = "Кафедра формирует список участников межвузовской олимпиады среди первокурсников. Задания сложные, но диплом призера даёт повышенную стипендию и строчку в портфолио.",
            choices = listOf(
                EventChoice(
                    id = "ev11_c1",
                    title = "Участвовать и выложиться на полную",
                    subtitle = "+Знания, +Репутация, премия +4 000 ₽ при хорошем уровне",
                    outcomeText = "Вы блестяще справились с задачей на иерархию актов и римскую виндикацию! Призовое место и единовременная премия 4 000 ₽.",
                    statDelta = StatDelta(legalKnowledge = 6, logic = 4, reputation = 8, money = 4000, energy = -18),
                    relationNpcId = "prof_sokolov",
                    relationDelta = 10
                ),
                EventChoice(
                    id = "ev11_c2",
                    title = "Пропустить в этом семестре и сосредоточиться на зачётах",
                    subtitle = "Стабильный темп без перегрузки",
                    outcomeText = "Вы сохранили ровный ритм подготовки к первой сессии.",
                    statDelta = StatDelta(wellbeing = 5, energy = 6)
                )
            )
        ),
        GameEvent(
            id = "ev_judge_open_talk",
            title = "Встреча с федеральным судьёй в отставке",
            locationTag = "Учебный зал суда",
            description = "Судья с 20-летним стажем рассказывает о реальной нагрузке в районных судах, независимости правосудия (ст. 120 Конституции РФ) и о том, почему судье нужны стальной характер и безупречная репутация.",
            choices = listOf(
                EventChoice(
                    id = "ev12_c1",
                    title = "Спросить, какие ошибки начинающих юристов чаще всего раздражают суд",
                    subtitle = "+Аналитика, +Красноречие, +Практика",
                    outcomeText = "Судья ответил без паузы: «Вода вместо фактов, ссылки на утратившие силу статьи и неуважение к процессуальным срокам. Будьте кратки и точны — и суд всегда вас услышит».",
                    statDelta = StatDelta(analytics = 4, eloquence = 4, practicalExp = 3, ethics = 4, energy = -8)
                ),
                EventChoice(
                    id = "ev12_c2",
                    title = "Законспектировать требования Закона «О статусе судей в РФ»",
                    subtitle = "+Знания, понимание карьерной траектории",
                    outcomeText = "Вы зафиксировали критерии ст. 4 Закона № 3132-1: гражданство РФ, высшее юр. образование, возраст от 25 лет, стаж не менее 5 лет и квалификационный экзамен.",
                    statDelta = StatDelta(legalKnowledge = 4, literacy = 3, energy = -6)
                )
            )
        )
    )

    // Интерактивное дерево карьеры (Глава 1 + все 7 ветвей из ТЗ с реальными требованиями РФ)
    val careerNodes: List<CareerPathNode> = listOf(
        CareerPathNode(
            id = "student_year_1",
            title = "Студент 1 курса юрфака",
            stage = "Глава 1 • Текущий этап",
            isPlayableInMvp = true,
            parentId = null,
            branchTag = "Фундамент",
            description = "Начало пути: освоение теории государства и права, римских истоков цивилистики и культуры юридической речи.",
            legalRequirementsRf = "Обучение по программе бакалавриата / специалитета «Юриспруденция» (ФГОС ВО).",
            lawBasis = "ФЗ «Об образовании в РФ» № 273-ФЗ",
            requiredKnowledge = 10,
            requiredPractical = 0,
            requiredReputation = 0,
            requiredEthics = 40,
            keyActivities = listOf("Лекции и семинары", "Освоение базовых терминов", "Первая зачётная сессия")
        ),
        CareerPathNode(
            id = "clinic_intern",
            title = "Стажёр Юридической клиники",
            stage = "Глава 1 • Доступно к открытию",
            isPlayableInMvp = true,
            parentId = "student_year_1",
            branchTag = "Практика",
            description = "Первые живые обращения граждан под контролем куратора: интервью, анализ документов, составление претензий.",
            legalRequirementsRf = "Успешное освоение базовых дисциплин и допуск куратора клиники.",
            lawBasis = "ФЗ «О бесплатной юридической помощи в РФ» № 324-ФЗ, ст. 23",
            requiredKnowledge = 18,
            requiredPractical = 10,
            requiredReputation = 12,
            requiredEthics = 55,
            keyActivities = listOf("Приём граждан", "Правовая квалификация", "Досудебные претензии")
        ),
        CareerPathNode(
            id = "session_honors",
            title = "Отличник сессии и портфолио",
            stage = "Глава 1 • Итог первой главы",
            isPlayableInMvp = true,
            parentId = "clinic_intern",
            branchTag = "Завершение Главы 1",
            description = "Успешная сдача всех 3 дисциплин 1 семестра, решение не менее 2 дел в клинике и формирование первого юридического портфолио.",
            legalRequirementsRf = "Закрытая сессия без академических задолженностей и подтверждённая практика.",
            lawBasis = "Учебный план 1 семестра",
            requiredKnowledge = 30,
            requiredPractical = 20,
            requiredReputation = 22,
            requiredEthics = 60,
            keyActivities = listOf("Сдача ТГП, Римского права и Риторики", "Успешные дела в клинике", "Выбор профиля специализации")
        ),
        // 7 профессиональных ветвей (Дорожная карта — честно отмечены как следующие главы!)
        CareerPathNode(
            id = "branch_advocacy",
            title = "Адвокатура",
            stage = "Дорожная карта • Главы 2–4",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "Адвокат",
            description = "Независимая защита прав доверителей, судебное представительство, адвокатские запросы и строжайшая адвокатская тайна.",
            legalRequirementsRf = "Высшее юр. образование + стаж по специальности ≥ 2 лет (или стажировка 1–2 года) + квалификационный экзамен в адвокатской палате.",
            lawBasis = "ст. 9 ФЗ № 63-ФЗ «Об адвокатской деятельности и адвокатуре в РФ»",
            requiredKnowledge = 70,
            requiredPractical = 65,
            requiredReputation = 60,
            requiredEthics = 75,
            keyActivities = listOf("Судебные прения", "Адвокатская тайна", "Защита граждан и бизнеса")
        ),
        CareerPathNode(
            id = "branch_notary",
            title = "Нотариат",
            stage = "Дорожная карта • Главы 2–4",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "Нотариус",
            description = "Бесспорная юрисдикция: удостоверение сложных сделок, ведение наследственных дел, доверенности и обеспечение доказательств.",
            legalRequirementsRf = "Гражданство РФ, высшее юр. образование, возраст 25–75 лет, стаж юриста ≥ 5 лет, стажировка ≥ 1 года, квалификационный экзамен и конкурс.",
            lawBasis = "ст. 2 Основ законодательства РФ о нотариате № 4462-1",
            requiredKnowledge = 75,
            requiredPractical = 60,
            requiredReputation = 70,
            requiredEthics = 85,
            keyActivities = listOf("Оформление наследства", "Удостоверение сделок", "Проверка чистоты документов")
        ),
        CareerPathNode(
            id = "branch_judiciary",
            title = "Судебная деятельность",
            stage = "Дорожная карта • Главы 3–5",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "Судья",
            description = "Осуществление правосудия: оценка доказательств, проведение судебных заседаний и вынесение законных, мотивированных решений.",
            legalRequirementsRf = "Гражданство РФ, высшее юр. образование (магистратура/специалитет), возраст ≥ 25 лет, юр. стаж ≥ 5 лет, квалификационный экзамен, рекомендация ККС.",
            lawBasis = "ст. 4 Закона РФ № 3132-1 «О статусе судей в РФ»",
            requiredKnowledge = 85,
            requiredPractical = 70,
            requiredReputation = 80,
            requiredEthics = 90,
            keyActivities = listOf("Ведение заседаний", "Оценка доказательств", "Мотивированные решения")
        ),
        CareerPathNode(
            id = "branch_corporate",
            title = "Корпоративная юриспруденция",
            stage = "Дорожная карта • Главы 2–4",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "In-house юрист",
            description = "Юридическое сопровождение бизнеса: договорная работа, корпоративные споры, комплаенс, переговоры и защита активов.",
            legalRequirementsRf = "Высшее юр. образование, специализация в гражданском, предпринимательском и корпоративном праве.",
            lawBasis = "ГК РФ, ФЗ об ООО № 14-ФЗ, ФЗ об АО № 208-ФЗ",
            requiredKnowledge = 65,
            requiredPractical = 60,
            requiredReputation = 55,
            requiredEthics = 65,
            keyActivities = listOf("Экспертиза контрактов", "Корпоративные сделки", "Оценка правовых рисков")
        ),
        CareerPathNode(
            id = "branch_private_practice",
            title = "Частная юридическая практика",
            stage = "Дорожная карта • Главы 2–4",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "Частный юрист",
            description = "Самостоятельное ведение гражданских и арбитражных дел, консультирование граждан, развитие личного бренда и репутации.",
            legalRequirementsRf = "Высшее юр. образование (обязательно для представительства в судах выше районного — ст. 49 ГПК РФ, ст. 59 АПК РФ).",
            lawBasis = "ст. 49 ГПК РФ, ст. 59 АПК РФ",
            requiredKnowledge = 60,
            requiredPractical = 60,
            requiredReputation = 55,
            requiredEthics = 65,
            keyActivities = listOf("Консультации клиентов", "Судебное представительство", "Личная репутация")
        ),
        CareerPathNode(
            id = "branch_law_firm",
            title = "Собственная юридическая фирма",
            stage = "Дорожная карта • Главы 4–5",
            isPlayableInMvp = false,
            parentId = "branch_private_practice",
            branchTag = "Управляющий партнёр",
            description = "Управление командой юристов, развитие практик, финансовое планирование и ведение комплексных резонансных дел.",
            legalRequirementsRf = "Опыт судебной и договорной работы, регистрация юрлица / партнёрства, управленческие компетенции.",
            lawBasis = "ГК РФ, налоговое и корпоративное право РФ",
            requiredKnowledge = 75,
            requiredPractical = 80,
            requiredReputation = 80,
            requiredEthics = 75,
            keyActivities = listOf("Подбор команды", "Финансовая стратегия", "Сложные многоэпизодные споры")
        ),
        CareerPathNode(
            id = "branch_academia",
            title = "Наука и преподавание",
            stage = "Дорожная карта • Главы 3–5",
            isPlayableInMvp = false,
            parentId = "session_honors",
            branchTag = "Учёный-правовед",
            description = "Исследования, научные публикации, аспирантура, преподавание в вузе и влияние на развитие правовой доктрины.",
            legalRequirementsRf = "Магистратура/специалитет, обучение в аспирантуре, защита диссертации на степень кандидата юридических наук.",
            lawBasis = "ФЗ «О науке и государственной научно-технической политике» № 127-ФЗ",
            requiredKnowledge = 85,
            requiredPractical = 45,
            requiredReputation = 75,
            requiredEthics = 80,
            keyActivities = listOf("Научные публикации", "Преподавание", "Конференции и доктрина")
        )
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_step", "Студенческий билет", "Начать обучение на первом курсе юридического факультета", "school"),
        AchievementDef("ach_first_lecture", "Конспект открыт", "Пройти первое учебное занятие с проверкой понимания", "book"),
        AchievementDef("ach_clinic_debut", "Первое дело в клинике", "Довести до разбора многоэтапное юридическое дело", "gavel"),
        AchievementDef("ach_peacemaker", "Искусство компромисса", "Урегулировать спор мирно или в досудебном порядке", "handshake"),
        AchievementDef("ach_ethics_guardian", "Честь мундира", "Поднять профессиональную этику до 80 и выше", "shield"),
        AchievementDef("ach_glossary_5", "Язык закона", "Освоить не менее 5 юридических терминов в глоссарии", "glossary"),
        AchievementDef("ach_session_master", "Сессия закрыта!", "Сдать зачёты и экзамены по всем трём дисциплинам 1 семестра", "trophy"),
        AchievementDef("ach_all_cases", "Практик клиники", "Разобрать все 4 дела юридической клиники Главы 1", "star")
    )
}
