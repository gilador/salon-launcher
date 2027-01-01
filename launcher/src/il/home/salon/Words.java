package il.home.salon;

import java.util.List;
import java.util.Locale;

/**
 * Everything the launcher says, in each language it knows. It speaks the one chosen in the settings,
 * or else the first of the TV's languages that is here, or else English.
 *
 * To add a language: copy the English lines, translate them in the same order, and add it to lines(), CODES and NAMES.
 */
final class Words {
    /** On offer in the settings, after the TV's own; each is called by its own name. */
    static final String[] CODES = {"", "he", "en", "ar", "ru", "fr", "es", "de", "it", "pt"};
    private static final String[] NAMES = {"", "עברית", "English", "العربية", "Русский", "Français", "Español", "Deutsch", "Italiano", "Português"};
    private static final int COUNT = 11;

    final String language;
    /** The TV's own, so that an American and a British TV each write the date their way. */
    final Locale locale;
    /** Hebrew and Arabic: the row, the menus and the lists all start at the right. */
    final boolean rtl;

    /** Top menu: apps, HDMI, settings. */
    final String[] menu;
    /** Settings, as Ui.SET_ counts them. */
    final String[] settings;
    /** An app's small menu, as Ui counts it. */
    final String[] actions;
    /** As World counts the weather, and then snow. */
    final String[] weather;
    /** As Tour, Cities and Tour count them. */
    final String[] paces, cities, places;
    /** The small line under the row: place and country. */
    final String[] captions;
    final String noApp, noInput, noSettings, rowFull, lastPlace;
    final String credit, sources, hint, all, some, every, chosen, asTv;
    final String safeTitle, safeText, safeRetry, safeGoogle, safeApps;

    private Words(String language, Locale locale) {
        this.language = language;
        this.locale = locale;
        rtl = language.equals("he") || language.equals("ar");
        String[][] w = table(language);
        menu = w[0];
        settings = w[1];
        actions = w[2];
        weather = w[3];
        paces = w[4];
        cities = w[5];
        places = w[6];
        captions = w[7];
        noApp = w[8][0];
        noInput = w[8][1];
        noSettings = w[8][2];
        rowFull = w[8][3];
        lastPlace = w[8][4];
        credit = w[9][0];
        sources = w[9][1];
        hint = w[9][2];
        all = w[9][3];
        some = w[9][4];
        every = w[9][5];
        chosen = w[9][6];
        asTv = w[9][7];
        safeTitle = w[10][0];
        safeText = w[10][1];
        safeRetry = w[10][2];
        safeGoogle = w[10][3];
        safeApps = w[10][4];
    }

    /** Speaks the chosen language, or with none ("") the first of the TV's that is here. True when the words changed. */
    static boolean use(String chosen, List<Locale> tv) {
        Words was = now;
        String language = chosen != null && lines(chosen) != null ? chosen : null;
        Locale locale = null;
        for (Locale l : tv) {
            String code = code(l);
            if (language == null ? lines(code) == null : !code.equals(language)) continue;
            language = code;
            locale = l;
            break;
        }
        if (language == null) language = "en";
        if (locale == null) locale = new Locale(language);
        if (was.language.equals(language) && was.locale.equals(locale)) return false;
        now = new Words(language, locale);
        return true;
    }

    /** Java long called Hebrew "iw", and Android 9 still does. */
    private static String code(Locale l) {
        return l.getLanguage().equals("iw") ? "he" : l.getLanguage();
    }

    /** The names of the languages on offer, in the order of CODES. */
    String[] languages() {
        String[] s = NAMES.clone();
        s[0] = asTv;
        return s;
    }

    static String[][] table(String language) {
        String[] lines = lines(language);
        String[][] t = new String[COUNT][];
        for (int i = 0; i < COUNT; i++) t[i] = lines[i].split("\\|");
        return t;
    }

    private static String[] lines(String language) {
        switch (language) {
            case "en": return EN;
            case "he": return HE;
            case "fr": return FR;
            case "es": return ES;
            case "de": return DE;
            case "it": return IT;
            case "pt": return PT;
            case "ru": return RU;
            case "ar": return AR;
            default: return null;
        }
    }

