# FranceYar course content spec

We are writing a 13-month French course for PERSIAN speakers (A1 -> B1). 40 units x 10 days = 400 days.
Each unit has 9 CONTENT days (you write these) + 1 review day (the app generates it automatically).
Every day is ONE short daily lesson: 7 new words, 3 new phrases, 1 short Persian note.

## File format (UTF-8, one record per line, fields separated by |)

    @unit|<n>|<Persian title>|<Persian one-line subtitle>|<one emoji>|<A1 or A2 or B1>
    @day|<short Persian title of the day>
    N|<Persian note: 1-3 sentences, max 300 chars: a grammar tip, pronunciation tip or cultural note tied to today's items>
    W|<French word>|<Persian meaning>
    W|...            (7 per day; 6-8 allowed)
    P|<French phrase>|<Persian translation>
    P|...            (3 per day; 2-4 allowed)

A unit = one @unit line, then exactly 9 blocks of: @day, N, 7x W, 3x P.
Do not write any other lines (no comments, no blank lines needed).

### Rules for W (words)
- Nouns WITH article: "le pain", "la maison", "l'école", "les ciseaux". Verbs in infinitive. Adjectives masculine singular
  (if the feminine is irregular/important add it in the Persian meaning, e.g. "(مؤنث: belle)" - keep short).
- Lowercase except proper nouns. Multi-word entries are fine ("avoir faim", "tout de suite").
- Persian meaning: short and natural, 1-3 words ideally. Add a disambiguating hint in parentheses when needed:
  (مرد) (زن) (رسمی) (دوستانه) (جمع) (فعل) (صفت).
- All Persian meanings must be DIFFERENT from each other inside the same unit (they are used as multiple-choice
  distractors; two identical meanings would make a question ambiguous). Likewise two different French words must
  never share the same Persian text. If two French words are near-synonyms, add a distinguishing hint.

### Rules for P (phrases / sentences)
- Natural, correct, everyday French that a native would really say. Must be a COMPLETE phrase or sentence.
- NO punctuation inside the French at all: no . , ? ! ; : « » " ( ) ... (apostrophes ' and hyphens - are fine,
  they stay inside a word: "j'ai", "allez-vous", "est-ce"). Use the plain straight apostrophe ' (never the curly one).
- Capitalise the first word and proper names. Tokens are split on single spaces and the learner assembles them from
  word tiles, so keep one space between words, no double spaces.
- Length: A1 = 2-6 words, A2 = 4-8 words, B1 = 6-11 words.
- Prefer phrases that REUSE the day's new words plus words learned earlier. Avoid very rare words the learner never saw.
- The Persian translation must lead to exactly ONE French answer: the learner reads the Persian and builds the French.
  So resolve ambiguity with hints in parentheses: (مرد) (زن) (رسمی) (دوستانه) (جمع), and avoid sentences that have
  two equally natural French renderings. Do not use names of real famous people. Use names like Ali, Sara, Marie, Paul, Léa.
- Persian translations must be different from each other inside the same unit.
- Persian punctuation (؟ ،) is allowed in the Persian part. Never use the | character inside any field.

### Rules for N (note)
- Persian, friendly, accurate, concise. Explain ONE thing the learner needs today (article gender hint, an agreement
  rule, how a verb ends, a pronunciation trap, a cultural point France/Iran). Examples in French inline are OK
  (separate them with spaces; do not use the | character).

### Pedagogy
- Progressive: each day builds on previous days of the same unit and on earlier units. Day 1 of a unit introduces the
  core vocabulary; days 2-8 widen it and add grammar-in-use; day 9 consolidates (mini conversation style phrases).
- A day has ONE coherent mini-topic (title it in Persian in the @day line, e.g. "در نانوایی", "ساعت چند است؟").
- Level discipline: A1 units use present tense and very common words; A2 adds past/future/pronouns; B1 adds
  imparfait, conditional, subjunctive, relative pronouns, connectors and abstract vocabulary.
- Spread new words: each word appears as a W only ONCE in the entire course (avoid repeating a word that an earlier
  unit would obviously have taught: bonjour, merci, oui, non, je, tu, être, avoir ... belong to units 1-3).
- Double-check French spelling, accents, gender of nouns, verb conjugations and agreement. Double-check that the Persian
  is accurate and natural (not word-for-word calque), written with correct half-spaces (نیم‌فاصله) e.g. «می‌خواهم».

