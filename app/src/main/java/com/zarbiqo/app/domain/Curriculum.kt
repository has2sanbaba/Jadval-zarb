package com.zarbiqo.app.domain

/** All learner-facing curriculum copy is authored in both app languages. */
data class BilingualText(val english: String, val persian: String) {
    fun forLanguage(languageCode: String): String = if (languageCode == LANGUAGE_PERSIAN) persian else english
}

enum class LessonModel {
    EQUAL_GROUPS,
    ARRAY_COMMUTATIVE,
    NUMBER_LINE,
    AREA_GRID,
    ZERO_ONE,
    DOUBLING,
    FIVE_FROM_TEN,
    PLACE_VALUE_TEN,
    DOUBLE_TWICE,
    TRIPLE_DOUBLING,
    NINE_METHODS,
    BUILD_FROM_FACTS,
    ELEVEN_CARRY,
    TWELVE_DECOMPOSE,
    PLACE_VALUE_HUNDRED,
    COMPENSATION,
    DISTRIBUTIVE,
    PARTIAL_PRODUCTS,
    AREA_BOX,
    STANDARD_ALGORITHM,
    STANDARD_AND_INTERSECTION,
    FACT_FAMILY,
    REAL_LIFE,
    STRATEGY_CHOICE,
    SPACED_REVIEW,
}

data class MultiplicationChallenge(
    val first: Int,
    val second: Int,
    val context: BilingualText? = null,
) {
    init {
        require(first >= 0 && second >= 0)
    }

    val answer: Long get() = MultiplicationEngine.wholeNumberProduct(first, second)
}

data class CurriculumLesson(
    val id: String,
    val stage: Int,
    val step: Int,
    val title: BilingualText,
    val objective: BilingualText,
    val explanation: BilingualText,
    val workedExample: BilingualText,
    val connectsTo: BilingualText,
    val commonMistake: BilingualText,
    val correction: BilingualText,
    val model: LessonModel,
    val example: MultiplicationChallenge,
    val practice: List<MultiplicationChallenge>,
    val optionalExtension: Boolean = false,
)

data class CurriculumStage(
    val number: Int,
    val title: BilingualText,
    val objective: BilingualText,
    val lessonIds: List<String>,
)

/**
 * Six-stage, offline curriculum. Every activity has a learning objective, an explanatory
 * bridge, an example, a common misconception, and a reusable interactive model.
 */