    private static final String[] EN = {
            "All apps|HDMI|Settings",
            "TV settings|City for the weather|Background places|Change place every|Language",
            "Move|Remove from the row|Add to the row",
            "Clear|Cloudy|Rain|Storm|Snow",
            "5 minutes|10 minutes|15 minutes|30 minutes|1 hour|3 hours",
            "Tel Aviv|Jerusalem|Haifa|Rishon LeZion|Petah Tikva|Ashdod|Netanya|Beersheba|Holon|Herzliya|Modi'in|Ra'anana|Kfar Saba|Tiberias|Eilat",
            "The Alps|The pyramids|Paris|Mount Fuji|Santorini|New York|Norway|Venice|London|Jerusalem|Machu Picchu|Taj Mahal|Great Wall|Kilimanjaro|Rio|Sydney|Monument Valley|Ha Long|Holland",
            "The Alps, Switzerland|The pyramids of Giza, Egypt|Paris, France|Mount Fuji, Japan|Santorini, Greece|New York, United States|The fjords, Norway|Venice, Italy|London, United Kingdom|Jerusalem, Israel|Machu Picchu, Peru|Taj Mahal, India|The Great Wall, China|Kilimanjaro, Tanzania|Rio de Janeiro, Brazil|Sydney, Australia|Monument Valley, United States|Ha Long Bay, Vietnam|Windmills, Netherlands",
            "Couldn't open the app|Couldn't switch to this source|Couldn't open the settings|The row is full|At least one place has to stay",
            "Weather: Open-Meteo.com, CC BY 4.0 licence|TV sources|Hold OK to add or remove|All|%d of %d|%s|selected|As on the TV",
            "Safe mode|The usual screen failed several times in a row, so this plain one opened. Your apps work as usual|Try the usual screen again|Bring back Google's screen|Apps"};

    private static final String[] HE = {
            "כל האפליקציות|HDMI|הגדרות",
            "הגדרות הטלוויזיה|עיר למזג האוויר|מקומות ברקע|החלפת מקום|שפה",
            "הזזה|הסרה מהשורה|הוספה לשורה",
            "בהיר|מעונן|גשום|סוער|שלג",
            "5 דקות|10 דקות|15 דקות|חצי שעה|שעה|3 שעות",
            "תל אביב|ירושלים|חיפה|ראשון לציון|פתח תקווה|אשדוד|נתניה|באר שבע|חולון|הרצליה|מודיעין|רעננה|כפר סבא|טבריה|אילת",
            "האלפים|הפירמידות|פריז|הר פוג'י|סנטוריני|ניו יורק|נורווגיה|ונציה|לונדון|ירושלים|מאצ'ו פיצ'ו|טאג' מהאל|החומה בסין|קילימנג'רו|ריו|סידני|מוניומנט ואלי|הא לונג|הולנד",
            "האלפים, שווייץ|הפירמידות בגיזה, מצרים|פריז, צרפת|הר פוג'י, יפן|סנטוריני, יוון|ניו יורק, ארצות הברית|הפיורדים, נורווגיה|ונציה, איטליה|לונדון, בריטניה|ירושלים, ישראל|מאצ'ו פיצ'ו, פרו|טאג' מהאל, הודו|החומה הגדולה, סין|קילימנג'רו, טנזניה|ריו דה ז'ניירו, ברזיל|סידני, אוסטרליה|מוניומנט ואלי, ארצות הברית|מפרץ הא לונג, וייטנאם|טחנות הרוח, הולנד",
            "לא הצלחנו לפתוח את האפליקציה|לא הצלחנו לעבור למקור הזה|לא הצלחנו לפתוח את ההגדרות|השורה מלאה|צריך להשאיר לפחות מקום אחד",
            "מזג אוויר: Open-Meteo.com, רישיון CC BY 4.0|מקורות הטלוויזיה|לחיצה ארוכה על OK להוספה או הסרה|כולם|%d מתוך %d|כל %s|נבחר|כמו בטלוויזיה",
            "מצב חירום|המסך הרגיל נתקל בתקלה כמה פעמים ברצף, ולכן נפתח מסך פשוט. האפליקציות עובדות כרגיל|לנסות שוב את המסך הרגיל|החזרת המסך של Google|אפליקציות"};