## Units (global plan)
| n | level | title | emoji | focus |
|1|A1|سلام و احوال‌پرسی|👋|greetings, polite phrases, yes/no, goodbyes, tu vs vous, classroom survival phrases (je ne comprends pas, répétez)|
|2|A1|معرفی خود|🙋|subject pronouns, être, s'appeler, countries and nationalities, languages, simple professions, spelling your name|
|3|A1|اعداد و سن|🔢|numbers 0-100, avoir, age, phone numbers, euros and prices, quantities|
|4|A1|خوراکی و نوشیدنی|🥐|food and drinks, articles le/la/les/un/une/des, du/de la (partitive), j'aime/je préfère/je voudrais|
|5|A1|خانواده و دوستان|👨‍👩‍👧|family, possessives mon/ma/mes etc., describing people, relationships|
|6|A1|رنگ‌ها و توصیف|🎨|adjectives and agreement, colours, appearance, personality, c'est/il est, très/trop/assez|
|7|A1|روزها، ماه‌ها و ساعت|📅|days, months, seasons, dates, telling the time, parts of day, quand/à quelle heure|
|8|A1|شهر و آدرس|🏙|places in town, où est, prepositions of place, aller, au/à la/aux, directions|
|9|A1|خانه و اتاق‌ها|🏠|rooms, furniture, appliances, il y a, prepositions, describing a home, renting basics|
|10|A1|فعل‌های گروه اول|✍️|regular -er verbs in all persons, negation ne...pas, questions with est-ce que, common daily actions|
|11|A1|خرید و لباس|🛍|clothes, sizes, shopping dialogues, ce/cet/cette/ces, combien, payment|
|12|A1|رستوران و کافه|☕|ordering, menu, restaurant dialogues, boire/prendre/manger, polite requests, the bill, dietary preferences|
|13|A1|بدن و سلامت|🩺|body parts, avoir mal à, pharmacy, simple symptoms, il faut, seeing a doctor|
|14|A1|روزمرگی|🌅|daily routine, frequency adverbs, time expressions, weekend plans, A1 grammar revision in mini-stories|
|15|A2|فعل‌های مهم بی‌قاعده|🔑|present of être/avoir/aller/faire/prendre/venir/pouvoir/vouloir/devoir/savoir, -ir verbs, modal + infinitive|
|16|A2|حمل‌ونقل و سفر|🚆|transport, tickets, stations, airport, travel phrases, booking|
|17|A2|هتل و گردشگری|🏨|hotel, reservations, sightseeing, museums, asking for information, polite complaints|
|18|A2|آب‌وهوا و طبیعت|⛅|weather, seasons and activities, nature, animals, il fait / il pleut|
|19|A2|کار و شغل|💼|jobs, workplace, office objects, schedules, simple meetings, phone calls|
|20|A2|تحصیل|🎓|school and university, subjects, exams, learning languages|
|21|A2|گذشته (۱): passé composé|⏪|passé composé with avoir, regular and irregular past participles, time markers (hier, la semaine dernière)|
|22|A2|گذشته (۲): être و فعل‌های انعکاسی|↩️|passé composé with être, pronominal verbs, agreement, daily routine in the past|
|23|A2|آینده|🔮|futur proche, futur simple (regular + common irregular), plans, predictions, si + présent|
|24|A2|مقایسه|⚖️|comparatives and superlatives, plus/moins/aussi, meilleur/mieux, adjective position|
|25|A2|ضمایر مفعولی|🧩|direct and indirect object pronouns (le la les lui leur me te nous vous), imperative with pronouns|
|26|A2|سرگرمی و ورزش|⚽|hobbies, sports, music, cinema, books, jouer à/de, faire du, invitations|
|27|A2|فناوری و ارتباطات|📱|phone, internet, email, social media, devices, problems and solutions|
|28|A2|جشن‌ها و فرهنگ|🎉|celebrations, traditions (France and Iran e.g. Nowruz, Yalda), gifts, invitations, wishes, customs|
|29|B1|ایمپارفه|📖|imparfait formation and use, descriptions in the past, habits, childhood memories|
|30|B1|روایت گذشته|🕰|passé composé vs imparfait, storytelling connectors (alors puis soudain), plus-que-parfait introduction|
|31|B1|شرطی و آرزو|💭|conditionnel présent, polite requests, advice, hypotheses si + imparfait, wishes|
|32|B1|سوبژونکتیف|⚡|subjonctif présent after il faut que, vouloir que, emotions, doubt; regular and irregular stems|
|33|B1|ضمایر y، en و نسبی|🔗|y, en, relative pronouns qui/que/où/dont, ce qui/ce que, combining sentences|
|34|B1|نظر و بحث|🗣|giving opinions, agreeing/disagreeing, connectors (cependant, donc, pourtant, parce que), debate vocabulary|
|35|B1|اخبار و جامعه|📰|news, politics basics, economy, society, media, passive voice and reported speech introduction|
|36|B1|شهر و محیط‌زیست|🌍|environment, ecology, climate, recycling, city life and its problems|
|37|B1|احساسات و روابط|❤️|feelings, relationships, conflicts, friendship, love, advice|
|38|B1|سلامت و سبک زندگی|🏃|lifestyle, nutrition, sport, sleep, stress, healthcare, appointments|
|39|B1|کار حرفه‌ای|📝|CV, job interview, formal emails and letters, professional skills, negotiation|
|40|B1|اصطلاحات و جمع‌بندی|🏁|common idioms and expressions, proverbs, false friends, fillers, travel stories, culture, final mixed practice|

## Self-check
Run:  python3 /home/claude/FrancheYar/content/validate.py <your file>
Fix every reported error before you finish.

## Example (unit 1, one day)
@unit|1|سلام و احوال‌پرسی|اولین کلمه‌هایی که هر روز لازم داری|👋|A1
@day|سلام و خداحافظی
N|در فرانسه «Bonjour» تا عصر و «Bonsoir» بعد از غروب گفته می‌شود. «Salut» فقط بین دوستان است.
W|bonjour|سلام (روز بخیر)
W|salut|سلام (دوستانه)
W|bonsoir|عصر بخیر
W|au revoir|خداحافظ
W|à bientôt|به زودی می‌بینمت
W|merci|ممنون
W|s'il vous plaît|لطفاً
P|Bonjour Madame|سلام خانم
P|Merci beaucoup|خیلی ممنون
P|Au revoir et à bientôt|خداحافظ و به زودی می‌بینمت
