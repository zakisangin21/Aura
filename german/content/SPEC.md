# DeutschYar (آلمانی‌یار) course content spec

We are writing a 13-month STANDARD GERMAN course (Hochdeutsch as used in SWITZERLAND) for PERSIAN speakers (A1 -> B1).
40 units x 10 days = 400 days. Each unit has 9 CONTENT days (you write these) + 1 review day (the app generates it).
Every day is ONE short daily lesson: 7 new words, 3 new phrases, 1 short Persian note.
The learner lives in / is moving to Switzerland: teach standard written German (what is taught in schools and
exams, what the phone's voice can read aloud) and weave in SWISS USAGE and culture. NOT the Mundart dialect.

## Swiss conventions (important, follow strictly)
- Swiss spelling: NEVER write the letter "ß". Always "ss" (Strasse, heissen, gross, Fuss, weiss, schliessen, Grüsse).
- Use Swiss-standard vocabulary where it is the everyday word in Switzerland, and say so in a note: das Velo (bike),
  das Billett (ticket, also: die Fahrkarte), der Perron (platform; also das Gleis), das Trottoir (pavement),
  der Franken / der Rappen (currency), der Zmittag/Znacht/Znüni are Mundart -> teach das Mittagessen/Abendessen/Znüni only in a cultural note,
  das Natel (old) vs das Handy, parkieren (to park), der Glace (ice cream, die Glace), das Morgenessen (breakfast also das Frühstück),
  "Grüezi" (formal hello, standard-ish), "Merci" is used, "Uf Wiederluege" is Mundart -> note only; "Auf Wiedersehen" is standard.
  Prefer the Standard form as the W entry and mention the Swiss variant in the note or as its own W on a day about Switzerland.
- Cultural notes should mention real Swiss life: cantons and the four national languages, SBB/Halbtax, Migros/Coop,
  Kehrichtsack/Recycling, Ruhezeiten (quiet hours), Gemeinde, Krankenkasse, Lehre (apprenticeship), 1. August,
  Fasnacht, Käse/Schokolade, Berge/Seen, Zürich/Bern/Basel/Genf, Volksabstimmung. Also mention Iran where it helps (e.g. comparisons).

## File format (UTF-8, one record per line, fields separated by |)

    @unit|<n>|<Persian title>|<Persian one-line subtitle>|<one emoji>|<A1 or A2 or B1>
    @day|<short Persian title of the day>
    N|<Persian note: 1-3 sentences, 15-320 chars: a grammar tip, pronunciation tip or cultural note tied to today's items>
    W|<German word>|<Persian meaning>
    W|...            (7 per day; 6-8 allowed)
    P|<German phrase>|<Persian translation>
    P|...            (3 per day; 2-4 allowed)

A unit = one @unit line, then exactly 9 blocks of: @day, N, 7x W, 3x P.
Do not write any other lines (no comments, no blank lines needed).

### Rules for W (words)
- Nouns WITH their article in the nominative: "der Tisch", "die Frau", "das Kind". (Never a bare noun.) Plural forms
  may be mentioned in the Persian note or inside the Persian meaning is NOT needed. Verbs in infinitive ("lernen",
  "aufstehen"). Adjectives in basic form ("gross"). Conjugated forms are allowed as entries on conjugation days
  ("ich bin", "du bist").
- Capitalise nouns (German rule) and proper nouns; everything else lowercase; article lowercase ("der Tisch").
- Multi-word entries are fine ("zu Hause", "es gibt").
- NO punctuation characters inside W at all (no . , ? ! ; : ( ) ... " „ “ ). Hyphens and apostrophes are fine.
- Persian meaning: short and natural. Add a disambiguating hint in parentheses when needed: (مرد) (زن) (رسمی) (دوستانه) (جمع).
- All Persian meanings must be DIFFERENT from each other inside the same unit (they are used as multiple-choice
  distractors). Near-synonyms need a distinguishing hint.
- A given German entry (exact text, case-sensitive) may appear as a W only ONCE in the entire course, and as a P only once.

### Rules for P (phrases / sentences)
- Natural, correct, everyday German that a native would really say. A COMPLETE phrase or sentence.
- NO punctuation inside the German at all: no . , ? ! ; : „ “ ” « » " ( ) ... Use the plain straight apostrophe ' if ever.
  Because commas are not allowed, avoid sentences that REQUIRE a comma until B1 (subordinate clauses with weil/dass/wenn:
  at B1 you may write them without the comma, the app note will say German normally puts one).
- Capitalise the first word and the nouns. Tokens are split on single spaces and the learner assembles them from word
  tiles, so one space between words, no double spaces.
- Length: A1 = 2-6 words, A2 = 4-8 words, B1 = 6-11 words.
- Prefer phrases that REUSE the day's new words plus words learned earlier. Avoid very rare words the learner never saw.
- The Persian translation must lead to exactly ONE German answer: the learner reads the Persian and builds the German.
  German word order is flexible, so ALWAYS use the plain "canonical" order (subject first for statements, or the
  natural adverb-first order only when the Persian makes it obvious), avoid sentences with two equally natural German
  renderings, resolve du/Sie with hints (دوستانه) (رسمی), and gender with (مرد) (زن). Use names like Ali, Sara, Anna, Paul,
  Lukas, Mina. No real famous people.
- Persian translations must be different from each other inside the same unit.
- Persian punctuation (؟ ،) is allowed in the Persian part. Never use the | character inside any field.

### Rules for N (note)
- Persian, friendly, accurate, concise. Explain ONE thing the learner needs today (article gender hint, a case rule,
  verb position, a pronunciation trap such as ch/sch/ü/ö/ei/ie, a Swiss cultural point). German examples inline are OK.

### Pedagogy
- Progressive: each day builds on earlier days. Day 1 of a unit introduces core vocabulary; days 2-8 widen it and add
  grammar-in-use; day 9 consolidates (mini conversation style phrases).
- ONE coherent mini-topic per day (title in Persian in the @day line).
- Level discipline: A1 = Präsens, nominative + accusative basics, sein/haben/modals, simple word order; A2 = Perfekt,
  Dativ, Präteritum of sein/haben, adjective endings, comparison, werden; B1 = Präteritum, Konjunktiv II, Nebensätze,
  Relativsätze, Passiv, connectors, abstract vocabulary.
- Spread new words: each word appears as a W only ONCE in the entire course. Basic function words (hallo, danke,
  bitte, ja, nein, ich, du, sein, haben ...) belong to units 1-3.
- Double-check German spelling (ss not ß!), capitalization, article gender, verb conjugations and word order.
  Double-check that the Persian is accurate and natural (not a word-for-word calque), with correct half-spaces (نیم‌فاصله).

## Units (global plan)
| n | level | title | emoji | focus |
|1|A1|سلام و احوال‌پرسی|👋|Hallo/Grüezi/Guten Tag, du vs Sie, wie geht's, bitte/danke, goodbyes, classroom survival (Ich verstehe nicht, Noch einmal bitte), alphabet and pronunciation basics|
|2|A1|معرفی خود|🙋|personal pronouns, sein, heissen, kommen aus, countries/nationalities/languages (Swiss national languages), professions, buchstabieren, wohnen, W-questions|
|3|A1|اعداد و سن|🔢|numbers 0-1000, haben, age, phone numbers, Franken and Rappen, prices, quantities, Wie viel kostet|
|4|A1|خوراکی و نوشیدنی|🥐|food and drinks, der/die/das and ein/eine, accusative basics (ich nehme einen Kaffee), möchten, essen/trinken, mögen, Swiss foods|
|5|A1|خانواده و دوستان|👨‍👩‍👧|family, possessives mein/dein/sein/ihr, describing people, relationships, plural of nouns|
|6|A1|رنگ‌ها و توصیف|🎨|adjectives (predicate), colours, appearance, personality, sehr/zu/ziemlich, aber/und/oder|
|7|A1|روزها، ماه‌ها و ساعت|📅|days, months, seasons, dates, telling the time (Swiss: Viertel nach, halb), parts of the day, wann/um wie viel Uhr|
|8|A1|شهر و آدرس|🏙|places in town, wo/wohin, in/auf/an basics, links/rechts/geradeaus, asking directions, Swiss towns|
|9|A1|خانه و اتاق‌ها|🏠|rooms, furniture, es gibt, wohnen, renting (Wohnung, 3½-Zimmer, Miete, Nebenkosten), describing a home|
|10|A1|فعل‌های منظم|✍️|regular verbs in all persons, nicht and kein, yes/no questions, word order, common daily actions|
|11|A1|خرید و لباس|🛍|clothes, sizes, shopping dialogues (Migros/Coop), dieser/diese/dieses, kosten, payment (Karte, bar, TWINT)|
|12|A1|رستوران و کافه|☕|ordering, menu, restaurant dialogues, bestellen, die Rechnung, Trinkgeld, dietary preferences (halal, vegetarisch)|
|13|A1|بدن و سلامت|🩺|body parts, weh tun, pharmacy (Apotheke), simple symptoms, doctor visit, Krankenkasse|
|14|A1|روزمرگی|🌅|daily routine, separable verbs (aufstehen, einkaufen), reflexive basics, frequency adverbs, weekend plans|
|15|A2|فعل‌های قوی و کمکی|🔑|modal verbs können/müssen/wollen/dürfen/sollen/möchten, strong verbs with vowel change (fahren, essen, sehen, nehmen, lesen, sprechen)|
|16|A2|حمل‌ونقل و سفر|🚆|SBB, Billett, Halbtax, Perron/Gleis, Tram, Velo, airport, tickets, delays|
|17|A2|هتل و گردشگری|🏨|hotel, reservations, sightseeing, museums, mountains and lakes, asking for information, polite complaints|
|18|A2|آب‌وهوا و طبیعت|⛅|weather, seasons and activities, Alps, nature, animals, plants|
|19|A2|کار و شغل|💼|jobs, workplace, office objects, schedules, simple meetings, phone calls, Swiss work life|
|20|A2|تحصیل|🎓|school, Lehre/apprenticeship, university (ETH), subjects, exams, learning languages|
|21|A2|گذشته (۱): Perfekt با haben|⏪|Perfekt with haben, Partizip II (regular ge-t, strong ge-en), time markers (gestern, letzte Woche)|
|22|A2|گذشته (۲): Perfekt با sein|↩️|Perfekt with sein, separable/inseparable participles, reflexive verbs in the past, Präteritum of sein/haben and modals|
|23|A2|آینده|🔮|Präsens for future, werden + Infinitiv, plans, predictions, wenn-clauses introduction|
|24|A2|صفت‌ها و مقایسه|⚖️|adjective endings (nom/akk), Komparativ, Superlativ, so ... wie, als, besser/lieber/am liebsten|
|25|A2|حالت مفعولی و رایی|🧩|accusative and dative, personal pronouns, prepositions with Akk/Dat, Wechselpräpositionen, imperative|
|26|A2|سرگرمی و ورزش|⚽|hobbies, sports (Skifahren, Wandern, Jassen), music, cinema, books, invitations|
|27|A2|فناوری و ارتباطات|📱|phone, internet, email, social media, devices, problems and solutions|
|28|A2|جشن‌ها و فرهنگ|🎉|celebrations and traditions in Switzerland (1. August, Fasnacht, Chlaus) and Iran (Nowruz, Yalda), gifts, invitations, wishes|
|29|B1|گذشته‌ی ساده (Präteritum)|📖|Präteritum regular and irregular, descriptions in the past, childhood memories|
|30|B1|روایت گذشته|🕰|Perfekt vs Präteritum, Plusquamperfekt, storytelling connectors (dann, plötzlich, danach), fairy tales|
|31|B1|وجه شرطی (Konjunktiv II)|💭|hätte/wäre/würde, polite requests, advice, hypotheses, wishes|
|32|B1|جمله‌های وابسته|⚡|weil, dass, wenn, obwohl, damit, ob, als: verb-final word order|
|33|B1|جمله‌های موصولی|🔗|relative clauses der/die/das, Infinitiv mit zu, Pronomenadverbien (darauf, davon), combining sentences|
|34|B1|نظر و بحث|🗣|giving opinions, agreeing/disagreeing, connectors (deshalb, trotzdem, einerseits/andererseits), debate vocabulary|
|35|B1|اخبار و جامعه|📰|news, Swiss politics (Volksabstimmung, Kanton, Gemeinde), economy, society, media, Passiv|
|36|B1|شهر و محیط‌زیست|🌍|environment, ecology, climate, recycling (Swiss recycling culture), city life and its problems|
|37|B1|احساسات و روابط|❤️|feelings, relationships, conflicts, friendship, love, advice, reflexive verbs|
|38|B1|سلامت و سبک زندگی|🏃|lifestyle, nutrition, sport, sleep, stress, healthcare, appointments|
|39|B1|کار حرفه‌ای|📝|CV, job interview, formal emails and letters, professional skills, negotiation, workplace German|
|40|B1|اصطلاحات و جمع‌بندی|🏁|idioms, proverbs, Helvetismen (Swiss words), Mundart vs Hochdeutsch intro, travel stories, final mixed practice|

## Self-check
Run:  python3 /home/claude/DeutschYar/content/validate.py <your file>
Fix every reported error before you finish. (Duplicates against OTHER authors' files cannot be seen by you; to minimise
them stay strictly inside your units' topics and prefer specific, topic-rich vocabulary over generic words.)

## Example (unit 1, one day)
@unit|1|سلام و احوال‌پرسی|اولین کلمه‌هایی که هر روز لازم داری|👋|A1
@day|سلام و خداحافظی
N|در سوئیس بیشتر «Grüezi» می‌شنوی که لهجه‌ی محلی است؛ در آلمانی استاندارد «Guten Tag» می‌گوییم. «Hallo» بین همه کار می‌کند.
W|Hallo|سلام (دوستانه)
W|Guten Tag|روز بخیر
W|Guten Morgen|صبح بخیر
W|Guten Abend|عصر بخیر
W|Auf Wiedersehen|خداحافظ (رسمی)
W|Tschüss|خداحافظ (دوستانه)
W|bis bald|به زودی می‌بینمت
P|Guten Tag Frau Müller|روز بخیر خانم مولر
P|Hallo wie geht es dir|سلام حالت چطور است؟
P|Auf Wiedersehen und bis bald|خداحافظ و به زودی می‌بینیم