    private static final String[] FR = {
            "Toutes les applications|HDMI|Paramètres",
            "Paramètres du téléviseur|Ville pour la météo|Lieux en arrière-plan|Fréquence de changement|Langue",
            "Déplacer|Retirer de la rangée|Ajouter à la rangée",
            "Dégagé|Nuageux|Pluie|Orage|Neige",
            "5 minutes|10 minutes|15 minutes|30 minutes|1 heure|3 heures",
            "Tel-Aviv|Jérusalem|Haïfa|Rishon LeZion|Petah Tikva|Ashdod|Netanya|Beer-Sheva|Holon|Herzliya|Modiin|Raanana|Kfar Saba|Tibériade|Eilat",
            "Les Alpes|Les pyramides|Paris|Mont Fuji|Santorin|New York|Norvège|Venise|Londres|Jérusalem|Machu Picchu|Taj Mahal|Grande Muraille|Kilimandjaro|Rio|Sydney|Monument Valley|Ha Long|Hollande",
            "Les Alpes, Suisse|Les pyramides de Gizeh, Égypte|Paris, France|Mont Fuji, Japon|Santorin, Grèce|New York, États-Unis|Les fjords, Norvège|Venise, Italie|Londres, Royaume-Uni|Jérusalem, Israël|Machu Picchu, Pérou|Taj Mahal, Inde|La Grande Muraille, Chine|Kilimandjaro, Tanzanie|Rio de Janeiro, Brésil|Sydney, Australie|Monument Valley, États-Unis|Baie d'Ha Long, Vietnam|Les moulins, Pays-Bas",
            "Impossible d'ouvrir l'application|Impossible de passer à cette source|Impossible d'ouvrir les paramètres|La rangée est pleine|Il faut garder au moins un lieu",
            "Météo : Open-Meteo.com, licence CC BY 4.0|Sources du téléviseur|Appui long sur OK pour ajouter ou retirer|Tous|%d sur %d|%s|sélectionné|Celle du téléviseur",
            "Mode sans échec|L'écran habituel a échoué plusieurs fois de suite, cet écran simple s'est donc ouvert. Vos applications fonctionnent normalement|Réessayer l'écran habituel|Rétablir l'écran de Google|Applications"};

    private static final String[] ES = {
            "Todas las aplicaciones|HDMI|Ajustes",
            "Ajustes del televisor|Ciudad para el tiempo|Lugares de fondo|Cambiar de lugar cada|Idioma",
            "Mover|Quitar de la fila|Añadir a la fila",
            "Despejado|Nublado|Lluvia|Tormenta|Nieve",
            "5 minutos|10 minutos|15 minutos|30 minutos|1 hora|3 horas",
            "Tel Aviv|Jerusalén|Haifa|Rishon LeZion|Petah Tikva|Ashdod|Netanya|Beerseba|Holon|Herzliya|Modiin|Raanana|Kfar Saba|Tiberíades|Eilat",
            "Los Alpes|Las pirámides|París|Monte Fuji|Santorini|Nueva York|Noruega|Venecia|Londres|Jerusalén|Machu Picchu|Taj Mahal|Gran Muralla|Kilimanjaro|Río|Sídney|Monument Valley|Ha Long|Holanda",
            "Los Alpes, Suiza|Las pirámides de Guiza, Egipto|París, Francia|Monte Fuji, Japón|Santorini, Grecia|Nueva York, Estados Unidos|Los fiordos, Noruega|Venecia, Italia|Londres, Reino Unido|Jerusalén, Israel|Machu Picchu, Perú|Taj Mahal, India|La Gran Muralla, China|Kilimanjaro, Tanzania|Río de Janeiro, Brasil|Sídney, Australia|Monument Valley, Estados Unidos|Bahía de Ha Long, Vietnam|Los molinos, Países Bajos",
            "No se pudo abrir la aplicación|No se pudo cambiar a esta fuente|No se pudieron abrir los ajustes|La fila está llena|Debe quedar al menos un lugar",
            "Tiempo: Open-Meteo.com, licencia CC BY 4.0|Fuentes del televisor|Mantén pulsado OK para añadir o quitar|Todos|%d de %d|%s|seleccionado|El del televisor",
            "Modo seguro|La pantalla habitual falló varias veces seguidas, así que se abrió esta más sencilla. Tus aplicaciones funcionan con normalidad|Probar otra vez la pantalla habitual|Volver a la pantalla de Google|Aplicaciones"};