object CurriculumCatalog {
    val lessons: List<CurriculumLesson> = listOf(
        lesson(
            "equal-groups", 0, 0,
            "Build equal groups", "ساختن گروه‌های مساوی",
            "I can say what each factor counts.", "می‌توانم بگویم هر عامل چه چیزی را می‌شمارد.",
            "Choose how many groups there are and how many objects belong in each group. Add one equal group at a time.",
            "تعداد گروه‌ها و تعداد چیزهای هر گروه را انتخاب کن. اندازهٔ هر گروه را یک‌بار برای هر گروه جمع کن.",
            "3 groups of 4: 4 + 4 + 4 = 12.", "۳ گروهِ ۴تایی: ۴ + ۴ + ۴ = ۱۲.",
            "Start by counting objects in one group.", "از شمردن چیزهای یک گروه شروع کن.",
            "Mixing up the number of groups and the amount in each group.", "جابه‌جاگرفتن تعداد گروه‌ها و تعداد چیزهای هر گروه.",
            "Point to the groups first; then count the objects inside one group.", "اول به گروه‌ها اشاره کن؛ بعد چیزهای درون یک گروه را بشمار.",
            LessonModel.EQUAL_GROUPS, 3 to 4, listOf(2 to 6, 5 to 3, 4 to 4),
        ),
        lesson(
            "array-commutative", 0, 1,
            "Turn an array", "چرخاندن آرایه",
            "I can show why changing factor order keeps the total.", "می‌توانم نشان بدهم چرا با جابه‌جایی عامل‌ها تعداد کل ثابت می‌ماند.",
            "Rows and columns describe the same rectangular array. Turning it changes the view, not the number of squares.",
            "ردیف‌ها و ستون‌ها یک آرایهٔ مستطیلی را توصیف می‌کنند. با چرخاندن آن شکل عوض می‌شود، نه تعداد خانه‌ها.",
            "4 rows of 7 and 7 rows of 4 both make 28.", "۴ ردیفِ ۷تایی و ۷ ردیفِ ۴تایی هر دو ۲۸ می‌شوند.",
            "Equal groups give us a total to arrange in rows.", "گروه‌های مساوی، تعداد کلی را برای چیدن در ردیف‌ها به ما می‌دهند.",
            "Thinking the rotated array has a different total.", "فکرکردن به اینکه آرایهٔ چرخیده تعداد دیگری دارد.",
            "Match each square before and after the turn; none are added or removed.", "خانه‌ها را پیش و پس از چرخاندن جفت کن؛ چیزی اضافه یا کم نمی‌شود.",
            LessonModel.ARRAY_COMMUTATIVE, 4 to 7, listOf(3 to 8, 6 to 4, 5 to 9),
        ),
        lesson(
            "number-line", 0, 2,
            "Jump on a number line", "پرش روی خط اعداد",
            "I can represent multiplication as equal jumps.", "می‌توانم ضرب را با پرش‌های مساوی نشان بدهم.",
            "The jump size tells how much is added each time. The number of jumps tells how many equal groups we counted.",
            "اندازهٔ هر پرش می‌گوید هر بار چه‌قدر اضافه می‌کنیم. تعداد پرش‌ها نشان می‌دهد چند گروه را شمرده‌ایم.",
            "4 jumps of 3 land on 12: 0, 3, 6, 9, 12.", "۴ پرشِ ۳تایی به ۱۲ می‌رسد: ۰، ۳، ۶، ۹، ۱۲.",
            "An array can also show equal groups without a line.", "آرایه هم می‌تواند گروه‌های مساوی را بدون خط نشان دهد.",
            "Counting the starting point as a jump.", "شمردن نقطهٔ شروع به‌عنوان یک پرش.",
            "Start at zero; move once for each group and label the landing points.", "از صفر شروع کن؛ برای هر گروه یک پرش انجام بده و نقطهٔ فرود را بنویس.",
            LessonModel.NUMBER_LINE, 4 to 3, listOf(3 to 4, 5 to 2, 6 to 3),
        ),
        lesson(
            "area-grid", 0, 3,
            "Count rectangular area", "شمردن مساحت مستطیل",
            "I can connect rows and columns to the number of unit squares.", "می‌توانم ردیف‌ها و ستون‌ها را به تعداد مربع‌های واحد وصل کنم.",
            "A rectangle made of unit squares has one row for each row factor and one square in each column position.",
            "مستطیلی از مربع‌های واحد، به تعداد عامل ردیف‌ها ردیف دارد و در هر ردیف به تعداد عامل ستون‌ها مربع دارد.",
            "5 rows × 3 columns = 15 unit squares.", "۵ ردیف × ۳ ستون = ۱۵ مربعِ واحد.",
            "Turn a familiar array into a rectangle of unit squares.", "یک آرایهٔ آشنا را به مستطیلی از مربع‌های واحد تبدیل کن.",
            "Counting only the outline instead of every unit square.", "شمردن فقط دور مستطیل به‌جای همهٔ مربع‌های واحد.",
            "Count each row, or use the row count times the squares in one row.", "هر ردیف را بشمار، یا تعداد ردیف‌ها را در تعداد مربع‌های یک ردیف ضرب کن.",
            LessonModel.AREA_GRID, 5 to 3, listOf(4 to 6, 7 to 2, 6 to 5),
        ),
        lesson(
            "zero-one", 1, 0,
            "Explore zero and one", "کاوشِ صفر و یک",
            "I can explain why zero groups total zero and one group keeps its size.", "می‌توانم توضیح بدهم چرا صفر گروه، صفر می‌شود و یک گروه همان اندازهٔ خودش را دارد.",
            "No groups means there are no objects to count. One equal group contains exactly the amount named by its size.",
            "وقتی گروهی نداریم چیزی برای شمردن نیست. یک گروهِ مساوی دقیقاً به اندازهٔ خودش چیز دارد.",
            "6 × 0 = 0, while 6 × 1 = 6.", "۶ × ۰ = ۰، اما ۶ × ۱ = ۶.",
            "Equal groups make the meaning of the factors visible.", "گروه‌های مساوی معنی عامل‌ها را دیدنی می‌کنند.",
            "Assuming that a zero factor leaves the other factor unchanged.", "فکرکردن به اینکه عاملِ صفر، عامل دیگر را نگه می‌دارد.",
            "Ask how many groups exist. With zero groups, there is nothing to add.", "بپرس چند گروه داریم. با صفر گروه، چیزی برای جمع‌کردن نیست.",
            LessonModel.ZERO_ONE, 6 to 0, listOf(4 to 1, 9 to 0, 1 to 8),
        ),
        lesson(
            "doubling-two", 1, 1,
            "Use a doubling machine", "استفاده از ماشینِ دوبرابر",
            "I can connect multiplying by two to making two equal copies.", "می‌توانم ضرب در دو را به ساختن دو نسخهٔ مساوی ربط بدهم.",
            "A double is the starting amount plus one more copy of that same amount.",
            "دوبرابر یعنی مقدار آغازین به‌علاوهٔ یک نسخهٔ دیگر از همان مقدار.",
            "7 × 2 is 7 + 7 = 14.", "۷ × ۲ یعنی ۷ + ۷ = ۱۴.",
            "Repeated addition gives a concrete first double.", "جمع تکراری، نخستین دوبرابر را ملموس می‌کند.",
            "Adding two instead of doubling the whole starting amount.", "اضافه‌کردنِ ۲ به‌جای دوبرابرکردنِ کل مقدار آغازین.",
            "Make two copies of the whole amount, then count both copies.", "از کل مقدار دو نسخه بساز و بعد هر دو را بشمار.",
            LessonModel.DOUBLING, 7 to 2, listOf(3 to 2, 9 to 2, 12 to 2),
        ),
        lesson(
            "five-from-ten", 1, 2,
            "Build fives from tens", "ساختنِ پنج‌ها از ده‌ها",
            "I can use a ten fact and halve it to find a five fact.", "می‌توانم با نصف‌کردنِ یک واقعیتِ ده‌تایی، واقعیتِ پنج‌تایی را پیدا کنم.",
            "Two groups of five make one group of ten. So n groups of five are half as many as n groups of ten.",
            "دو گروهِ پنج‌تایی، یک گروهِ ده‌تایی می‌سازد. پس n گروهِ پنج‌تایی نصفِ n گروهِ ده‌تایی است.",
            "7 × 5 = (7 × 10) ÷ 2 = 70 ÷ 2 = 35.", "۷ × ۵ = (۷ × ۱۰) ÷ ۲ = ۷۰ ÷ ۲ = ۳۵.",
            "First build a ten with two equal fives.", "اول با دو پنجِ مساوی یک ده بساز.",
            "Stopping at n × 10 instead of halving it.", "ایستادن روی n × ۱۰ و نصف‌نکردنِ آن.",
            "Double the group of five to make ten, then divide the ten-result by two.", "گروهِ پنج را دوبرابر کن تا ده شود؛ بعد حاصلِ ده‌تایی را نصف کن.",
            LessonModel.FIVE_FROM_TEN, 7 to 5, listOf(24 to 5, 9 to 5, 32 to 5),
        ),
        lesson(
            "ten-place-value", 1, 3,
            "See tens as place value", "دیدنِ ده‌ها در ارزش مکانی",
            "I can explain multiplication by ten with tens and place value.", "می‌توانم ضرب در ده را با ده‌تایی‌ها و ارزش مکانی توضیح بدهم.",
            "Every unit becomes ten units: 7 ones become 7 tens. For two-digit numbers, each place moves one place left; the idea is place value, not a decimal trick.",
            "هر یکان به ده یکان تبدیل می‌شود: ۷ یکان، ۷ دهگان می‌شود. برای عدد دورقمی هم هر مرتبه یک خانه به چپ می‌رود؛ دلیلش ارزش مکانی است، نه یک ترفندِ صفر.",
            "24 × 10 = 24 tens = 240.", "۲۴ × ۱۰ = ۲۴ ده‌تایی = ۲۴۰.",
            "We already know how groups combine; now name each place.", "می‌دانیم گروه‌ها چطور ترکیب می‌شوند؛ حالا هر مرتبه را نام‌گذاری می‌کنیم.",
            "Saying “add a zero” without understanding what happens to each place.", "گفتنِ «یک صفر اضافه کن» بدون فهمیدنِ جابه‌جاییِ هر مرتبه.",
            "Track ones, tens, and hundreds: 24 ones become 24 tens.", "یکان، دهگان و صدگان را دنبال کن: ۲۴ یکان به ۲۴ دهگان تبدیل می‌شود.",
            LessonModel.PLACE_VALUE_TEN, 24 to 10, listOf(7 to 10, 32 to 10, 105 to 10),
        ),
        lesson(
            "four-double-twice", 2, 0,
            "Double twice for four", "برای چهار، دو بار دوبرابر کن",
            "I can build a four fact from two doubles.", "می‌توانم واقعیتِ چهار را با دو بار دوبرابرکردن بسازم.",
            "Multiply by four by doubling once to get two groups, then doubling that result to get four groups.",
            "برای ضرب در چهار، یک‌بار دوبرابر کن تا دو گروه شود؛ دوباره دوبرابر کن تا چهار گروه شود.",
            "7 → 14 → 28, so 7 × 4 = 28.", "۷ ← ۱۴ ← ۲۸؛ پس ۷ × ۴ = ۲۸.",
            "A double is two copies of the same amount.", "دوبرابر، دو نسخه از یک مقدار است.",
            "Stopping after the first double and calling it ×4.", "ایستادن پس از دوبرابرِ اول و نامیدنِ آن به‌عنوان ×۴.",
            "Label both steps: ×2, then ×2 again. Together they make ×4.", "هر دو گام را نام‌گذاری کن: ×۲ و دوباره ×۲؛ این دو با هم ×۴ می‌شوند.",
            LessonModel.DOUBLE_TWICE, 7 to 4, listOf(5 to 4, 9 to 4, 12 to 4),
        ),
        lesson(
            "eight-triple-doubling", 2, 1,
            "Triple doubling for eight", "برای هشت، سه بار دوبرابر کن",
            "I can build an eight fact through three doubles.", "می‌توانم واقعیتِ هشت را با سه دوبرابر بسازم.",
            "Each doubling multiplies by two. Three doublings make 2 × 2 × 2 = 8 copies.",
            "هر دوبرابرکردن، مقدار را در دو ضرب می‌کند. سه دوبرابر یعنی ۲ × ۲ × ۲ = ۸ نسخه.",
            "3 → 6 → 12 → 24, so 3 × 8 = 24.", "۳ ← ۶ ← ۱۲ ← ۲۴؛ پس ۳ × ۸ = ۲۴.",
            "Double once to make two groups, and twice to make four.", "یک‌بار دوبرابر کن تا دو گروه و دوبار تا چهار گروه شود.",
            "Skipping a doubling step or doubling only the original number each time.", "جاانداختنِ یک دوبرابر یا هر بار دوبرابرکردنِ فقط عدد آغازین.",
            "Carry each result forward: the next step doubles the previous result.", "هر حاصل را به گام بعد ببر: گام بعدی، حاصلِ قبلی را دوبرابر می‌کند.",
            LessonModel.TRIPLE_DOUBLING, 3 to 8, listOf(6 to 8, 9 to 8, 12 to 8),
        ),
        lesson(
            "nine-methods", 2, 2,
            "Investigate the nines", "کاوشِ جدولِ نه",
            "I can compare three ways to understand the nine-times table.", "می‌توانم سه راهِ فهمیدنِ جدولِ نه را با هم مقایسه کنم.",
            "A nine fact can be seen as one less than ten groups, as a finger pattern, or in the repeating digit pattern. Choose the method that helps; none is a rule for every product.",
            "واقعیتِ نه را می‌توان یک گروه کمتر از ده، با الگوی انگشتان یا در الگوی رقم‌ها دید. راهی را انتخاب کن که کمک می‌کند؛ این روش‌ها برای هر ضربی قانون نیستند.",
            "9 × 7 = 10 × 7 − 7 = 70 − 7 = 63.", "۹ × ۷ = ۱۰ × ۷ − ۷ = ۷۰ − ۷ = ۶۳.",
            "A ten fact and a group model are useful known facts.", "واقعیتِ ده و مدلِ گروه‌ها، دانسته‌های مفیدی هستند.",
            "Using 10 × n without removing the extra group.", "استفاده از ۱۰ × n بدون کم‌کردنِ گروهِ اضافه.",
            "Make ten groups first, then remove exactly one group of n.", "اول ده گروه بساز، بعد دقیقاً یک گروهِ nتایی را بردار.",
            LessonModel.NINE_METHODS, 4 to 9, listOf(7 to 9, 3 to 9, 8 to 9),
        ),
        lesson(
            "known-facts", 2, 3,
            "Build an unknown from known facts", "ساختنِ نادانسته از دانسته‌ها",
            "I can use nearby facts and doubling to discover a new product.", "می‌توانم با واقعیت‌های نزدیک و دوبرابرکردن، حاصلِ تازه‌ای را پیدا کنم.",
            "Break 6 groups into 5 groups and 1 group, or double a 3-groups fact. Both paths preserve the same total.",
            "۶ گروه را به ۵ گروه و ۱ گروه بشکن، یا یک واقعیتِ ۳گروهی را دوبرابر کن. هر دو راه همان مجموع را نگه می‌دارند.",
            "6 × 7 = 5 × 7 + 1 × 7 = 35 + 7 = 42.", "۶ × ۷ = ۵ × ۷ + ۱ × ۷ = ۳۵ + ۷ = ۴۲.",
            "The four, five, and ten facts provide useful anchors.", "واقعیت‌های چهار، پنج و ده نقطهٔ شروعِ مفیدی هستند.",
            "Remembering only one partial fact and forgetting the rest.", "یادآوریِ فقط یک بخش و فراموش‌کردنِ بقیه.",
            "Write every part and add the partial products at the end.", "همهٔ بخش‌ها را بنویس و در پایان حاصل‌های جزئی را جمع کن.",
            LessonModel.BUILD_FROM_FACTS, 6 to 7, listOf(6 to 8, 3 to 8, 7 to 6),
        ),
        lesson(
            "eleven-builder", 3, 0,
            "Build eleven facts, including carrying", "ساختنِ ضرب‌های یازده، همراه با انتقال",
            "I can use digit place value and carry when the middle sum is two digits.", "می‌توانم از ارزش مکانی رقم‌ها استفاده کنم و اگر جمعِ میانی دورقمی شد انتقال بدهم.",
            "For a two-digit number, add its digits in the middle. If that sum is at least ten, carry its tens into the hundreds place.",
            "برای عدد دورقمی، رقم‌ها را در وسط جمع کن. اگر جمع دست‌کم ده بود، دهگانِ آن را به مرتبهٔ صدگان منتقل کن.",
            "57 × 11: 5 | 5+7=12 | 7. Carry 1 hundred: 627.", "۵۷ × ۱۱: ۵ | ۵+۷=۱۲ | ۷؛ یک صدتایی منتقل می‌شود: ۶۲۷.",
            "Place value separates tens and ones before the digit pattern.", "ارزش مکانی پیش از الگوی رقم‌ها، دهگان و یکان را جدا می‌کند.",
            "Writing 5-12-7 as if the middle could hold 12 in one place.", "نوشتنِ ۵-۱۲-۷، انگار یک مرتبه می‌تواند ۱۲ را نگه دارد.",
            "Keep the 2 in the tens place and add the carried 1 to the hundreds.", "۲ را در دهگان نگه دار و ۱ انتقالی را به صدگان اضافه کن.",
            LessonModel.ELEVEN_CARRY, 57 to 11, listOf(34 to 11, 68 to 11, 99 to 11),
        ),
        lesson(
            "twelve-decompose", 3, 1,
            "Split twelve into ten and two", "شکستنِ دوازده به ده و دو",
            "I can use 10 groups plus 2 groups to find a twelve fact.", "می‌توانم با ده گروه به‌علاوهٔ دو گروه، واقعیتِ دوازده را پیدا کنم.",
            "Twelve is ten plus two. Multiply each part by n, then add the partial products.",
            "دوازده برابر ده به‌علاوهٔ دو است. هر بخش را در n ضرب کن و حاصل‌های جزئی را جمع کن.",
            "12 × 7 = 10 × 7 + 2 × 7 = 70 + 14 = 84.", "۱۲ × ۷ = ۱۰ × ۷ + ۲ × ۷ = ۷۰ + ۱۴ = ۸۴.",
            "Place-value tens help us see the ten groups.", "دهگانِ ارزش مکانی، دیدنِ ده گروه را آسان می‌کند.",
            "Finding 10n but forgetting the extra 2n.", "پیداکردنِ ۱۰n و فراموش‌کردنِ ۲n اضافه.",
            "Label both parts, calculate both, then recombine them.", "هر دو بخش را نام‌گذاری و حساب کن؛ بعد آن‌ها را دوباره ترکیب کن.",
            LessonModel.TWELVE_DECOMPOSE, 12 to 7, listOf(12 to 4, 12 to 9, 12 to 15),
        ),
        lesson(
            "hundred-place-value", 3, 2,
            "Scale by one hundred", "بزرگ‌کردنِ مقیاس با صد",
            "I can explain 100 and its multiples using place value.", "می‌توانم صد و مضرب‌هایش را با ارزش مکانی توضیح بدهم.",
            "Seven groups of one hundred are seven hundreds. For 200, each group is two hundreds, so 7 groups make fourteen hundreds.",
            "هفت گروهِ صدتایی، هفت صدتاست. در ۲۰۰، هر گروه دو صدتاست؛ پس ۷ گروه، چهارده‌صدتا می‌شود.",
            "7 × 200 = 7 × 2 hundreds = 14 hundreds = 1,400.", "۷ × ۲۰۰ = ۷ × ۲ صدتا = ۱۴ صدتا = ۱۴۰۰.",
            "Tens showed how a whole-number place can shift.", "دهگان نشان دادند مرتبهٔ یک عدد چطور جابه‌جا می‌شود.",
            "Adding two zeros without tracking which place is being counted.", "افزودنِ دو صفر بدون دنبال‌کردنِ مرتبه‌ای که می‌شماریم.",
            "Rename the factor in hundreds first, then count those hundreds.", "اول عامل را به صدتاها تبدیل کن و بعد همان صدتاها را بشمار.",
            LessonModel.PLACE_VALUE_HUNDRED, 7 to 200, listOf(7 to 100, 12 to 300, 24 to 200),
        ),
        lesson(
            "friendly-compensation", 3, 3,
            "Use friendly numbers and compensate", "استفاده از عددهای آشنا و جبرانِ اختلاف",
            "I can round a factor and correct the change in the product.", "می‌توانم یک عامل را گرد کنم و تغییرِ حاصل‌ضرب را جبران کنم.",
            "If we raise 19 to 20, we added one group of 6, so subtract 6. If we lower 21 to 20, add one group back.",
            "اگر ۱۹ را به ۲۰ برسانیم، یک گروهِ ۶تایی اضافه کرده‌ایم؛ پس ۶ را کم می‌کنیم. اگر ۲۱ را به ۲۰ کاهش دهیم، یک گروه را برمی‌گردانیم.",
            "19 × 6 = 20 × 6 − 6 = 114; 21 × 4 = 20 × 4 + 4 = 84.", "۱۹ × ۶ = ۲۰ × ۶ − ۶ = ۱۱۴؛ ۲۱ × ۴ = ۲۰ × ۴ + ۴ = ۸۴.",
            "Ten groups are a familiar anchor for place value.", "ده گروه، نقطهٔ اتکای آشنایی در ارزش مکانی است.",
            "Correcting in the same direction as the rounding change.", "جبران‌کردن در همان جهتی که عدد گرد شده است.",
            "Track what was added or removed from the factor; undo that many groups.", "ردیابی کن از عامل چه‌قدر اضافه یا کم شده؛ همان تعداد گروه را برگردان.",
            LessonModel.COMPENSATION, 19 to 6, listOf(29 to 4, 21 to 4, 31 to 6),
        ),
        lesson(
            "distributive-decomposition", 4, 0,
            "Decompose a factor", "بخش‌بندیِ یک عامل",
            "I can split a factor and add the partial products.", "می‌توانم یک عامل را بشکنم و حاصل‌های جزئی را جمع کنم.",
            "Split 23 into 20 and 3. Multiply each part by 14; the two rectangles together still cover the original product.",
            "۲۳ را به ۲۰ و ۳ بشکن. هر بخش را در ۱۴ ضرب کن؛ دو مستطیل با هم همان حاصلِ اصلی را می‌سازند.",
            "14 × 23 = 14 × 20 + 14 × 3 = 280 + 42 = 322.", "۱۴ × ۲۳ = ۱۴ × ۲۰ + ۱۴ × ۳ = ۲۸۰ + ۴۲ = ۳۲۲.",
            "The twelve fact showed a number split into easy parts.", "ضرب در دوازده، شکستنِ عدد به بخش‌های آسان را نشان داد.",
            "Keeping only one partial product.", "نگه‌داشتنِ فقط یکی از حاصل‌های جزئی.",
            "Draw or list every part before adding the results.", "پیش از جمع‌کردن، هر بخش را رسم کن یا بنویس.",
            LessonModel.DISTRIBUTIVE, 14 to 23, listOf(12 to 36, 25 to 14, 31 to 27),
        ),
        lesson(
            "partial-products", 4, 1,
            "Collect partial products", "گردآوریِ حاصل‌های جزئی",
            "I can multiply each place-value part and combine the results.", "می‌توانم هر بخشِ ارزش مکانی را ضرب و حاصل‌ها را ترکیب کنم.",
            "Break both factors into tens and ones. Each cross-product belongs in a place-value box; then add all boxes.",
            "هر دو عامل را به دهگان و یکان بشکن. هر ضربِ متقاطع در یک خانهٔ ارزش مکانی می‌رود؛ بعد همهٔ خانه‌ها را جمع کن.",
            "14 × 23 = 200 + 80 + 30 + 12 = 322.", "۱۴ × ۲۳ = ۲۰۰ + ۸۰ + ۳۰ + ۱۲ = ۳۲۲.",
            "Each place in a factor represents a different-sized group.", "هر مرتبه در عامل، اندازهٔ گروه متفاوتی را نشان می‌دهد.",
            "Omitting one cross-product, such as 4 × 20.", "جاانداختنِ یک ضربِ متقاطع، مثل ۴ × ۲۰.",
            "Use a four-box checklist: tens×tens, tens×ones, ones×tens, ones×ones.", "چهار خانه را بررسی کن: دهگان×دهگان، دهگان×یکان، یکان×دهگان و یکان×یکان.",
            LessonModel.PARTIAL_PRODUCTS, 14 to 23, listOf(23 to 14, 27 to 16, 35 to 12),
        ),
        lesson(
            "area-box", 4, 2,
            "Build an area box", "ساختنِ مدلِ مساحتِ جعبه‌ای",
            "I can see partial products as rectangles that tile a larger rectangle.", "می‌توانم حاصل‌های جزئی را مستطیل‌هایی ببینم که یک مستطیل بزرگ‌تر را پُر می‌کنند.",
            "Split both side lengths into tens and ones. The small rectangles do not overlap and together fill the large rectangle.",
            "هر دو ضلع را به دهگان و یکان بشکن. مستطیل‌های کوچک روی هم نمی‌افتند و با هم مستطیل بزرگ را پُر می‌کنند.",
            "(10 + 4)(20 + 3) = 200 + 30 + 80 + 12 = 322.", "(۱۰ + ۴)(۲۰ + ۳) = ۲۰۰ + ۳۰ + ۸۰ + ۱۲ = ۳۲۲.",
            "An array is a small rectangular area made of unit squares.", "آرایه، مساحتِ مستطیلیِ کوچکی از مربع‌های واحد است.",
            "Adding only the top row of boxes.", "جمع‌کردنِ فقط خانه‌های ردیفِ بالا.",
            "Account for all four rectangles, including the bottom-right ones box.", "هر چهار مستطیل را حساب کن؛ از جمله خانهٔ پایینِ سمت راست.",
            LessonModel.AREA_BOX, 14 to 23, listOf(12 to 21, 34 to 12, 25 to 16),
        ),
        lesson(
            "written-and-lines", 4, 3,
            "Compare written and visual methods", "مقایسهٔ روشِ نوشتاری و دیداری",
            "I can check a written multiplication with partial products; line intersections are optional exploration.", "می‌توانم ضربِ نوشتاری را با حاصل‌های جزئی بررسی کنم؛ روشِ خط‌های متقاطع فقط کاوشیِ اختیاری است.",
            "The standard algorithm organizes partial products by place value. A line-intersection diagram represents the same place-value groups, but is less efficient for larger factors.",
            "الگوریتمِ معمول حاصل‌های جزئی را بر پایهٔ ارزش مکانی مرتب می‌کند. نمودارِ خط‌های متقاطع همان گروه‌های مکانی را نشان می‌دهد، اما برای عامل‌های بزرگ‌تر کارآمد نیست.",
            "57 × 11: 57 × 1 + 57 × 10 = 57 + 570 = 627.", "۵۷ × ۱۱: ۵۷ × ۱ + ۵۷ × ۱۰ = ۵۷ + ۵۷۰ = ۶۲۷.",
            "Partial products explain why a written method works.", "حاصل‌های جزئی توضیح می‌دهند روشِ نوشتاری چرا کار می‌کند.",
            "Copying digits without tracking place values or carries.", "رونویسیِ رقم‌ها بدون دنبال‌کردنِ ارزش مکانی یا انتقال.",
            "Check each row by multiplying one place-value part, then add the rows.", "هر ردیف را با ضربِ یک بخشِ ارزش مکانی بررسی کن و بعد ردیف‌ها را جمع بزن.",
            LessonModel.STANDARD_AND_INTERSECTION, 57 to 11, listOf(34 to 23, 46 to 17, 23 to 14),
            optionalExtension = true,
        ),
        lesson(
            "fact-family-division", 5, 0,
            "Connect multiplication and division", "پیوندِ ضرب و تقسیم",
            "I can use a multiplication fact to check a related division fact.", "می‌توانم از یک واقعیتِ ضرب برای بررسیِ تقسیمِ مرتبط استفاده کنم.",
            "The same three numbers make two multiplication and two division facts. Division asks how many groups or how many in each group.",
            "همان سه عدد، دو واقعیتِ ضرب و دو واقعیتِ تقسیم می‌سازند. تقسیم می‌پرسد چند گروه داریم یا در هر گروه چندتاست.",
            "3 × 4 = 12, 4 × 3 = 12, 12 ÷ 3 = 4, and 12 ÷ 4 = 3.", "۳ × ۴ = ۱۲، ۴ × ۳ = ۱۲، ۱۲ ÷ ۳ = ۴ و ۱۲ ÷ ۴ = ۳.",
            "Arrays show the same total with rows and columns.", "آرایه همان تعداد را با ردیف و ستون نشان می‌دهد.",
            "Changing the product when the factors are swapped.", "عوض‌کردنِ حاصل‌ضرب هنگام جابه‌جاییِ عامل‌ها.",
            "Keep the same total and ask how it can be split into equal groups.", "همان تعداد کل را نگه دار و بپرس چطور می‌توان آن را به گروه‌های مساوی تقسیم کرد.",
            LessonModel.FACT_FAMILY, 3 to 4, listOf(6 to 7, 5 to 8, 9 to 4),
        ),
        lesson(
            "real-life", 5, 1,
            "Use multiplication in everyday life", "کاربردِ ضرب در زندگی روزمره",
            "I can identify equal groups in a short story problem.", "می‌توانم گروه‌های مساوی را در یک مسئلهٔ کوتاه پیدا کنم.",
            "Look for a repeated amount: identical packets, rows of seats, recipe portions, or a quantity for each person.",
            "دنبال مقدارِ تکراری بگرد: بسته‌های یکسان، ردیفِ صندلی‌ها، سهم‌های دستورِ غذا یا مقدارِ هر نفر.",
            "4 packets with 6 objects each make 24 objects.", "۴ بسته با ۶ چیز در هر کدام، روی‌هم ۲۴ چیز دارد.",
            "Name the group count and the amount in each group.", "تعداد گروه‌ها و تعداد چیزهای هر گروه را پیدا کن.",
            "Adding the number of groups to the amount in each group.", "جمع‌کردنِ تعداد گروه‌ها با تعداد چیزهای هر گروه.",
            "Draw one group, copy it the required number of times, then count or multiply.", "یک گروه رسم کن، به تعداد لازم از آن نسخه بساز و بعد بشمار یا ضرب کن.",
            LessonModel.REAL_LIFE, 4 to 6, listOf(3 to 8, 5 to 4, 6 to 7),
        ),
        lesson(
            "choose-strategy", 5, 2,
            "Choose a strategy and explain why", "انتخابِ راهبرد و گفتنِ دلیل",
            "I can select a useful method and check the answer another way.", "می‌توانم روشی مناسب انتخاب کنم و پاسخ را از راهی دیگر بررسی کنم.",
            "A known fact, a double, a split, or compensation may each be useful. Choose a method that keeps every group or partial product accounted for.",
            "یک واقعیتِ آشنا، دوبرابرکردن، بخش‌بندی یا جبران می‌تواند کمک کند. روشی انتخاب کن که همهٔ گروه‌ها یا حاصل‌های جزئی را حساب کند.",
            "19 × 6 can be 20 × 6 − 6, or 10 × 6 + 9 × 6.", "۱۹ × ۶ را می‌توان ۲۰ × ۶ − ۶ یا ۱۰ × ۶ + ۹ × ۶ حساب کرد.",
            "Several strategies can describe the same total.", "چند راهبرد می‌توانند یک تعداد کل را توصیف کنند.",
            "Choosing a shortcut without checking what changed.", "انتخابِ میان‌بُر بدون بررسیِ چیزی که تغییر کرده است.",
            "Say what was added, removed, doubled, or split and undo or recombine it.", "بگو چه چیزی اضافه، کم، دوبرابر یا بخش‌بندی شد؛ بعد آن را جبران یا دوباره ترکیب کن.",
            LessonModel.STRATEGY_CHOICE, 19 to 6, listOf(14 to 23, 8 to 7, 21 to 4),
        ),
        lesson(
            "spaced-review", 5, 3,
            "Return to skills over time", "بازگشت به مهارت‌ها در گذر زمان",
            "I can use feedback to choose what to review next.", "می‌توانم با کمکِ بازخورد تصمیم بگیرم چه چیزی را بعد مرور کنم.",
            "A wrong answer schedules an earlier revisit; steady correct recall allows a longer gap. The intervals are transparent app rules, not guaranteed learning science.",
            "پاسخِ نادرست، مرورِ زودتر را پیشنهاد می‌کند؛ یادآوریِ درست و پایدار فاصله را بیشتر می‌کند. این فاصله‌ها قاعدهٔ روشنِ برنامه‌اند، نه تضمینِ علمی برای یادگیری.",
            "Try a short, optional ten-minute routine: revisit a due skill, practise one new idea, then finish with a familiar fact.", "یک برنامهٔ کوتاه و اختیاریِ ده‌دقیقه‌ای را امتحان کن: مهارتِ آمادهٔ مرور، یک ایدهٔ تازه و در پایان یک واقعیتِ آشنا.",
            "Review uses the same facts and strategies learned earlier.", "مرور از همان واقعیت‌ها و راهبردهای قبلی استفاده می‌کند.",
            "Practising only the newest skill and forgetting earlier ones.", "تمرینِ فقط مهارتِ تازه و فراموش‌کردنِ مهارت‌های قبلی.",
            "Mix due skills with new work; speed is optional and never the mastery measure.", "مهارت‌های آمادهٔ مرور را با مطالب تازه ترکیب کن؛ سرعت اختیاری است و معیارِ تسلط نیست.",
            LessonModel.SPACED_REVIEW, 4 to 7, listOf(6 to 8, 12 to 7, 14 to 23),
        ),
    )

