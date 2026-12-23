(() => {
  const PALETTES = {
    terracotta: { ru: 'Терракота', en: 'Terracotta', lightMeta: '#B34E00', darkMeta: '#19120E' },
    sky: { ru: 'Небо', en: 'Sky', lightMeta: '#00639B', darkMeta: '#101418' },
    sage: { ru: 'Шалфей', en: 'Sage', lightMeta: '#2E6B3D', darkMeta: '#101510' },
    berry: { ru: 'Ягода', en: 'Berry', lightMeta: '#9A3864', darkMeta: '#191114' },
  };
  const PALETTE_ORDER = ['terracotta', 'sky', 'sage', 'berry'];

  const SHOTS = [
    {
      light: 'assets/screenshots/screen-schedule-light.webp',
      dark: 'assets/screenshots/screen-schedule-dark.webp',
      titleKey: 'shots.s0Title',
      descKey: 'shots.s0Desc',
    },
    {
      light: 'assets/screenshots/screen-homeworks-light.webp',
      dark: 'assets/screenshots/screen-homeworks-dark.webp',
      titleKey: 'shots.s1Title',
      descKey: 'shots.s1Desc',
    },
    {
      light: 'assets/screenshots/screen-marks-light.webp',
      dark: 'assets/screenshots/screen-marks-dark.webp',
      titleKey: 'shots.s2Title',
      descKey: 'shots.s2Desc',
    },
    {
      light: 'assets/screenshots/screen-settings-light.webp',
      dark: 'assets/screenshots/screen-settings-dark.webp',
      titleKey: 'shots.s3Title',
      descKey: 'shots.s3Desc',
    },
  ];

  const DEMO_DAYS = [
    {
      chipRu: 'пн 21', chipEn: 'Mon 21',
      labelRu: 'понедельник, 21 декабря', labelEn: 'Monday, December 21',
      subRu: '', subEn: '',
      lessons: [
        { start: '08:00', end: '08:40', subjRu: 'Разговоры о важном', subjEn: 'Homeroom', roomRu: 'Кабинет 104', roomEn: 'Room 104' },
        { start: '08:50', end: '09:30', subjRu: 'Русский язык', subjEn: 'Russian Language', roomRu: 'Кабинет 212', roomEn: 'Room 212', mark: { v: 5, w: 1 } },
        { start: '09:45', end: '10:25', subjRu: 'Алгебра и НМА', subjEn: 'Algebra', roomRu: 'Кабинет 305', roomEn: 'Room 305' },
        { start: '10:40', end: '11:20', subjRu: 'Информатика', subjEn: 'Computer Science', roomRu: 'Кабинет 401', roomEn: 'Room 401' },
      ],
    },
    {
      chipRu: 'вт 22', chipEn: 'Tue 22',
      labelRu: 'вторник, 22 декабря', labelEn: 'Tuesday, December 22',
      subRu: '', subEn: '',
      lessons: [
        { start: '08:00', end: '08:40', subjRu: 'История', subjEn: 'History', roomRu: 'Кабинет 218', roomEn: 'Room 218' },
        { start: '08:50', end: '09:30', subjRu: 'Литература', subjEn: 'Literature', roomRu: 'Кабинет 212', roomEn: 'Room 212', mark: { v: 4, w: 1.5 } },
        { start: '09:45', end: '10:25', subjRu: 'Биология', subjEn: 'Biology', roomRu: 'Кабинет 310', roomEn: 'Room 310' },
        { start: '10:40', end: '11:20', subjRu: 'Физкультура', subjEn: 'P.E.', roomRu: 'Спортзал', roomEn: 'Gym' },
      ],
    },
    {
      chipRu: 'ср 23', chipEn: 'Wed 23',
      labelRu: 'среда, 23 декабря', labelEn: 'Wednesday, December 23',
      subRu: 'Сегодня', subEn: 'Today',
      lessons: [
        { start: '08:00', end: '08:40', subjRu: 'Физика', subjEn: 'Physics', roomRu: 'Кабинет 308', roomEn: 'Room 308' },
        { start: '08:50', end: '09:30', subjRu: 'Алгебра и НМА', subjEn: 'Algebra', roomRu: 'Кабинет 305', roomEn: 'Room 305' },
        { start: '09:45', end: '10:25', subjRu: 'Физика', subjEn: 'Physics', roomRu: 'Кабинет 308', roomEn: 'Room 308' },
        { start: '10:40', end: '11:20', subjRu: 'Геометрия', subjEn: 'Geometry', roomRu: 'Кабинет 305', roomEn: 'Room 305' },
        { start: '11:35', end: '12:15', subjRu: 'Англ. яз.', subjEn: 'English', roomRu: 'Кабинет 204', roomEn: 'Room 204', mark: { v: 5, w: 2 } },
      ],
    },
    {
      chipRu: 'чт 24', chipEn: 'Thu 24',
      labelRu: 'четверг, 24 декабря', labelEn: 'Thursday, December 24',
      subRu: 'Завтра', subEn: 'Tomorrow',
      lessons: [
        { start: '08:00', end: '08:40', subjRu: 'Химия', subjEn: 'Chemistry', roomRu: 'Кабинет 314', roomEn: 'Room 314' },
        { start: '08:50', end: '09:30', subjRu: 'География', subjEn: 'Geography', roomRu: 'Кабинет 220', roomEn: 'Room 220', mark: { v: 5, w: 1 } },
        { start: '09:45', end: '10:25', subjRu: 'В и С', subjEn: 'Probability & Stats', roomRu: 'Кабинет 305', roomEn: 'Room 305' },
        { start: '10:40', end: '11:20', subjRu: 'Обществознание', subjEn: 'Social Studies', roomRu: 'Кабинет 218', roomEn: 'Room 218' },
      ],
    },
    {
      chipRu: 'пт 25', chipEn: 'Fri 25',
      labelRu: 'пятница, 25 декабря', labelEn: 'Friday, December 25',
      subRu: '', subEn: '',
      lessons: [
        { start: '08:00', end: '08:40', subjRu: 'Алгебра и НМА', subjEn: 'Algebra', roomRu: 'Кабинет 305', roomEn: 'Room 305', mark: { v: 4, w: 3 } },
        { start: '08:50', end: '09:30', subjRu: 'Англ. яз.', subjEn: 'English', roomRu: 'Кабинет 204', roomEn: 'Room 204' },
        { start: '09:45', end: '10:25', subjRu: 'Физика', subjEn: 'Physics', roomRu: 'Кабинет 308', roomEn: 'Room 308' },
      ],
    },
  ];

  const DEMO_HOMEWORK = [
    { id: 1, subjRu: 'Алгебра и НМА', subjEn: 'Algebra', textRu: 'п. 24, разобрать примеры в тетради', textEn: 'Unit 24, review examples in notebook', given: '24.12', due: '26.12', done: false },
    { id: 2, subjRu: 'Биология', subjEn: 'Biology', textRu: '§ 22 читать, дописать 3 этап в тетрадь', textEn: 'Read § 22, finish stage 3 in workbook', given: '19.12', due: '26.12', done: false },
    { id: 3, subjRu: 'Геометрия', subjEn: 'Geometry', textRu: 'п. 11, задачи № 4–6', textEn: 'Unit 11, problems #4–6', given: '23.12', due: '26.12', done: true },
  ];

  const DEMO_SUBJECTS = [
    {
      nameRu: 'Алгебра и НМА', nameEn: 'Algebra',
      marks: [{ v: 3, w: 2 }, { v: 5, w: 1 }, { v: 4, w: 1 }, { v: 5, w: 3 }, { v: 3, w: 2 }, { v: 5, w: 1 }, { v: 4, w: 3 }],
      final: 4,
    },
    {
      nameRu: 'Англ. яз.', nameEn: 'English',
      marks: [{ v: 5, w: 2 }, { v: 5, w: 2 }, { v: 5, w: 2 }, { v: 3, w: 2 }, { v: 5, w: 1 }, { v: 5, w: 2 }, { v: 5, w: 2 }],
      final: 5,
    },
    {
      nameRu: 'Биология', nameEn: 'Biology',
      marks: [{ v: 4, w: 1 }, { v: 3, w: 1 }, { v: 4, w: 1 }, { v: 4, w: 1.5 }, { v: 5, w: 1 }],
      final: 4,
    },
    {
      nameRu: 'География', nameEn: 'Geography',
      marks: [{ v: 5, w: 1 }, { v: 4, w: 1.5 }, { v: 5, w: 1 }, { v: 5, w: 1 }, { v: 5, w: 1 }],
      final: 5,
    },
  ];

  const DEMO_DATE_MARKS = [
    { date: '23.12', subjRu: 'Англ. яз.', subjEn: 'English', typeRu: 'Контрольная работа', typeEn: 'Unit test', v: 5, w: 2 },
    { date: '22.12', subjRu: 'Алгебра и НМА', subjEn: 'Algebra', typeRu: 'Самостоятельная', typeEn: 'Quiz', v: 4, w: 3 },
    { date: '21.12', subjRu: 'Русский язык', subjEn: 'Russian Language', typeRu: 'Ответ на уроке', typeEn: 'Classwork', v: 5, w: 1 },
    { date: '19.12', subjRu: 'География', subjEn: 'Geography', typeRu: 'Практическая', typeEn: 'Lab work', v: 4, w: 1.5 },
  ];

  const CALC_PRESETS = {
    algebra: [
      { v: 3, w: 2 }, { v: 5, w: 1 }, { v: 4, w: 1 }, { v: 5, w: 3 },
      { v: 3, w: 2 }, { v: 5, w: 1 }, { v: 4, w: 3 },
    ],
    english: [
      { v: 5, w: 2 }, { v: 5, w: 2 }, { v: 5, w: 2 }, { v: 3, w: 2 },
      { v: 5, w: 1 }, { v: 5, w: 2 }, { v: 5, w: 2 },
    ],
    biology: [
      { v: 4, w: 1 }, { v: 3, w: 1 }, { v: 4, w: 1 }, { v: 4, w: 1.5 }, { v: 5, w: 1 },
    ],
    geo: [
      { v: 5, w: 1 }, { v: 4, w: 1.5 }, { v: 5, w: 1 }, { v: 5, w: 1 }, { v: 5, w: 1 },
    ],
  };

  const I18N = {
    ru: {
      pageTitle: 'Exschool — электронный дневник в дизайне Material 3 Expressive',
      'nav.about': 'О проекте',
      'nav.features': 'Возможности',
      'nav.lab': 'Интерактив',
      'nav.download': 'Скачать',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Школьный дневник в дизайне Material 3 Expressive',
      'hero.subtitle':
        '<strong>Exschool</strong> — лёгкий Android-клиент для <strong>«Моя школа»</strong> (<code>gosuslugi.ru/school</code>) на <strong>Kotlin</strong> и <strong>Jetpack Compose</strong>: пружинная физика <code>MotionScheme.expressive()</code>, расписание со свайпами, домашние задания с морфингом карточек, оценки с весами и шифрование сессии <strong>AES-256-GCM</strong>.',
      'hero.download': 'Релизы на GitHub',
      'hero.tryLab': 'Скриншоты и расчёт',
      'hero.github': 'GitHub',
      'stats.uiLabel': 'Дизайн',
      'stats.secLabel': 'Сессия',
      'stats.srcLabel': 'Источник',
      'stats.srcVal': 'Моя школа',
      'phone.schedTitle': 'Расписание',
      'phone.today': 'Сегодня',
      'phone.hwTitle': 'Домашние задания',
      'phone.hwDone': 'Готовые',
      'phone.hwAll': 'На день',
      'phone.hwTodo': 'Осталось',
      'phone.marksTitle': 'Оценки',
      'phone.avgLabel': 'Средний балл',
      'phone.weightsBtn': 'Веса',
      'phone.marksSubj': 'Предметы',
      'phone.marksDate': 'По дате',
      'phone.marksFinal': 'Итоговые',
      'phone.settingsTitle': 'Настройки',
      'phone.profileName': 'Демо-профиль',
      'phone.profileClass': '10 класс',
      'phone.attendTitle': 'Посещаемость',
      'phone.attendDesc': 'Пропуски по неделям и дням',
      'phone.themeLabel': 'Оформление',
      'phone.themeSys': 'Системная',
      'phone.themeLight': 'Светлая',
      'phone.themeDark': 'Тёмная',
      'phone.labelsTitle': 'Подписи в нижней панели',
      'phone.labelsDesc': 'Название активной вкладки',
      'phone.hapticsTitle': 'Вибрация',
      'phone.hapticsDesc': 'Тактильный отклик на нажатия',
      'phone.navSchedule': 'Уроки',
      'phone.navHw': 'ДЗ',
      'phone.navMarks': 'Оценки',
      'phone.navSettings': 'Ещё',
      'phone.copied': 'Задание скопировано',
      'phone.refreshed': 'Данные обновлены',
      'phone.countPrefix': 'Всего оценок:',
      'phone.duePrefix': 'до',
      'phone.givenPrefix': 'Задано',
      'phone.hwEmpty': 'В этой категории пока пусто',
      'accent.label': 'Палитра:',
      'features.kicker': 'Возможности',
      'features.title': 'Всё важное из дневника — быстро и с характером M3E',
      'features.lead':
        'Exschool заменяет тяжёлый веб-интерфейс на нативный Kotlin-клиент с мгновенным кэшем, пружинными анимациями и честной защитой данных.',
      'features.m3eTitle': 'Material 3 Expressive и пружинная физика',
      'features.m3eText':
        'Построено на <code>MaterialExpressiveTheme</code> с <code>MotionScheme.expressive()</code>, динамическими цветами <strong>Material You</strong> (Android 12+), светлой / тёмной / системной темой и плавающей капсульной панелью навигации <code>ExpressiveFloatingNavBar</code>.',
      'features.schedTitle': 'Расписание уроков',
      'features.schedText':
        'Плавный свайп между днями (<code>HorizontalPager</code>), выбор недели и даты, подробная карточка урока с кабинетом, темой, учителем, оценками и домашним заданием.',
      'features.hwTitle': 'Домашние задания с морфингом',
      'features.hwText':
        'Отметка выполнения с морфингом формы карточки, дедупликация повторяющегося текста, быстрое копирование в одно касание, вложения и уютное пустое состояние для свободных дней.',
      'features.marksTitle': 'Оценки и точные веса',
      'features.marksText':
        'Связанная <code>ButtonGroup</code> для переключения «Предметы / По дате / Итоговые», цветовая кодировка и расчёт среднего балла с учётом коэффициентов (<code>×1.5</code>, <code>×2</code>, <code>×3</code>).',
      'features.attendTitle': 'Посещаемость и пропуски',
      'features.attendText':
        'Отдельный раздел в <strong>Настройках</strong> со сводкой пропусков, группировкой по неделям и дням, временем уроков, причиной отсутствия и понятными бейджами <code>УП</code> / <code>Н</code>.',
      'features.secTitle': 'Вход через Госуслуги и шифрование AES-256-GCM',
      'features.secText':
        'Авторизация проходит через встроенный <code>WebView</code> Госуслуг — логин и пароль не покидают официальный портал. Полученная сессия хранится исключительно локально в <strong>Android Keystore (AES-256-GCM)</strong> с отключённым облачным бэкапом (<code>allowBackup="false"</code>) и автоматическим обновлением cookie при ответах <code>401/403</code>.',
      'features.secChip': 'Только INTERNET',
      'features.cacheTitle': 'Кэш и быстрый старт',
      'features.cacheText':
        'Локальное кэширование расписания, заданий и оценок через <code>DiaryCache</code> открывает дневник мгновенно, даже если сервер временно недоступен или связь нестабильна.',
      'features.hapticsTitle': 'Тактильный отклик (AppHaptics)',
      'features.hapticsText':
        'Централизованная вибрация на панели навигации, кнопках, отметке ДЗ, карточках и свайпах между днями — с удобным выключателем в <strong>Настройках</strong>.',
      'features.iconTitle': 'Адаптивная иконка Android 13+',
      'features.iconText':
        'Фирменная оранжевая форма <em>Cookie</em> с голубым учебником и отдельным <code>&lt;monochrome&gt;</code>-слоем с вырезом <code>evenOdd</code> для <strong>Themed Icons</strong>.',
      'lab.kicker': 'Интерактивный обзор',
      'lab.title': 'Экраны приложения, калькулятор оценок и архитектура',
      'lab.lead':
        'Переключайте вкладки ниже, чтобы осмотреть реальные скриншоты в светлой и тёмной темах, посчитать средний балл с весами и изучить стек проекта.',
      'lab.tabScreens': 'Экраны M3E',
      'lab.tabCalc': 'Калькулятор оценок',
      'lab.tabArch': 'Стек и код',
      'shots.lead':
        'Нажмите на любой экран, чтобы открыть его в полном размере. Скриншоты автоматически переключаются между светлой и тёмной темой сайта (личные данные, школа, город и имена учителей скрыты, строка состояния удалена).',
      'shots.s0Title': 'Расписание уроков',
      'shots.s0Desc': 'Навигация по неделям, чипы дней, время уроков, бейдж полученной оценки и плавающий навбар.',
      'shots.s1Title': 'Домашние задания',
      'shots.s1Desc': 'Фильтры «Готовые / На день / Задано / Завтра», даты выдачи и сдачи, чекбокс и кнопка быстрого копирования.',
      'shots.s2Title': 'Оценки и веса',
      'shots.s2Desc': 'Сводный средний балл, переключатель «Веса», режимы «Предметы / По дате / Итоговые» и весовые бейджи ×1.5, ×2, ×3.',
      'shots.s3Title': 'Настройки и аккаунт',
      'shots.s3Desc': 'Сводка посещаемости, тема, динамические цвета Material You, подписи в навбаре, вибрация и обновление входа.',
      'calc.title': 'Калькулятор среднего балла (как в CookieUtils.kt)',
      'calc.desc':
        'Выберите предмет-пример или соберите свой список оценок с весами — калькулятор считает взвешенное и обычное среднее по точной формуле приложения.',
      'calc.presetsLabel': 'Примеры предметов',
      'calc.addLabel': 'Добавить оценку и вес',
      'calc.listLabel': 'Текущие оценки (нажмите, чтобы удалить)',
      'calc.clearBtn': 'Очистить',
      'calc.useWeights': 'Учитывать веса',
      'calc.weightedLabel': 'Средневзвешенный балл',
      'calc.plainLabel': 'Обычное среднее',
      'calc.noWeightLabel': 'Без весов',
      'calc.sumWeightLabel': 'Сумма весов',
      'calc.goalTitle': 'Сколько пятёрок (×1) до цели',
      'calc.note':
        'Все вычисления выполняются локально в браузере и точно повторяют формулу из Exschool: Σ(оценка × вес) / Σ(вес).',
      'calc.empty': 'Добавьте хотя бы одну оценку выше.',
      'calc.reached': 'достигнуто',
      'calc.impossible': 'недостижимо',
      'arch.stackTitle': 'Технологический стек',
      'arch.colLayer': 'Слой',
      'arch.colTech': 'Технология',
      'arch.lLang': 'Язык',
      'arch.lUi': 'Интерфейс',
      'arch.lNet': 'Сеть и JSON',
      'arch.lAsync': 'Асинхронность',
      'arch.lCrypto': 'Безопасность',
      'arch.lTest': 'Тестирование',
      'arch.treeTitle': 'Модульная структура',
      'arch.permsTitle': 'Разрешения Android',
      'dl.kicker': 'Скачать и собрать',
      'dl.title': 'Попробуйте Exschool на Android',
      'dl.text':
        'Проверьте последний релиз на GitHub или соберите APK локально. Вход выполняется напрямую через официальную форму Госуслуг для дневника «Моя школа».',
      'dl.cta': 'Скачать app-release.apk',
      'dl.copyBtn': 'Копировать команду сборки',
      'dl.copied': 'Скопировано!',
      'dl.repoBtn': 'Исходный код',
      'dl.step1Title': 'Клонируйте репозиторий',
      'dl.step2Title': 'Запустите тесты и сборку',
      'dl.step2Text': 'Выполните <code>./gradlew testDebugUnitTest assembleDebug</code> (нужен JDK 17+ и Android SDK API 37).',
      'dl.step3Title': 'Войдите через Госуслуги',
      'dl.step3Text': 'Авторизуйтесь во встроенном WebView «Моя школа» — сессия зашифруется через Android Keystore (AES-256-GCM).',
      'footer.repo': 'Репозиторий',
      'footer.releases': 'Релизы',
      'footer.readme': 'Документация',
    },
    en: {
      pageTitle: 'Exschool — School Diary in Material 3 Expressive',
      'nav.about': 'About',
      'nav.features': 'Features',
      'nav.lab': 'Interactive',
      'nav.download': 'Download',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'School diary redesigned in Material 3 Expressive',
      'hero.subtitle':
        '<strong>Exschool</strong> is a lightweight Android client for <strong>My School</strong> (<code>gosuslugi.ru/school</code>) built with <strong>Kotlin</strong> and <strong>Jetpack Compose</strong>: <code>MotionScheme.expressive()</code> spring physics, swipeable schedule, morphing homework cards, weighted GPA, and <strong>AES-256-GCM</strong> session storage.',
      'hero.download': 'GitHub Releases',
      'hero.tryLab': 'Screens & GPA Calc',
      'hero.github': 'GitHub',
      'stats.uiLabel': 'Design',
      'stats.secLabel': 'Session',
      'stats.srcLabel': 'Source',
      'stats.srcVal': 'My School',
      'phone.schedTitle': 'Schedule',
      'phone.today': 'Today',
      'phone.hwTitle': 'Homework',
      'phone.hwDone': 'Done',
      'phone.hwAll': 'For day',
      'phone.hwTodo': 'Left',
      'phone.marksTitle': 'Grades',
      'phone.avgLabel': 'Average GPA',
      'phone.weightsBtn': 'Weights',
      'phone.marksSubj': 'Subjects',
      'phone.marksDate': 'By date',
      'phone.marksFinal': 'Final',
      'phone.settingsTitle': 'Settings',
      'phone.profileName': 'Demo profile',
      'phone.profileClass': 'Grade 10',
      'phone.attendTitle': 'Attendance',
      'phone.attendDesc': 'Absences by week and day',
      'phone.themeLabel': 'Appearance',
      'phone.themeSys': 'System',
      'phone.themeLight': 'Light',
      'phone.themeDark': 'Dark',
      'phone.labelsTitle': 'Bottom bar labels',
      'phone.labelsDesc': 'Show active tab name',
      'phone.hapticsTitle': 'Haptics',
      'phone.hapticsDesc': 'Tactile feedback on taps',
      'phone.navSchedule': 'Lessons',
      'phone.navHw': 'Tasks',
      'phone.navMarks': 'Grades',
      'phone.navSettings': 'More',
      'phone.copied': 'Homework copied',
      'phone.refreshed': 'Schedule synced',
      'phone.countPrefix': 'Total grades:',
      'phone.duePrefix': 'due',
      'phone.givenPrefix': 'Set',
      'phone.hwEmpty': 'Nothing in this filter yet',
      'accent.label': 'Palette:',
      'features.kicker': 'Features',
      'features.title': 'Everything from your school diary, fast and expressive',
      'features.lead':
        'Exschool replaces a sluggish web portal with a native Kotlin client featuring instant caching, spring animations, and hardware-backed security.',
      'features.m3eTitle': 'Material 3 Expressive & spring physics',
      'features.m3eText':
        'Built on <code>MaterialExpressiveTheme</code> with <code>MotionScheme.expressive()</code>, dynamic <strong>Material You</strong> colors (Android 12+), light / dark / system themes, and the floating pill <code>ExpressiveFloatingNavBar</code>.',
      'features.schedTitle': 'Lesson schedule',
      'features.schedText':
        'Smooth day swiping (<code>HorizontalPager</code>), week & date picker, and expandable lesson cards showing room, topic, teacher, grades, and homework.',
      'features.hwTitle': 'Morphing homework cards',
      'features.hwText':
        'Check off tasks with animated corner morphing, deduplicated descriptions, one-tap copy, attachments, and a cozy empty state for free days.',
      'features.marksTitle': 'Grades & accurate weights',
      'features.marksText':
        'Connected M3E <code>ButtonGroup</code> switching Subjects / By Date / Final, color-coded chips, and exact weighted GPA math (<code>×1.5</code>, <code>×2</code>, <code>×3</code>).',
      'features.attendTitle': 'Attendance tracking',
      'features.attendText':
        'Dedicated section inside <strong>Settings</strong> with absence summary, weekly and daily grouping, lesson times, reasons, and clear status badges.',
      'features.secTitle': 'Gosuslugi sign-in & AES-256-GCM storage',
      'features.secText':
        'Sign-in runs inside an embedded <code>WebView</code> directly on the official portal. Session cookies are stored locally using <strong>Android Keystore (AES-256-GCM)</strong> with cloud backup disabled (<code>allowBackup="false"</code>) and silent refresh on <code>401/403</code>.',
      'features.secChip': 'INTERNET only',
      'features.cacheTitle': 'Offline cache & instant launch',
      'features.cacheText':
        'Local caching of schedule, tasks, and grades via <code>DiaryCache</code> opens the diary immediately even when the server is slow or offline.',
      'features.hapticsTitle': 'Tactile feedback (AppHaptics)',
      'features.hapticsText':
        'Centralized haptic pulses across navigation, toggles, homework completion, cards, and day swipes — with a switch in <strong>Settings</strong>.',
      'features.iconTitle': 'Adaptive icon (Android 13+)',
      'features.iconText':
        'Warm orange <em>Cookie</em> silhouette with a sky-blue textbook and an <code>evenOdd</code> <code>&lt;monochrome&gt;</code> layer for <strong>Themed Icons</strong>.',
      'lab.kicker': 'Interactive overview',
      'lab.title': 'App screens, GPA calculator & architecture',
      'lab.lead':
        'Switch tabs below to inspect real sanitized screenshots in light and dark themes, calculate weighted averages, and browse the project stack.',
      'lab.tabScreens': 'M3E Screens',
      'lab.tabCalc': 'GPA Calculator',
      'lab.tabArch': 'Stack & Code',
      'shots.lead':
        'Tap any screen to view it full size. Screenshots automatically adapt to the site theme (personal name, school, city, and teacher names are blurred; status bars removed).',
      'shots.s0Title': 'Lesson schedule',
      'shots.s0Desc': 'Week navigation, day chips, lesson times, grade badge, and floating pill navigation bar.',
      'shots.s1Title': 'Homework list',
      'shots.s1Desc': 'Filter chips (Done / Day / Set / Tomorrow), assigned & due dates, checkbox morphing, and quick copy.',
      'shots.s2Title': 'Grades & weights',
      'shots.s2Desc': 'Overall GPA hero card, Weights toggle, Subjects / By Date / Final modes, and ×1.5 / ×2 / ×3 pills.',
      'shots.s3Title': 'Settings & account',
      'shots.s3Desc': 'Attendance summary, theme selector, dynamic Material You colors, nav labels, haptics, and session refresh.',
      'calc.title': 'Weighted GPA Calculator (CookieUtils.kt)',
      'calc.desc':
        'Pick a sample subject or build your own weighted list — calculates both weighted and unweighted averages using Exschool’s exact formula.',
      'calc.presetsLabel': 'Sample subjects',
      'calc.addLabel': 'Add grade and weight',
      'calc.listLabel': 'Current grades (click to remove)',
      'calc.clearBtn': 'Clear',
      'calc.useWeights': 'Use weights',
      'calc.weightedLabel': 'Weighted GPA',
      'calc.plainLabel': 'Unweighted GPA',
      'calc.noWeightLabel': 'Without weights',
      'calc.sumWeightLabel': 'Total weight',
      'calc.goalTitle': 'Fives (×1) needed for target',
      'calc.note':
        'Calculated locally in your browser using the exact Exschool formula: Σ(grade × weight) / Σ(weight).',
      'calc.empty': 'Add at least one grade above.',
      'calc.reached': 'reached',
      'calc.impossible': 'unreachable',
      'arch.stackTitle': 'Tech stack',
      'arch.colLayer': 'Layer',
      'arch.colTech': 'Technology',
      'arch.lLang': 'Language',
      'arch.lUi': 'UI Framework',
      'arch.lNet': 'Network & JSON',
      'arch.lAsync': 'Concurrency',
      'arch.lCrypto': 'Security',
      'arch.lTest': 'Testing',
      'arch.treeTitle': 'Module structure',
      'arch.permsTitle': 'Android permissions',
      'dl.kicker': 'Download & build',
      'dl.title': 'Try Exschool on Android',
      'dl.text':
        'Check the latest GitHub release or build the APK locally. Sign-in uses the official Gosuslugi My School web flow directly.',
      'dl.cta': 'Download app-release.apk',
      'dl.copyBtn': 'Copy build command',
      'dl.copied': 'Copied!',
      'dl.repoBtn': 'Source code',
      'dl.step1Title': 'Clone repository',
      'dl.step2Title': 'Run tests & build',
      'dl.step2Text': 'Run <code>./gradlew testDebugUnitTest assembleDebug</code> (requires JDK 17+ and Android SDK API 37).',
      'dl.step3Title': 'Sign in with Gosuslugi',
      'dl.step3Text': 'Authenticate in the built-in WebView — your session is encrypted with Android Keystore (AES-256-GCM).',
      'footer.repo': 'Repository',
      'footer.releases': 'Releases',
      'footer.readme': 'Documentation',
    },
  };

  // ---- State ----
  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)');
  let currentLang = readPref('exschool-lang') || 'ru';
  let currentThemeMode = readPref('exschool-theme') || 'system';
  let currentPalette = readPref('exschool-palette') || 'terracotta';
  if (!PALETTES[currentPalette]) currentPalette = 'terracotta';
  let latestVersion = 'v1.0.0';

  let activeDayIndex = 2;
  let hwFilter = 'all';
  let marksTab = 'subjects';
  let phoneUseWeights = true;
  let activeShotIndex = 0;

  let calcWeight = 1;
  let calcMarks = CALC_PRESETS.algebra.map((m) => ({ ...m }));
  let toastTimer = null;

  function readPref(key) {
    try { return localStorage.getItem(key); } catch (_) { return null; }
  }
  function savePref(key, val) {
    try { localStorage.setItem(key, val); } catch (_) {}
  }

  function isEffectiveDark() {
    if (currentThemeMode === 'dark') return true;
    if (currentThemeMode === 'light') return false;
    return prefersDark.matches;
  }

  function t(key) {
    const val = (I18N[currentLang] && I18N[currentLang][key]) || I18N.ru[key] || key;
    return val.replaceAll('{version}', latestVersion);
  }

  function hapticPulse(ms = 8) {
    const enabled = document.getElementById('phoneHapticsSwitch')?.checked;
    if (enabled && typeof navigator.vibrate === 'function') {
      try { navigator.vibrate(ms); } catch (_) {}
    }
  }

  function showPhoneToast(msg) {
    const toast = document.getElementById('phoneToast');
    if (!toast) return;
    toast.textContent = msg;
    toast.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { toast.hidden = true; }, 1600);
  }

  // ---- Theme & Palette ----
  function updateMetaThemeColor() {
    const meta = document.getElementById('metaThemeColor');
    const p = PALETTES[currentPalette];
    if (meta && p) meta.setAttribute('content', isEffectiveDark() ? p.darkMeta : p.lightMeta);
  }

  function updateScreenshotsForTheme() {
    const dark = isEffectiveDark();
    document.querySelectorAll('.shot-card__trigger').forEach((btn) => {
      const idx = Number(btn.getAttribute('data-shot-index'));
      const shot = SHOTS[idx];
      const img = btn.querySelector('img');
      if (shot && img) img.src = dark ? shot.dark : shot.light;
    });
    if (document.getElementById('lightbox')?.open) renderLightbox();
  }

  function applyThemeAndPalette() {
    const root = document.documentElement;
    if (currentThemeMode === 'light' || currentThemeMode === 'dark') {
      root.setAttribute('data-theme', currentThemeMode);
    } else {
      root.removeAttribute('data-theme');
    }
    root.setAttribute('data-palette', currentPalette);

    const pName = document.getElementById('paletteName');
    if (pName) pName.textContent = PALETTES[currentPalette][currentLang];

    document.querySelectorAll('[data-palette-pick]').forEach((btn) => {
      const active = btn.getAttribute('data-palette-pick') === currentPalette;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-pressed', String(active));
    });

    document.querySelectorAll('[data-theme-pick]').forEach((btn) => {
      const active = btn.getAttribute('data-theme-pick') === currentThemeMode;
      btn.classList.toggle('is-active', active);
    });

    updateMetaThemeColor();
    updateScreenshotsForTheme();
  }

  // ---- i18n ----
  function applyI18n() {
    document.documentElement.lang = currentLang;
    document.title = t('pageTitle');
    const langLabel = document.getElementById('langLabel');
    if (langLabel) langLabel.textContent = currentLang === 'ru' ? 'EN' : 'RU';

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.getAttribute('data-i18n');
      if (key) el.innerHTML = t(key);
    });

    document.querySelectorAll('.exp-nav-item').forEach((btn) => {
      const lbl = btn.querySelector('.exp-nav-label');
      if (lbl && lbl.textContent) btn.setAttribute('aria-label', lbl.textContent.trim());
    });

    applyThemeAndPalette();
    renderSchedule();
    renderHomework();
    renderMarks();
    renderCalc();
  }

  // ---- Helper: Weighted Average (exact CookieUtils.kt logic) ----
  function computeAvg(marks, useWeights) {
    let sum = 0;
    let weights = 0;
    marks.forEach((m) => {
      const v = Number(m.v);
      if (!Number.isFinite(v)) return;
      const w = useWeights ? (m.w > 0 ? m.w : 1) : 1;
      sum += v * w;
      weights += w;
    });
    return weights > 0 ? sum / weights : null;
  }

  function formatWeight(w) {
    return w === 1 ? '' : `<small>×${w}</small>`;
  }

  function gradeClass(val) {
    if (val >= 4.5) return '5';
    if (val >= 3.5) return '4';
    if (val >= 2.5) return '3';
    return '2';
  }

  function pluralMarks(n) {
    if (currentLang === 'en') return `${n} ${n === 1 ? 'grade' : 'grades'}`;
    const mod10 = n % 10;
    const mod100 = n % 100;
    if (mod10 === 1 && mod100 !== 11) return `${n} оценка`;
    if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return `${n} оценки`;
    return `${n} оценок`;
  }

  // ---- Phone Mockup: Navigation ----
  function switchPhoneTab(tab) {
    hapticPulse(6);
    const map = {
      schedule: 'phoneViewSchedule',
      homework: 'phoneViewHomework',
      marks: 'phoneViewMarks',
      settings: 'phoneViewSettings',
    };
    Object.entries(map).forEach(([k, id]) => {
      const el = document.getElementById(id);
      if (el) el.hidden = k !== tab;
    });
    document.querySelectorAll('.exp-nav-item').forEach((btn) => {
      const active = btn.getAttribute('data-phone-tab') === tab;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-pressed', String(active));
    });
  }

  // ---- Phone Mockup: Schedule ----
  function renderSchedule() {
    const day = DEMO_DAYS[activeDayIndex];
    const chipsEl = document.getElementById('phoneDayChips');
    const listEl = document.getElementById('phoneLessonList');
    const labelEl = document.getElementById('phoneDayLabel');
    const subEl = document.getElementById('phoneDaySub');
    if (!day || !chipsEl || !listEl) return;

    if (labelEl) labelEl.textContent = currentLang === 'ru' ? day.labelRu : day.labelEn;
    if (subEl) {
      const sub = currentLang === 'ru' ? day.subRu : day.subEn;
      subEl.textContent = sub;
      subEl.hidden = !sub;
    }

    chipsEl.innerHTML = DEMO_DAYS.map((d, idx) => `
      <button type="button" class="phone-chip${idx === activeDayIndex ? ' is-active' : ''}" data-day-idx="${idx}">
        ${currentLang === 'ru' ? d.chipRu : d.chipEn}
      </button>
    `).join('');

    listEl.innerHTML = day.lessons.map((l) => `
      <article class="lesson-card">
        <div class="lesson-time">
          <strong>${l.start}</strong>
          <span>${l.end}</span>
        </div>
        <div class="lesson-body">
          <strong>${currentLang === 'ru' ? l.subjRu : l.subjEn}</strong>
          <span>${currentLang === 'ru' ? l.roomRu : l.roomEn}</span>
        </div>
        ${l.mark ? `<span class="grade-pill grade-pill--${l.mark.v}">${l.mark.v}${formatWeight(l.mark.w)}</span>` : ''}
      </article>
    `).join('');
  }

  // ---- Phone Mockup: Homework ----
  function renderHomework() {
    const listEl = document.getElementById('phoneHwList');
    const counterEl = document.getElementById('phoneHwCounter');
    if (!listEl) return;

    const doneCount = DEMO_HOMEWORK.filter((h) => h.done).length;
    if (counterEl) counterEl.textContent = `${doneCount}/${DEMO_HOMEWORK.length}`;

    const items = DEMO_HOMEWORK.filter((h) => {
      if (hwFilter === 'done') return h.done;
      if (hwFilter === 'todo') return !h.done;
      return true;
    });

    if (!items.length) {
      listEl.innerHTML = `<div class="hw-card" style="text-align:center;color:var(--md-sys-color-on-surface-variant);font-size:0.84rem;padding:24px 12px;">${t('phone.hwEmpty')}</div>`;
      return;
    }

    listEl.innerHTML = items.map((h) => {
      const subj = currentLang === 'ru' ? h.subjRu : h.subjEn;
      const text = currentLang === 'ru' ? h.textRu : h.textEn;
      return `
        <article class="hw-card${h.done ? ' is-done' : ''}">
          <div class="hw-card__head">
            <button type="button" class="hw-check" data-hw-toggle="${h.id}" aria-label="${subj}" aria-pressed="${h.done}">
              ${h.done ? '✓' : ''}
            </button>
            <strong class="hw-card__subject">${subj}</strong>
            <span class="hw-due-pill">${t('phone.duePrefix')} ${h.due}</span>
          </div>
          <p class="hw-card__text">${text}</p>
          <div class="hw-card__foot">
            <div class="hw-meta-chips">
              <span class="hw-meta-chip">${t('phone.givenPrefix')} ${h.given}</span>
            </div>
            <button type="button" class="hw-copy-btn" data-hw-copy="${h.id}" aria-label="Copy">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <rect x="9" y="9" width="13" height="13" rx="2"></rect>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
              </svg>
            </button>
          </div>
        </article>
      `;
    }).join('');
  }

  // ---- Phone Mockup: Marks ----
  function renderMarks() {
    const gpaValEl = document.getElementById('phoneGpaVal');
    const gpaCountEl = document.getElementById('phoneGpaCount');
    const listEl = document.getElementById('phoneMarksList');
    const wBtn = document.getElementById('phoneWeightsToggle');
    if (!listEl) return;

    const allMarks = DEMO_SUBJECTS.flatMap((s) => s.marks);
    const avg = computeAvg(allMarks, phoneUseWeights);
    if (gpaValEl) gpaValEl.textContent = avg ? avg.toFixed(2) : '—';
    if (gpaCountEl) gpaCountEl.textContent = `${t('phone.countPrefix')} ${allMarks.length}`;
    if (wBtn) {
      wBtn.classList.toggle('is-active', phoneUseWeights);
      wBtn.setAttribute('aria-pressed', String(phoneUseWeights));
    }

    if (marksTab === 'subjects') {
      listEl.innerHTML = DEMO_SUBJECTS.map((s) => {
        const sAvg = computeAvg(s.marks, phoneUseWeights) || 0;
        const name = currentLang === 'ru' ? s.nameRu : s.nameEn;
        return `
          <article class="mark-subj-card">
            <div class="mark-subj-card__head">
              <strong>${name}</strong>
              <span class="grade-pill grade-pill--${gradeClass(sAvg)}">${sAvg.toFixed(2)}</span>
            </div>
            <div class="mark-subj-card__pills">
              ${s.marks.map((m) => `<span class="grade-pill grade-pill--${m.v}">${m.v}${formatWeight(m.w)}</span>`).join('')}
            </div>
          </article>
        `;
      }).join('');
    } else if (marksTab === 'date') {
      listEl.innerHTML = DEMO_DATE_MARKS.map((m) => `
        <article class="mark-date-row">
          <div>
            <strong>${currentLang === 'ru' ? m.subjRu : m.subjEn}</strong>
            <span>${m.date} · ${currentLang === 'ru' ? m.typeRu : m.typeEn}</span>
          </div>
          <span class="grade-pill grade-pill--${m.v}">${m.v}${formatWeight(m.w)}</span>
        </article>
      `).join('');
    } else {
      listEl.innerHTML = DEMO_SUBJECTS.map((s) => `
        <article class="mark-date-row">
          <div>
            <strong>${currentLang === 'ru' ? s.nameRu : s.nameEn}</strong>
            <span>${currentLang === 'ru' ? 'Итоговая оценка' : 'Final grade'}</span>
          </div>
          <span class="grade-pill grade-pill--${s.final}">${s.final}</span>
        </article>
      `).join('');
    }
  }

  // ---- Weighted Grade Calculator ----
  function renderCalc() {
    const pool = document.getElementById('calcMarksPool');
    const mainAvgEl = document.getElementById('calcMainAvg');
    const plainAvgEl = document.getElementById('calcPlainAvg');
    const weightSumEl = document.getElementById('calcWeightSum');
    const countBadge = document.getElementById('calcCountBadge');
    const modeLabel = document.getElementById('calcModeLabel');
    const goalPills = document.getElementById('calcGoalPills');
    const useWeights = document.getElementById('calcUseWeights')?.checked ?? true;
    if (!pool) return;

    if (modeLabel) modeLabel.textContent = useWeights ? t('calc.weightedLabel') : t('calc.plainLabel');
    if (countBadge) countBadge.textContent = pluralMarks(calcMarks.length);

    if (!calcMarks.length) {
      pool.innerHTML = `<span class="calc-pool-empty">${t('calc.empty')}</span>`;
      if (mainAvgEl) mainAvgEl.textContent = '—';
      if (plainAvgEl) plainAvgEl.textContent = '—';
      if (weightSumEl) weightSumEl.textContent = '0.0';
      if (goalPills) goalPills.innerHTML = '';
      return;
    }

    pool.innerHTML = calcMarks.map((m, idx) => `
      <button type="button" class="calc-mark-chip grade-pill--${m.v}" data-remove-idx="${idx}" title="Удалить">
        ${m.v}${formatWeight(m.w)} <span class="calc-mark-chip__x" aria-hidden="true">×</span>
      </button>
    `).join('');

    const wAvg = computeAvg(calcMarks, true);
    const pAvg = computeAvg(calcMarks, false);
    const wSum = calcMarks.reduce((acc, m) => acc + (m.w > 0 ? m.w : 1), 0);
    const activeAvg = useWeights ? wAvg : pAvg;

    if (mainAvgEl) mainAvgEl.textContent = activeAvg != null ? activeAvg.toFixed(2) : '—';
    if (plainAvgEl) plainAvgEl.textContent = pAvg != null ? pAvg.toFixed(2) : '—';
    if (weightSumEl) weightSumEl.textContent = wSum.toFixed(1);

    if (goalPills) {
      const targets = [4.0, 4.5, 4.75];
      const baseSum = calcMarks.reduce((acc, m) => acc + m.v * (useWeights ? m.w : 1), 0);
      const baseW = calcMarks.reduce((acc, m) => acc + (useWeights ? m.w : 1), 0);
      goalPills.innerHTML = targets.map((goal) => {
        const cur = baseSum / baseW;
        if (cur >= goal - 1e-9) {
          return `<span class="goal-pill">${goal.toFixed(2)}: ✓ ${t('calc.reached')}</span>`;
        }
        const needed = Math.ceil((goal * baseW - baseSum) / (5 - goal));
        if (!Number.isFinite(needed) || needed < 0) {
          return `<span class="goal-pill">${goal.toFixed(2)}: ${t('calc.impossible')}</span>`;
        }
        return `<span class="goal-pill">${goal.toFixed(2)}: +${needed} × «5»</span>`;
      }).join('');
    }
  }

  // ---- Lab Tabs (with keyboard arrows) ----
  const labTabs = Array.from(document.querySelectorAll('.lab-tab'));
  function activateLabTab(tabId) {
    labTabs.forEach((btn) => {
      const active = btn.getAttribute('data-tab') === tabId;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-selected', String(active));
      const panelId = btn.getAttribute('aria-controls');
      const panel = panelId ? document.getElementById(panelId) : null;
      if (panel) panel.hidden = !active;
    });
  }

  labTabs.forEach((btn, idx) => {
    btn.addEventListener('click', () => activateLabTab(btn.getAttribute('data-tab')));
    btn.addEventListener('keydown', (e) => {
      if (e.key !== 'ArrowRight' && e.key !== 'ArrowLeft') return;
      e.preventDefault();
      const nextIdx = (idx + (e.key === 'ArrowRight' ? 1 : -1) + labTabs.length) % labTabs.length;
      labTabs[nextIdx].focus();
      activateLabTab(labTabs[nextIdx].getAttribute('data-tab'));
    });
  });

  // ---- Lightbox ----
  function renderLightbox() {
    const shot = SHOTS[activeShotIndex];
    if (!shot) return;
    const img = document.getElementById('lightboxImg');
    const title = document.getElementById('lightboxTitle');
    const desc = document.getElementById('lightboxDesc');
    if (img) {
      img.src = isEffectiveDark() ? shot.dark : shot.light;
      img.alt = t(shot.titleKey);
    }
    if (title) title.textContent = t(shot.titleKey);
    if (desc) desc.textContent = t(shot.descKey);
  }

  function openLightbox(index) {
    activeShotIndex = (index + SHOTS.length) % SHOTS.length;
    renderLightbox();
    const lightbox = document.getElementById('lightbox');
    if (lightbox && !lightbox.open) lightbox.showModal();
  }

  // ---- Wire Events ----
  document.getElementById('themeToggle')?.addEventListener('click', () => {
    currentThemeMode = isEffectiveDark() ? 'light' : 'dark';
    savePref('exschool-theme', currentThemeMode);
    applyThemeAndPalette();
  });

  document.getElementById('paletteCycleBtn')?.addEventListener('click', () => {
    const idx = PALETTE_ORDER.indexOf(currentPalette);
    currentPalette = PALETTE_ORDER[(idx + 1) % PALETTE_ORDER.length];
    savePref('exschool-palette', currentPalette);
    applyThemeAndPalette();
  });

  document.getElementById('langToggle')?.addEventListener('click', () => {
    currentLang = currentLang === 'ru' ? 'en' : 'ru';
    savePref('exschool-lang', currentLang);
    applyI18n();
  });

  document.querySelectorAll('[data-palette-pick]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const next = btn.getAttribute('data-palette-pick');
      if (next && PALETTES[next]) {
        currentPalette = next;
        savePref('exschool-palette', currentPalette);
        applyThemeAndPalette();
      }
    });
  });

  document.querySelectorAll('[data-theme-pick]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const mode = btn.getAttribute('data-theme-pick');
      if (mode === 'system' || mode === 'light' || mode === 'dark') {
        currentThemeMode = mode;
        if (mode === 'system') {
          try { localStorage.removeItem('exschool-theme'); } catch (_) {}
        } else {
          savePref('exschool-theme', mode);
        }
        applyThemeAndPalette();
      }
    });
  });

  prefersDark.addEventListener('change', () => {
    if (currentThemeMode === 'system') {
      updateMetaThemeColor();
      updateScreenshotsForTheme();
    }
  });

  // Phone nav & actions
  document.querySelectorAll('.exp-nav-item').forEach((btn) => {
    btn.addEventListener('click', () => switchPhoneTab(btn.getAttribute('data-phone-tab')));
  });

  document.getElementById('phoneRefreshBtn')?.addEventListener('click', (e) => {
    const btn = e.currentTarget;
    btn.classList.remove('is-spinning');
    void btn.offsetWidth;
    btn.classList.add('is-spinning');
    hapticPulse(10);
    showPhoneToast(t('phone.refreshed'));
  });

  document.getElementById('phonePrevDay')?.addEventListener('click', () => {
    activeDayIndex = (activeDayIndex - 1 + DEMO_DAYS.length) % DEMO_DAYS.length;
    hapticPulse(5);
    renderSchedule();
  });

  document.getElementById('phoneNextDay')?.addEventListener('click', () => {
    activeDayIndex = (activeDayIndex + 1) % DEMO_DAYS.length;
    hapticPulse(5);
    renderSchedule();
  });

  document.getElementById('phoneDayChips')?.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-day-idx]');
    if (!btn) return;
    activeDayIndex = Number(btn.getAttribute('data-day-idx'));
    hapticPulse(5);
    renderSchedule();
  });

  document.querySelectorAll('[data-hw-filter]').forEach((chip) => {
    chip.addEventListener('click', () => {
      hwFilter = chip.getAttribute('data-hw-filter') || 'all';
      document.querySelectorAll('[data-hw-filter]').forEach((c) => c.classList.toggle('is-active', c === chip));
      hapticPulse(5);
      renderHomework();
    });
  });

  document.getElementById('phoneHwList')?.addEventListener('click', (e) => {
    const toggle = e.target.closest('[data-hw-toggle]');
    if (toggle) {
      const id = Number(toggle.getAttribute('data-hw-toggle'));
      const item = DEMO_HOMEWORK.find((h) => h.id === id);
      if (item) {
        item.done = !item.done;
        hapticPulse(10);
        renderHomework();
      }
      return;
    }
    const copy = e.target.closest('[data-hw-copy]');
    if (copy) {
      const id = Number(copy.getAttribute('data-hw-copy'));
      const item = DEMO_HOMEWORK.find((h) => h.id === id);
      if (item) {
        const text = `${currentLang === 'ru' ? item.subjRu : item.subjEn}: ${currentLang === 'ru' ? item.textRu : item.textEn}`;
        navigator.clipboard?.writeText(text).catch(() => {});
        hapticPulse(8);
        showPhoneToast(t('phone.copied'));
      }
    }
  });

  document.getElementById('phoneWeightsToggle')?.addEventListener('click', () => {
    phoneUseWeights = !phoneUseWeights;
    hapticPulse(8);
    renderMarks();
  });

  document.querySelectorAll('[data-marks-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      marksTab = btn.getAttribute('data-marks-tab') || 'subjects';
      document.querySelectorAll('[data-marks-tab]').forEach((b) => b.classList.toggle('is-active', b === btn));
      hapticPulse(6);
      renderMarks();
    });
  });

  document.getElementById('phoneNavLabelsSwitch')?.addEventListener('change', (e) => {
    document.getElementById('expressiveNav')?.classList.toggle('hide-labels', !e.target.checked);
    hapticPulse(6);
  });

  // Calculator events
  document.querySelectorAll('[data-calc-preset]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const key = btn.getAttribute('data-calc-preset');
      if (key && CALC_PRESETS[key]) {
        calcMarks = CALC_PRESETS[key].map((m) => ({ ...m }));
        document.querySelectorAll('[data-calc-preset]').forEach((b) => b.classList.toggle('is-active', b === btn));
        renderCalc();
      }
    });
  });

  document.querySelectorAll('[data-weight]').forEach((btn) => {
    btn.addEventListener('click', () => {
      calcWeight = Number(btn.getAttribute('data-weight')) || 1;
      document.querySelectorAll('[data-weight]').forEach((b) => b.classList.toggle('is-active', b === btn));
    });
  });

  document.querySelectorAll('[data-add-grade]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const v = Number(btn.getAttribute('data-add-grade'));
      if (v >= 2 && v <= 5) {
        calcMarks.push({ v, w: calcWeight });
        renderCalc();
      }
    });
  });

  document.getElementById('calcMarksPool')?.addEventListener('click', (e) => {
    const chip = e.target.closest('[data-remove-idx]');
    if (!chip) return;
    const idx = Number(chip.getAttribute('data-remove-idx'));
    if (Number.isInteger(idx) && idx >= 0 && idx < calcMarks.length) {
      calcMarks.splice(idx, 1);
      renderCalc();
    }
  });

  document.getElementById('calcClearBtn')?.addEventListener('click', () => {
    calcMarks = [];
    document.querySelectorAll('[data-calc-preset]').forEach((b) => b.classList.remove('is-active'));
    renderCalc();
  });

  document.getElementById('calcUseWeights')?.addEventListener('change', renderCalc);

  // Lightbox events
  document.querySelectorAll('.shot-card__trigger').forEach((btn) => {
    btn.addEventListener('click', () => openLightbox(Number(btn.getAttribute('data-shot-index'))));
  });

  const lightbox = document.getElementById('lightbox');
  document.getElementById('lightboxClose')?.addEventListener('click', () => lightbox?.close());
  document.getElementById('lightboxPrev')?.addEventListener('click', () => {
    activeShotIndex = (activeShotIndex - 1 + SHOTS.length) % SHOTS.length;
    renderLightbox();
  });
  document.getElementById('lightboxNext')?.addEventListener('click', () => {
    activeShotIndex = (activeShotIndex + 1) % SHOTS.length;
    renderLightbox();
  });
  lightbox?.addEventListener('click', (e) => {
    if (e.target === lightbox) lightbox.close();
  });
  document.addEventListener('keydown', (e) => {
    if (!lightbox?.open) return;
    if (e.key === 'ArrowLeft') {
      activeShotIndex = (activeShotIndex - 1 + SHOTS.length) % SHOTS.length;
      renderLightbox();
    } else if (e.key === 'ArrowRight') {
      activeShotIndex = (activeShotIndex + 1) % SHOTS.length;
      renderLightbox();
    }
  });

  // Copy build command
  document.getElementById('copyBuildBtn')?.addEventListener('click', () => {
    const cmd = './gradlew testDebugUnitTest assembleDebug';
    const label = document.getElementById('copyBuildLabel');
    navigator.clipboard?.writeText(cmd).catch(() => {});
    if (label) {
      label.textContent = t('dl.copied');
      setTimeout(() => { label.textContent = t('dl.copyBtn'); }, 1800);
    }
  });

  // Optional GitHub latest release check (non-blocking)
  fetch('https://api.github.com/repos/semyqofu/exschool/releases/latest', {
    headers: { Accept: 'application/vnd.github+json' },
  })
    .then((res) => (res.ok ? res.json() : null))
    .then((data) => {
      if (!data || !data.tag_name) return;
      latestVersion = data.tag_name;
      document.querySelectorAll('[data-latest-version]').forEach((el) => {
        el.textContent = latestVersion;
      });
      const eyebrow = document.querySelector('[data-i18n="hero.eyebrow"]');
      if (eyebrow) eyebrow.innerHTML = t('hero.eyebrow');
      const apkAsset = Array.isArray(data.assets)
        ? data.assets.find((a) => a.name && a.name.endsWith('.apk'))
        : null;
      const dlBtn = document.getElementById('apkDownloadBtn');
      if (apkAsset?.browser_download_url && dlBtn) {
        dlBtn.href = apkAsset.browser_download_url;
      }
    })
    .catch(() => {});

  // Initial render
  applyI18n();
})();