    private static final String[] DE = {
            "Alle Apps|HDMI|Einstellungen",
            "TV-Einstellungen|Stadt für das Wetter|Orte im Hintergrund|Ort wechseln alle|Sprache",
            "Verschieben|Aus der Reihe entfernen|Zur Reihe hinzufügen",
            "Klar|Bewölkt|Regen|Sturm|Schnee",
            "5 Minuten|10 Minuten|15 Minuten|30 Minuten|60 Minuten|3 Stunden",
            "Tel Aviv|Jerusalem|Haifa|Rischon LeZion|Petach Tikwa|Aschdod|Netanja|Be'er Scheva|Cholon|Herzlia|Modi'in|Ra'anana|Kfar Saba|Tiberias|Eilat",
            "Die Alpen|Die Pyramiden|Paris|Fuji|Santorin|New York|Norwegen|Venedig|London|Jerusalem|Machu Picchu|Taj Mahal|Große Mauer|Kilimandscharo|Rio|Sydney|Monument Valley|Ha Long|Holland",
            "Die Alpen, Schweiz|Pyramiden von Gizeh, Ägypten|Paris, Frankreich|Fuji, Japan|Santorin, Griechenland|New York, USA|Die Fjorde, Norwegen|Venedig, Italien|London, Vereinigtes Königreich|Jerusalem, Israel|Machu Picchu, Peru|Taj Mahal, Indien|Chinesische Mauer, China|Kilimandscharo, Tansania|Rio de Janeiro, Brasilien|Sydney, Australien|Monument Valley, USA|Halong-Bucht, Vietnam|Windmühlen, Niederlande",
            "Die App konnte nicht geöffnet werden|Der Wechsel zu dieser Quelle ist fehlgeschlagen|Die Einstellungen konnten nicht geöffnet werden|Die Reihe ist voll|Mindestens ein Ort muss bleiben",
            "Wetter: Open-Meteo.com, Lizenz CC BY 4.0|TV-Quellen|OK gedrückt halten zum Hinzufügen oder Entfernen|Alle|%d von %d|%s|ausgewählt|Wie der Fernseher",
            "Abgesicherter Modus|Der normale Bildschirm ist mehrmals hintereinander abgestürzt, daher wurde dieser einfache geöffnet. Deine Apps funktionieren wie gewohnt|Normalen Bildschirm erneut versuchen|Google-Startbildschirm zurückholen|Apps"};