    val stages: List<CurriculumStage> = listOf(
        stage(0, "Discover multiplication", "کشفِ مفهومِ ضرب", "Understand and represent equal groups before memorising facts.", "پیش از حفظ‌کردنِ واقعیت‌ها، گروه‌های مساوی را بفهم و نشان بده.", 0),
        stage(1, "Build basic facts", "ساختنِ واقعیت‌های پایه", "Use equal groups, doubles, fives, tens, and place value.", "از گروه‌های مساوی، دوبرابرها، پنج‌ها، ده‌ها و ارزش مکانی استفاده کن.", 4),
        stage(2, "Discover patterns", "کشفِ الگوها", "Build four, eight, and nine facts from known relationships.", "واقعیت‌های چهار، هشت و نه را از رابطه‌های آشنا بساز.", 8),
        stage(3, "Develop smart strategies", "پرورشِ راهبردهای هوشمند", "Use carrying, decomposition, place value, and compensation accurately.", "از انتقال، بخش‌بندی، ارزش مکانی و جبران به‌درستی استفاده کن.", 12),
        stage(4, "Multiply larger numbers", "ضربِ عددهای بزرگ‌تر", "Connect partial products, area, and the written algorithm.", "حاصل‌های جزئی، مساحت و الگوریتمِ نوشتاری را به هم پیوند بده.", 16),
        stage(5, "Independent mastery", "تسلطِ مستقل", "Choose strategies, apply multiplication, and return for review.", "راهبرد انتخاب کن، ضرب را به کار ببر و برای مرور بازگرد.", 20),
    )

