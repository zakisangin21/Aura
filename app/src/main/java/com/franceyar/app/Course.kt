package com.franceyar.app

/** One thing to learn: a word or a short phrase. */
data class Item(
    val id: String,
    val fr: String,
    val fa: String,
    val phrase: Boolean,
    val unit: Int
)

class CourseUnit(
    val n: Int,
    val title: String,
    val sub: String,
    val emoji: String,
    val vocab: List<Item>,
    val phrases: List<Item>
)

class LessonDef(
    val key: String,
    val unit: Int,
    val index: Int,
    val items: List<Item>,
    val phraseLesson: Boolean
)

private fun unit(
    n: Int,
    title: String,
    sub: String,
    emoji: String,
    vocab: List<Pair<String, String>>,
    phrases: List<Pair<String, String>>
): CourseUnit = CourseUnit(
    n, title, sub, emoji,
    vocab.mapIndexed { i, p -> Item("u${n}v$i", p.first, p.second, false, n) },
    phrases.mapIndexed { i, p -> Item("u${n}p$i", p.first, p.second, true, n) }
)

object Course {

    val units: List<CourseUnit> = listOf(
        unit(
            1, "سلام و احوال‌پرسی", "اولین کلمه‌هایی که هر روز لازم داری", "👋",
            vocab = listOf(
                "Bonjour" to "سلام (روز بخیر)",
                "Salut" to "سلام (دوستانه)",
                "Bonsoir" to "عصر بخیر",
                "Bonne nuit" to "شب بخیر",
                "Au revoir" to "خداحافظ",
                "À bientôt" to "به زودی می‌بینمت",
                "Merci" to "ممنون",
                "S'il vous plaît" to "لطفاً",
                "Oui" to "بله",
                "Non" to "نه (خیر)",
                "Excusez-moi" to "ببخشید",
                "De rien" to "خواهش می‌کنم"
            ),
            phrases = listOf(
                "Comment allez-vous" to "حال شما چطور است؟",
                "Ça va bien merci" to "خوبم، ممنون",
                "Et vous" to "و شما؟",
                "Très bien" to "خیلی خوب",
                "Merci beaucoup" to "خیلی ممنون",
                "Bonne journée" to "روز خوبی داشته باشید"
            )
        ),
        unit(
            2, "معرفی خود", "من کی هستم؟ اسمم چیست؟", "🙋",
            vocab = listOf(
                "je" to "من",
                "tu" to "تو",
                "il" to "او (مرد)",
                "elle" to "او (زن)",
                "nous" to "ما",
                "vous" to "شما",
                "je suis" to "من هستم",
                "tu es" to "تو هستی",
                "je m'appelle" to "اسم من ... است",
                "enchanté" to "خوشوقتم",
                "iranien" to "ایرانی (مرد)",
                "iranienne" to "ایرانی (زن)"
            ),
            phrases = listOf(
                "Je m'appelle Ali" to "اسم من علی است",
                "Je suis iranien" to "من ایرانی هستم (مرد)",
                "Je suis iranienne" to "من ایرانی هستم (زن)",
                "Tu es iranien" to "تو ایرانی هستی (مرد)",
                "Elle s'appelle Sara" to "اسم او سارا است",
                "Nous sommes iraniens" to "ما ایرانی هستیم"
            )
        ),
        unit(
            3, "اعداد", "شمردن از صفر تا بیست", "🔢",
            vocab = listOf(
                "zéro" to "صفر",
                "un" to "یک",
                "deux" to "دو",
                "trois" to "سه",
                "quatre" to "چهار",
                "cinq" to "پنج",
                "six" to "شش",
                "sept" to "هفت",
                "huit" to "هشت",
                "neuf" to "نُه (عدد ۹)",
                "dix" to "ده",
                "vingt" to "بیست"
            ),
            phrases = listOf(
                "J'ai vingt ans" to "من بیست سال دارم",
                "Il a dix ans" to "او (مرد) ده سال دارد",
                "Deux et trois font cinq" to "دو و سه می‌شود پنج",
                "Un deux trois" to "یک، دو، سه",
                "Quatre plus six font dix" to "چهار به‌علاوه شش می‌شود ده",
                "Combien font cinq et cinq" to "پنج و پنج چند می‌شود؟"
            )
        ),
        unit(
            4, "خوراکی و نوشیدنی", "سفارش دادن و حرف زدن درباره‌ی غذا", "🥐",
            vocab = listOf(
                "l'eau" to "آب",
                "le pain" to "نان",
                "le café" to "قهوه",
                "le thé" to "چای",
                "le lait" to "شیر",
                "le jus" to "آبمیوه",
                "la pomme" to "سیب",
                "le fromage" to "پنیر",
                "le riz" to "برنج",
                "la viande" to "گوشت",
                "le poisson" to "ماهی",
                "l'œuf" to "تخم‌مرغ"
            ),
            phrases = listOf(
                "Je voudrais un café" to "من یک قهوه می‌خواهم",
                "Je bois de l'eau" to "من آب می‌نوشم",
                "J'aime le thé" to "من چای دوست دارم",
                "Je mange du pain" to "من نان می‌خورم",
                "Elle mange une pomme" to "او (زن) یک سیب می‌خورد",
                "Un café s'il vous plaît" to "یک قهوه لطفاً"
            )
        ),
        unit(
            5, "خانواده", "اعضای خانواده و دوستان", "👨‍👩‍👧",
            vocab = listOf(
                "la famille" to "خانواده",
                "le père" to "پدر",
                "la mère" to "مادر",
                "le frère" to "برادر",
                "la sœur" to "خواهر",
                "le fils" to "پسر (فرزند)",
                "la fille" to "دختر (فرزند)",
                "le grand-père" to "پدربزرگ",
                "la grand-mère" to "مادربزرگ",
                "l'ami" to "دوست (مرد)",
                "l'amie" to "دوست (زن)",
                "l'enfant" to "کودک"
            ),
            phrases = listOf(
                "Voici ma mère" to "این مادر من است",
                "Mon père est ici" to "پدر من اینجا است",
                "J'ai un frère" to "من یک برادر دارم",
                "J'ai une sœur" to "من یک خواهر دارم",
                "Ma famille est grande" to "خانواده‌ی من بزرگ است",
                "Il est mon ami" to "او دوست من است (مرد)"
            )
        ),
        unit(
            6, "رنگ‌ها و ویژگی‌ها", "توصیف چیزها", "🎨",
            vocab = listOf(
                "rouge" to "قرمز",
                "bleu" to "آبی",
                "vert" to "سبز",
                "jaune" to "زرد",
                "noir" to "مشکی",
                "blanc" to "سفید",
                "grand" to "بزرگ",
                "petit" to "کوچک",
                "beau" to "زیبا",
                "bon" to "خوب / خوشمزه",
                "nouveau" to "جدید",
                "chaud" to "گرم"
            ),
            phrases = listOf(
                "La pomme est rouge" to "سیب قرمز است",
                "Le ciel est bleu" to "آسمان آبی است",
                "La maison est grande" to "خانه بزرگ است",
                "Le café est chaud" to "قهوه گرم است",
                "Le pain est bon" to "نان خوشمزه است",
                "Le livre est nouveau" to "کتاب جدید است"
            )
        ),
        unit(
            7, "روزها و زمان", "روزهای هفته و زمان‌های ساده", "📅",
            vocab = listOf(
                "lundi" to "دوشنبه",
                "mardi" to "سه‌شنبه",
                "mercredi" to "چهارشنبه",
                "jeudi" to "پنجشنبه",
                "vendredi" to "جمعه",
                "samedi" to "شنبه",
                "dimanche" to "یکشنبه",
                "aujourd'hui" to "امروز",
                "demain" to "فردا",
                "hier" to "دیروز",
                "le matin" to "صبح",
                "le soir" to "عصر / غروب"
            ),
            phrases = listOf(
                "Aujourd'hui c'est lundi" to "امروز دوشنبه است",
                "Demain c'est mardi" to "فردا سه‌شنبه است",
                "Hier c'était dimanche" to "دیروز یکشنبه بود",
                "Je travaille le matin" to "من صبح کار می‌کنم",
                "Bonne soirée" to "عصر (یا شب) خوبی داشته باشید",
                "À demain" to "فردا می‌بینمت"
            )
        ),
        unit(
            8, "شهر و مکان‌ها", "پرسیدن آدرس", "🏙",
            vocab = listOf(
                "la maison" to "خانه",
                "l'école" to "مدرسه",
                "le restaurant" to "رستوران",
                "la gare" to "ایستگاه قطار",
                "l'hôpital" to "بیمارستان",
                "la rue" to "خیابان",
                "la ville" to "شهر",
                "le magasin" to "فروشگاه",
                "la banque" to "بانک",
                "l'aéroport" to "فرودگاه",
                "la pharmacie" to "داروخانه",
                "l'hôtel" to "هتل"
            ),
            phrases = listOf(
                "Où est la gare" to "ایستگاه قطار کجاست؟",
                "Où est l'hôtel" to "هتل کجاست؟",
                "Je suis à la maison" to "من در خانه هستم",
                "Je vais à l'école" to "من به مدرسه می‌روم",
                "La banque est à droite" to "بانک سمت راست است",
                "Tout droit" to "مستقیم"
            )
        ),
        unit(
            9, "فعل‌های پایه", "مهم‌ترین کارهایی که می‌کنیم", "🏃",
            vocab = listOf(
                "être" to "بودن",
                "avoir" to "داشتن",
                "aller" to "رفتن",
                "faire" to "انجام دادن",
                "manger" to "خوردن",
                "boire" to "نوشیدن",
                "parler" to "صحبت کردن",
                "aimer" to "دوست داشتن",
                "vouloir" to "خواستن",
                "pouvoir" to "توانستن",
                "lire" to "خواندن",
                "écrire" to "نوشتن"
            ),
            phrases = listOf(
                "Je parle français" to "من فرانسوی صحبت می‌کنم",
                "Je ne parle pas anglais" to "من انگلیسی صحبت نمی‌کنم",
                "Tu aimes lire" to "تو خواندن را دوست داری",
                "Nous allons au restaurant" to "ما به رستوران می‌رویم",
                "Je veux manger" to "من می‌خواهم غذا بخورم",
                "Je peux écrire" to "من می‌توانم بنویسم"
            )
        ),
        unit(
            10, "خرید و رستوران", "قیمت پرسیدن و پرداخت کردن", "🛒",
            vocab = listOf(
                "combien" to "چقدر / چند",
                "le prix" to "قیمت",
                "cher" to "گران",
                "pas cher" to "ارزان",
                "l'argent" to "پول",
                "la carte" to "کارت",
                "l'addition" to "صورت‌حساب",
                "le menu" to "منو",
                "la table" to "میز",
                "un euro" to "یک یورو",
                "ouvert" to "باز",
                "fermé" to "بسته"
            ),
            phrases = listOf(
                "C'est combien" to "این چقدر است؟",
                "C'est trop cher" to "این خیلی گران است",
                "L'addition s'il vous plaît" to "صورت‌حساب لطفاً",
                "Une table pour deux" to "یک میز برای دو نفر",
                "Je peux payer par carte" to "من می‌توانم با کارت پرداخت کنم",
                "Le magasin est fermé" to "فروشگاه بسته است"
            )
        )
    )

    val byId: Map<String, Item> =
        units.flatMap { it.vocab + it.phrases }.associateBy { it.id }

    val allVocab: List<Item> = units.flatMap { it.vocab }
    val allPhrases: List<Item> = units.flatMap { it.phrases }

    /** Every lesson in learning order: 2 word lessons and 1 phrase lesson per unit. */
    val lessons: List<LessonDef> = units.flatMap { u ->
        listOf(
            LessonDef("u${u.n}l0", u.n, 0, u.vocab.take(6), false),
            LessonDef("u${u.n}l1", u.n, 1, u.vocab.drop(6), false),
            LessonDef("u${u.n}l2", u.n, 2, u.phrases, true)
        )
    }

    fun lessonsOf(unit: Int): List<LessonDef> = lessons.filter { it.unit == unit }

    fun isUnlocked(def: LessonDef): Boolean {
        val i = lessons.indexOfFirst { it.key == def.key }
        return i <= 0 || lessons[i - 1].key in Progress.done
    }

    /** The first lesson that isn't finished yet, or null when the whole course is done. */
    fun currentLesson(): LessonDef? = lessons.firstOrNull { it.key !in Progress.done }
}