    private static final String[] IT = {
            "Tutte le app|HDMI|Impostazioni",
            "Impostazioni della TV|Città per il meteo|Luoghi sullo sfondo|Cambia luogo ogni|Lingua",
            "Sposta|Rimuovi dalla riga|Aggiungi alla riga",
            "Sereno|Nuvoloso|Pioggia|Temporale|Neve",
            "5 minuti|10 minuti|15 minuti|30 minuti|60 minuti|3 ore",
            "Tel Aviv|Gerusalemme|Haifa|Rishon LeZion|Petah Tikva|Ashdod|Netanya|Be'er Sheva|Holon|Herzliya|Modiin|Ra'anana|Kfar Saba|Tiberiade|Eilat",
            "Le Alpi|Le piramidi|Parigi|Monte Fuji|Santorini|New York|Norvegia|Venezia|Londra|Gerusalemme|Machu Picchu|Taj Mahal|Grande Muraglia|Kilimangiaro|Rio|Sydney|Monument Valley|Ha Long|Olanda",
            "Le Alpi, Svizzera|Le piramidi di Giza, Egitto|Parigi, Francia|Monte Fuji, Giappone|Santorini, Grecia|New York, Stati Uniti|I fiordi, Norvegia|Venezia, Italia|Londra, Regno Unito|Gerusalemme, Israele|Machu Picchu, Perù|Taj Mahal, India|La Grande Muraglia, Cina|Kilimangiaro, Tanzania|Rio de Janeiro, Brasile|Sydney, Australia|Monument Valley, Stati Uniti|Baia di Ha Long, Vietnam|I mulini, Paesi Bassi",
            "Impossibile aprire l'app|Impossibile passare a questa sorgente|Impossibile aprire le impostazioni|La riga è piena|Deve restare almeno un luogo",
            "Meteo: Open-Meteo.com, licenza CC BY 4.0|Sorgenti della TV|Tieni premuto OK per aggiungere o rimuovere|Tutti|%d su %d|%s|selezionato|Quella della TV",
            "Modalità provvisoria|La schermata abituale non ha funzionato più volte di seguito, quindi si è aperta questa più semplice. Le app funzionano normalmente|Riprova la schermata abituale|Ripristina la schermata di Google|App"};

    private static final String[] PT = {
            "Todos os apps|HDMI|Configurações",
            "Configurações da TV|Cidade para o clima|Lugares ao fundo|Mudar de lugar a cada|Idioma",
            "Mover|Remover da fileira|Adicionar à fileira",
            "Limpo|Nublado|Chuva|Tempestade|Neve",
            "5 minutos|10 minutos|15 minutos|30 minutos|1 hora|3 horas",
            "Tel Aviv|Jerusalém|Haifa|Rishon LeZion|Petah Tikva|Ashdod|Netanya|Berseba|Holon|Herzliya|Modiin|Raanana|Kfar Saba|Tiberíades|Eilat",
            "Os Alpes|As pirâmides|Paris|Monte Fuji|Santorini|Nova York|Noruega|Veneza|Londres|Jerusalém|Machu Picchu|Taj Mahal|Grande Muralha|Kilimanjaro|Rio|Sydney|Monument Valley|Ha Long|Holanda",
            "Os Alpes, Suíça|As pirâmides de Gizé, Egito|Paris, França|Monte Fuji, Japão|Santorini, Grécia|Nova York, Estados Unidos|Os fiordes, Noruega|Veneza, Itália|Londres, Reino Unido|Jerusalém, Israel|Machu Picchu, Peru|Taj Mahal, Índia|A Grande Muralha, China|Kilimanjaro, Tanzânia|Rio de Janeiro, Brasil|Sydney, Austrália|Monument Valley, Estados Unidos|Baía de Ha Long, Vietnã|Os moinhos, Países Baixos",
            "Não foi possível abrir o app|Não foi possível mudar para esta fonte|Não foi possível abrir as configurações|A fileira está cheia|É preciso manter pelo menos um lugar",
            "Clima: Open-Meteo.com, licença CC BY 4.0|Fontes da TV|Segure OK para adicionar ou remover|Todos|%d de %d|%s|selecionado|O mesmo da TV",
            "Modo de segurança|A tela habitual falhou várias vezes seguidas, por isso esta mais simples foi aberta. Seus apps funcionam normalmente|Tentar de novo a tela habitual|Voltar à tela do Google|Apps"};