    fun lesson(stage: Int, step: Int): CurriculumLesson {
        require(stage in stages.indices)
        require(step in 0 until LESSONS_PER_STAGE)
        return lessons.single { it.stage == stage && it.step == step }
    }

    fun stageUnlocked(stage: Int, progress: Map<String, SkillProgress>): Boolean {
        require(stage in stages.indices)
        if (stage == 0) return true
        return stages.take(stage).all { previous ->
            previous.lessonIds.all { id -> progress[id]?.isMastered == true }
        }
    }

    fun masteredCount(stage: Int, progress: Map<String, SkillProgress>): Int =
        stages[stage].lessonIds.count { progress[it]?.isMastered == true }

    fun challenge(lesson: CurriculumLesson, index: Int): MultiplicationChallenge =
        lesson.practice[index.mod(lesson.practice.size)]

    private fun stage(number: Int, en: String, fa: String, objectiveEn: String, objectiveFa: String, firstLessonIndex: Int) =
        CurriculumStage(
            number = number,
            title = BilingualText(en, fa),
            objective = BilingualText(objectiveEn, objectiveFa),
            lessonIds = lessons.filter { it.stage == number }.sortedBy { it.step }.map { it.id }
                .ifEmpty { (firstLessonIndex until firstLessonIndex + LESSONS_PER_STAGE).map { lessons[it].id } },
        )