    private static final String[] RU = {
            "Все приложения|HDMI|Настройки",
            "Настройки телевизора|Город для погоды|Места на фоне|Интервал смены|Язык",
            "Переместить|Убрать из ряда|Добавить в ряд",
            "Ясно|Облачно|Дождь|Гроза|Снег",
            "5 минут|10 минут|15 минут|30 минут|1 час|3 часа",
            "Тель-Авив|Иерусалим|Хайфа|Ришон-ле-Цион|Петах-Тиква|Ашдод|Нетания|Беэр-Шева|Холон|Герцлия|Модиин|Раанана|Кфар-Сава|Тверия|Эйлат",
            "Альпы|Пирамиды|Париж|Фудзи|Санторини|Нью-Йорк|Норвегия|Венеция|Лондон|Иерусалим|Мачу-Пикчу|Тадж-Махал|Китайская стена|Килиманджаро|Рио|Сидней|Монументы|Халонг|Голландия",
            "Альпы, Швейцария|Пирамиды Гизы, Египет|Париж, Франция|Фудзи, Япония|Санторини, Греция|Нью-Йорк, США|Фьорды, Норвегия|Венеция, Италия|Лондон, Великобритания|Иерусалим, Израиль|Мачу-Пикчу, Перу|Тадж-Махал, Индия|Великая стена, Китай|Килиманджаро, Танзания|Рио-де-Жанейро, Бразилия|Сидней, Австралия|Долина монументов, США|Бухта Халонг, Вьетнам|Мельницы, Нидерланды",
            "Не удалось открыть приложение|Не удалось переключиться на этот источник|Не удалось открыть настройки|Ряд заполнен|Должно остаться хотя бы одно место",
            "Погода: Open-Meteo.com, лицензия CC BY 4.0|Источники телевизора|Удерживайте OK, чтобы добавить или убрать|Все|%d из %d|%s|выбрано|Как в телевизоре",
            "Безопасный режим|Обычный экран несколько раз подряд дал сбой, поэтому открылся этот простой. Приложения работают как обычно|Попробовать обычный экран снова|Вернуть экран Google|Приложения"};

    private static final String[] AR = {
            "كل التطبيقات|HDMI|الإعدادات",
            "إعدادات التلفزيون|مدينة الطقس|أماكن الخلفية|تغيير المكان|اللغة",
            "نقل|إزالة من الصف|إضافة إلى الصف",
            "صافٍ|غائم|ممطر|عاصف|ثلج",
            "5 دقائق|10 دقائق|15 دقيقة|30 دقيقة|ساعة|3 ساعات",
            "تل أبيب|القدس|حيفا|ريشون لتسيون|بيتح تكفا|أشدود|نتانيا|بئر السبع|حولون|هرتسليا|موديعين|رعنانا|كفار سابا|طبريا|إيلات",
            "جبال الألب|الأهرامات|باريس|جبل فوجي|سانتوريني|نيويورك|النرويج|البندقية|لندن|القدس|ماتشو بيتشو|تاج محل|سور الصين|كليمنجارو|ريو|سيدني|وادي النصب|ها لونغ|هولندا",
            "جبال الألب، سويسرا|أهرامات الجيزة، مصر|باريس، فرنسا|جبل فوجي، اليابان|سانتوريني، اليونان|نيويورك، الولايات المتحدة|المضايق، النرويج|البندقية، إيطاليا|لندن، المملكة المتحدة|القدس، إسرائيل|ماتشو بيتشو، بيرو|تاج محل، الهند|السور العظيم، الصين|كليمنجارو، تنزانيا|ريو دي جانيرو، البرازيل|سيدني، أستراليا|وادي النصب، الولايات المتحدة|خليج ها لونغ، فيتنام|طواحين الهواء، هولندا",
            "تعذّر فتح التطبيق|تعذّر الانتقال إلى هذا المصدر|تعذّر فتح الإعدادات|الصف ممتلئ|يجب أن يبقى مكان واحد على الأقل",
            "الطقس: Open-Meteo.com، رخصة CC BY 4.0|مصادر التلفزيون|اضغط مطولًا على OK للإضافة أو الإزالة|الكل|%d من %d|كل %s|محدد|لغة التلفزيون",
            "الوضع الآمن|تعطلت الشاشة المعتادة عدة مرات متتالية، ففُتحت هذه الشاشة البسيطة. تعمل تطبيقاتك كالمعتاد|جرّب الشاشة المعتادة مجددًا|استعادة شاشة Google|التطبيقات"};

    /** What is spoken now. Last in the class, because it needs the tables above. */
    static Words now = new Words("en", Locale.ENGLISH);
}