    private fun lesson(
        id: String,
        stage: Int,
        step: Int,
        titleEn: String,
        titleFa: String,
        objectiveEn: String,
        objectiveFa: String,
        explanationEn: String,
        explanationFa: String,
        workedEn: String,
        workedFa: String,
        connectsEn: String,
        connectsFa: String,
        mistakeEn: String,
        mistakeFa: String,
        correctionEn: String,
        correctionFa: String,
        model: LessonModel,
        example: Pair<Int, Int>,
        practice: List<Pair<Int, Int>>,
        optionalExtension: Boolean = false,
    ) = CurriculumLesson(
        id = id,
        stage = stage,
        step = step,
        title = BilingualText(titleEn, titleFa),
        objective = BilingualText(objectiveEn, objectiveFa),
        explanation = BilingualText(explanationEn, explanationFa),
        workedExample = BilingualText(workedEn, workedFa),
        connectsTo = BilingualText(connectsEn, connectsFa),
        commonMistake = BilingualText(mistakeEn, mistakeFa),
        correction = BilingualText(correctionEn, correctionFa),
        model = model,
        example = MultiplicationChallenge(example.first, example.second),
        practice = practice.map { MultiplicationChallenge(it.first, it.second) },
        optionalExtension = optionalExtension,
    )

    const val LESSONS_PER_STAGE = 4
}
