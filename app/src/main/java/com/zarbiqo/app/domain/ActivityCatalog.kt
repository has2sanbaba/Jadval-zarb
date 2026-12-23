package com.zarbiqo.app.domain

/** Stable identifiers are also used as local skill-progress keys. */
data class LearningActivity(
    val id: String,
    val title: BilingualText,
    val objective: BilingualText,
    val lessonId: String,
    val model: LessonModel,
    val challenges: List<MultiplicationChallenge>,
    val optionalExtension: Boolean = false,
) {
    init {
        require(id.isNotBlank())
        require(challenges.isNotEmpty())
    }
}

data class ActivityTask(
    val activity: LearningActivity,
    val challenge: MultiplicationChallenge,
    val prompt: BilingualText,
    val correctAnswer: Long,
    val choices: List<Long>,
    val hint: BilingualText,
    val solution: BilingualText,
)

data class FingerNineTrace(
    val multiplier: Int,
    val foldedFinger: Int,
    val fingersToLeft: Int,
    val fingersToRight: Int,
    val result: Int,
)

data class NineDigitPattern(
    val multiplier: Int,
    val tensDigit: Int,
    val onesDigit: Int,
    val displayedProduct: Int,
    val sumOfDigits: Int,
)

/** The activity set is deliberately small, named, and backed by tested domain rules. */
object ActivityCatalog {
    val activities: List<LearningActivity> = listOf(
        activity(
            "equal-groups-builder", "Equal Groups Builder", "سازندهٔ گروه‌های مساوی",
            "Build and count equal groups before using a multiplication fact.", "گروه‌های مساوی را پیش از استفاده از واقعیتِ ضرب بساز و بشمار.",
            "equal-groups", LessonModel.EQUAL_GROUPS,
            listOf(3 to 4, 2 to 6, 5 to 3, 4 to 4),
        ),
        activity(
            "array-architect", "Array Architect", "معمارِ آرایه",
            "Make rows and columns, rotate the rectangle, and keep the same total.", "ردیف و ستون بساز، مستطیل را بچرخان و تعداد کل را ثابت نگه دار.",
            "array-commutative", LessonModel.ARRAY_COMMUTATIVE,
            listOf(4 to 7, 3 to 8, 6 to 4, 5 to 9),
        ),
        activity(
            "number-line-explorer", "Number-Line Explorer", "کاوشگرِ خطِ اعداد",
            "Skip-count in equal jumps and read the landing point.", "با پرش‌های مساوی چندتاچندتا بشمار و نقطهٔ فرود را بخوان.",
            "number-line", LessonModel.NUMBER_LINE,
            listOf(4 to 3, 3 to 4, 5 to 2, 6 to 3),
        ),
        activity(
            "doubling-machine", "Doubling Machine", "ماشینِ دوبرابر",
            "Build ×2, ×4, and ×8 by doubling the previous result.", "ضرب در ۲، ۴ و ۸ را با دوبرابرکردنِ حاصلِ قبلی بساز.",
            "doubling-two", LessonModel.DOUBLING,
            listOf(7 to 2, 7 to 4, 3 to 8, 9 to 8),
        ),
        activity(
            "finger-nine-challenge", "Finger Nine Challenge", "چالشِ انگشتیِ ضرب در نه",
            "For 9 × n, fold finger n: left fingers are tens and right fingers are ones. This model covers n = 1–9.", "برای ۹ × n، انگشتِ شمارهٔ n را خم کن: انگشتانِ چپ دهگان و انگشتانِ راست یکان‌اند. این مدل برای n از ۱ تا ۹ است.",
            "nine-methods", LessonModel.NINE_METHODS,
            (1..9).map { 9 to it },
        ),
        activity(
            "nine-pattern-detective", "Nine Pattern Detective", "کارآگاهِ الگوی نه",
            "For 9 × n, n = 1–9: tens are n−1, ones complete the pair to 9; 9 × 1 is written 9, not 09.", "برای ۹ × n و n از ۱ تا ۹: دهگان n−۱ است و یکان، رقمِ دهگان را تا ۹ کامل می‌کند؛ ۹ × ۱ را ۹ می‌نویسیم، نه ۰۹.",
            "nine-methods", LessonModel.NINE_METHODS,
            listOf(9 to 1, 9 to 4, 9 to 7, 9 to 9),
        ),
        activity(
            "eleven-builder", "Eleven Builder", "سازندهٔ ضرب در یازده",
            "Use place value in the two-digit ×11 pattern and carry a two-digit middle sum.", "در الگوی عددِ دورقمی × ۱۱ ارزش مکانی را به‌کار ببر و جمعِ میانیِ دورقمی را منتقل کن.",
            "eleven-builder", LessonModel.ELEVEN_CARRY,
            listOf(34 to 11, 57 to 11, 68 to 11, 99 to 11),
        ),
        activity(
            "number-split-workshop", "Number Split Workshop", "کارگاهِ بخش‌بندیِ عدد",
            "Split a factor by place value, calculate every partial product, and recombine.", "یک عامل را بر پایهٔ ارزش مکانی بشکن، همهٔ حاصل‌های جزئی را حساب و دوباره ترکیب کن.",
            "distributive-decomposition", LessonModel.DISTRIBUTIVE,
            listOf(14 to 23, 12 to 36, 25 to 14, 31 to 27),
        ),
        activity(
            "friendly-number-challenge", "Friendly Number Challenge", "چالشِ عددهای آشنا",
            "Round to a friendly ten, then add or subtract exactly the groups changed.", "عامل را به دهگانِ آشنا گرد کن و بعد دقیقاً گروه‌های اضافه یا کم‌شده را جبران کن.",
            "friendly-compensation", LessonModel.COMPENSATION,
            listOf(19 to 6, 19 to 7, 21 to 4, 29 to 4, 31 to 6),
        ),
        activity(
            "area-model-architect", "Area Model Architect", "معمارِ مدلِ مساحت",
            "Split both side lengths and account for all four rectangles in the area box.", "هر دو ضلع را بخش‌بندی کن و هر چهار مستطیلِ خانه‌های مساحت را حساب کن.",
            "area-box", LessonModel.AREA_BOX,
            listOf(14 to 23, 12 to 21, 34 to 12, 25 to 16),
        ),
        activity(
            "standard-algorithm-workshop", "Standard Algorithm Workshop", "کارگاهِ الگوریتمِ معمولِ ضرب",
            "Organize partial products by place value, including carries, and check the final sum.", "حاصل‌های جزئی را بر پایهٔ ارزش مکانی، همراه با انتقال‌ها، مرتب کن و جمعِ نهایی را بررسی کن.",
            "written-and-lines", LessonModel.STANDARD_ALGORITHM,
            listOf(34 to 23, 57 to 11, 46 to 17, 99 to 99),
        ),
        activity(
            "line-intersection-studio", "Line Intersection Studio (optional)", "کارگاهِ تقاطعِ خط‌ها (اختیاری)",
            "Explore two-digit diagonal groups and carry across place-value diagonals. This is a visual extension, not a shortcut for large factors.", "گروه‌های قطریِ عددهای دورقمی و انتقال میان مرتبه‌ها را کاوش کن. این روش، گسترشِ دیداری است نه میان‌بُری برای عامل‌های بزرگ.",
            "written-and-lines", LessonModel.STANDARD_AND_INTERSECTION,
            listOf(57 to 11, 23 to 14, 46 to 17, 99 to 99),
            optionalExtension = true,
        ),
        activity(
            "real-life-multiplication", "Real-Life Multiplication", "ضرب در زندگیِ روزمره",
            "Find equal groups in packs, rows, portions, and everyday stories.", "گروه‌های مساوی را در بسته‌ها، ردیف‌ها، سهم‌ها و داستان‌های روزمره پیدا کن.",
            "real-life", LessonModel.REAL_LIFE,
            listOf(4 to 6, 3 to 8, 5 to 4, 6 to 7),
        ),
        activity(
            "rectangular-area-explorer", "Rectangular Area Explorer", "کاوشگرِ مساحتِ مستطیلی",
            "Count unit squares by rows and columns.", "مربع‌های واحد را بر پایهٔ ردیف و ستون بشمار.",
            "area-grid", LessonModel.AREA_GRID, listOf(5 to 3, 4 to 6, 7 to 2, 6 to 5),
        ),
        activity(
            "zero-one-lab", "Zero and One Lab", "آزمایشگاهِ صفر و یک",
            "Explain why zero groups make zero and one group keeps its size.", "توضیح بده چرا صفر گروه، صفر می‌شود و یک گروه همان اندازهٔ خودش را دارد.",
            "zero-one", LessonModel.ZERO_ONE, listOf(6 to 0, 4 to 1, 9 to 0, 1 to 8),
        ),
        activity(
            "five-from-ten-lab", "Five-from-Ten Lab", "آزمایشگاهِ ساختنِ پنج از ده",
            "Double to make tens, then halve the ten-product.", "برای ساختنِ ده دوبرابر کن و سپس حاصلِ ده‌تایی را نصف کن.",
            "five-from-ten", LessonModel.FIVE_FROM_TEN, listOf(7 to 5, 24 to 5, 9 to 5, 32 to 5),
        ),
        activity(
            "tens-place-value-lab", "Tens Place-Value Lab", "آزمایشگاهِ ارزش مکانیِ دهگان",
            "Rename ones as tens and explain products by place value.", "یکان‌ها را به دهگان تغییرِ نام بده و حاصل‌ها را با ارزش مکانی توضیح بده.",
            "ten-place-value", LessonModel.PLACE_VALUE_TEN, listOf(24 to 10, 7 to 10, 32 to 10, 105 to 10),
        ),
        activity(
            "double-twice-studio", "Double-Twice Studio", "کارگاهِ دو بار دوبرابر",
            "Use two successive doubles to build a four fact.", "با دو دوبرابرِ پیاپی، واقعیتِ چهار را بساز.",
            "four-double-twice", LessonModel.DOUBLE_TWICE, listOf(7 to 4, 5 to 4, 9 to 4, 12 to 4),
        ),
        activity(
            "triple-doubling-ladder", "Triple-Doubling Ladder", "نردبانِ سه‌دوبرابر",
            "Carry the result forward through three doubles to make eight groups.", "حاصل را در سه دوبرابرِ پیاپی به گامِ بعد ببر تا هشت گروه بسازی.",
            "eight-triple-doubling", LessonModel.TRIPLE_DOUBLING, listOf(3 to 8, 6 to 8, 9 to 8, 12 to 8),
        ),
        activity(
            "known-facts-builder", "Known-Facts Builder", "سازندهٔ واقعیت‌های آشنا",
            "Use a known fact and account for the extra or missing group.", "از یک واقعیتِ آشنا استفاده کن و گروهِ اضافه یا کم‌شده را هم حساب کن.",
            "known-facts", LessonModel.BUILD_FROM_FACTS, listOf(6 to 7, 6 to 8, 3 to 8, 7 to 6),
        ),
        activity(
            "twelve-decomposition-lab", "Ten-and-Two Decomposition Lab", "آزمایشگاهِ بخش‌بندیِ ده‌به‌علاوه‌دو",
            "Build a twelve fact from ten groups plus two groups.", "واقعیتِ دوازده را از ده گروه و دو گروهِ دیگر بساز.",
            "twelve-decompose", LessonModel.TWELVE_DECOMPOSE, listOf(12 to 7, 12 to 8, 12 to 4, 12 to 9, 12 to 15),
        ),
        activity(
            "hundreds-place-value-explorer", "Hundreds Place-Value Explorer", "کاوشگرِ ارزش مکانیِ صدگان",
            "Rename factors as hundreds and scale by 100 and its multiples.", "عامل‌ها را به صدتا تغییرِ نام بده و در صد و مضرب‌هایش ضرب کن.",
            "hundred-place-value", LessonModel.PLACE_VALUE_HUNDRED, listOf(7 to 100, 7 to 200, 12 to 300, 24 to 200, 35 to 100),
        ),
        activity(
            "partial-products-grid", "Partial Products Grid", "جدولِ حاصل‌های جزئی",
            "Track all four tens-and-ones cross-products before adding.", "هر چهار ضربِ متقاطعِ دهگان و یکان را پیش از جمع پیگیری کن.",
            "partial-products", LessonModel.PARTIAL_PRODUCTS, listOf(14 to 23, 23 to 14, 27 to 16, 35 to 12),
        ),
        activity(
            "fact-family-switch", "Fact-Family Switch", "تغییرِ واقعیت‌های خانواده",
            "Switch between related multiplication and division equations.", "میانِ عبارت‌های مرتبطِ ضرب و تقسیم جابه‌جا شو.",
            "fact-family-division", LessonModel.FACT_FAMILY, listOf(3 to 4, 6 to 7, 5 to 8, 9 to 4),
        ),
        activity(
            "strategy-choice-challenge", "Strategy Choice Challenge", "چالشِ انتخابِ راهبرد",
            "Choose a valid strategy and verify every changed or split group.", "راهبردی درست انتخاب کن و همهٔ گروه‌های تغییرکرده یا بخش‌بندی‌شده را بررسی کن.",
            "choose-strategy", LessonModel.STRATEGY_CHOICE, listOf(19 to 6, 14 to 23, 8 to 7, 21 to 4),
        ),
        activity(
            "spaced-review-practice", "Spaced Skill Review", "مرورِ بافاصلهٔ مهارت",
            "Practise representative earlier facts here; use the due-review action to revisit skills selected from your saved history.", "اینجا واقعیت‌های پیشین را تمرین کن؛ برای بازگشت به مهارت‌های آماده، از گزینهٔ مرورِ سابقهٔ ذخیره‌شده کمک بگیر.",
            "spaced-review", LessonModel.SPACED_REVIEW, listOf(4 to 7, 6 to 8, 12 to 7, 14 to 23),
        ),
    )

    fun get(id: String): LearningActivity? = activities.firstOrNull { it.id == id }

    fun forLesson(lessonId: String): List<LearningActivity> = activities.filter { it.lessonId == lessonId }

    private fun activity(
        id: String,
        titleEn: String,
        titleFa: String,
        objectiveEn: String,
        objectiveFa: String,
        lessonId: String,
        model: LessonModel,
        challenges: List<Pair<Int, Int>>,
        optionalExtension: Boolean = false,
    ) = LearningActivity(
        id = id,
        title = BilingualText(titleEn, titleFa),
        objective = BilingualText(objectiveEn, objectiveFa),
        lessonId = lessonId,
        model = model,
        challenges = challenges.map { MultiplicationChallenge(it.first, it.second) },
        optionalExtension = optionalExtension,
    )
}

object ActivityEngine {
    fun task(activityId: String, index: Int): ActivityTask {
        require(index >= 0)
        val activity = requireNotNull(ActivityCatalog.get(activityId)) { "Unknown activity: $activityId" }
        val challenge = activity.challenges[index % activity.challenges.size]
        val answer = challenge.answer
        return ActivityTask(
            activity = activity,
            challenge = challenge,
            prompt = promptFor(activity.model, challenge),
            correctAnswer = answer,
            choices = answerChoices(answer, challenge),
            hint = hintFor(activity.model, challenge),
            solution = solutionFor(activity.model, challenge),
        )
    }

    fun fingerNine(multiplier: Int): FingerNineTrace {
        require(multiplier in 1..9)
        val left = multiplier - 1
        val right = 10 - multiplier
        return FingerNineTrace(multiplier, multiplier, left, right, left * 10 + right)
    }

    /** The table pattern is restricted to a single-digit multiplier from 1 through 9. */
    fun nineDigitPattern(multiplier: Int): NineDigitPattern {
        require(multiplier in 1..9)
        val tens = multiplier - 1
        val ones = 9 - tens
        val raw = tens * 10 + ones
        return NineDigitPattern(
            multiplier = multiplier,
            tensDigit = tens,
            onesDigit = ones,
            displayedProduct = if (multiplier == 1) 9 else raw,
            sumOfDigits = if (multiplier == 1) 9 else tens + ones,
        )
    }

    private fun answerChoices(answer: Long, challenge: MultiplicationChallenge): List<Long> {
        val choices = linkedSetOf(answer)
        val plausible = listOf(
            safeAdd(answer, 1L),
            (answer - 1L).coerceAtLeast(0L),
            safeAdd(answer, challenge.first.toLong()),
            safeAdd(answer, challenge.second.toLong()),
            safeAdd(answer, 10L),
            (answer - 10L).coerceAtLeast(0L),
            safeAdd(answer, 2L),
            (answer - 2L).coerceAtLeast(0L),
            0L,
            1L,
            2L,
            3L,
        )
        plausible.forEach { if (choices.size < ANSWER_CHOICES) choices += it }
        var candidate = 4L
        while (choices.size < ANSWER_CHOICES) {
            if (candidate != answer) choices += candidate
            if (candidate == Long.MAX_VALUE) throw ArithmeticException("answer-choice overflow")
            candidate += 1L
        }
        return choices.toList().sorted()
    }

    private fun safeAdd(value: Long, increment: Long): Long =
        if (value > Long.MAX_VALUE - increment) Long.MAX_VALUE else value + increment

    private fun promptFor(model: LessonModel, challenge: MultiplicationChallenge): BilingualText {
        val a = challenge.first
        val b = challenge.second
        return when (model) {
            LessonModel.EQUAL_GROUPS -> text("There are $a equal groups with $b objects in each. How many objects altogether?", "در هر کدام از $a گروهِ مساوی، $b چیز هست. روی‌هم چند چیز داریم؟")
            LessonModel.ARRAY_COMMUTATIVE, LessonModel.AREA_GRID -> text("An array has $a rows and $b columns. How many unit squares are there?", "آرایه‌ای $a ردیف و $b ستون دارد. چند مربعِ واحد در آن هست؟")
            LessonModel.NUMBER_LINE -> text("Start at zero. Make $a equal jumps of $b. Where do you land?", "از صفر شروع کن و $a پرشِ مساویِ ${b}تایی انجام بده. به کجا می‌رسی؟")
            LessonModel.DOUBLING -> text("Build $a × $b by doubling the previous result. What is the product?", "$a × $b را با دوبرابرکردنِ حاصلِ قبلی بساز. حاصل‌ضرب چیست؟")
            LessonModel.NINE_METHODS -> text("Find 9 × $b. Choose fingers, 10 groups minus one group, or the limited 1–9 digit pattern.", "۹ × $b را پیدا کن. از انگشتان، ده گروه منهای یک گروه یا الگوی محدودِ رقم‌های ۱ تا ۹ کمک بگیر.")
            LessonModel.ELEVEN_CARRY -> text("Find $a × 11. Add the middle digits and carry their tens when needed.", "$a × ۱۱ را پیدا کن. رقم‌های میانی را جمع کن و در صورت نیاز دهگان را منتقل کن.")
            LessonModel.DISTRIBUTIVE, LessonModel.PARTIAL_PRODUCTS -> text("Find $a × $b by splitting place values. Include every partial product.", "$a × $b را با بخش‌بندیِ ارزش مکانی پیدا کن. همهٔ حاصل‌های جزئی را حساب کن.")
            LessonModel.COMPENSATION -> text("Find $a × $b by rounding $a to a friendly ten, then compensate.", "$a × $b را با گردکردنِ $a به دهگانِ آشنا و جبرانِ اختلاف پیدا کن.")
            LessonModel.AREA_BOX -> text("Split both sides of the $a by $b rectangle. Add all four box areas.", "هر دو ضلعِ مستطیلِ $a در $b را بخش‌بندی کن. مساحتِ هر چهار خانه را جمع کن.")
            LessonModel.STANDARD_ALGORITHM -> text("Use the standard written method for $a × $b. Work through each place-value row and add the partial products.", "روشِ نوشتاریِ معمول را برای $a × $b به‌کار ببر. هر ردیفِ ارزش مکانی را انجام بده و حاصل‌های جزئی را جمع کن.")
            LessonModel.STANDARD_AND_INTERSECTION -> text("Explore $a × $b with diagonal groups. Carry between place values; this extension is optional.", "$a × $b را با گروه‌های قطری کاوش کن. میانِ مرتبه‌ها انتقال بده؛ این گسترش اختیاری است.")
            LessonModel.REAL_LIFE -> text("A story has $a equal packs with $b objects in each. How many objects altogether?", "داستان $a بستهٔ مساوی دارد و در هر کدام $b چیز است. روی‌هم چند چیز داریم؟")
            LessonModel.ZERO_ONE -> text("How many objects are in $a groups of $b? Explain what zero or one group means.", "$a گروهِ ${b}تایی چند چیز می‌شود؟ معنیِ صفر یا یک گروه را توضیح بده.")
            LessonModel.FIVE_FROM_TEN -> text("Use $a × 10 and halve it to find $a × 5.", "از $a × ۱۰ استفاده کن و آن را نصف کن تا $a × ۵ را پیدا کنی.")
            LessonModel.PLACE_VALUE_TEN -> text("What is $a × 10? Explain what happens to the place values.", "$a × ۱۰ چند می‌شود؟ با ارزش مکانی توضیح بده چه تغییری می‌کند.")
            LessonModel.DOUBLE_TWICE -> text("Double $a, then double again to build four groups. What is $a × 4?", "$a را دوبرابر کن و دوباره دوبرابر کن تا چهار گروه بسازی. $a × ۴ چند است؟")
            LessonModel.TRIPLE_DOUBLING -> text("Double $a three times, carrying each result forward. What is $a × 8?", "$a را سه بار دوبرابر کن و هر حاصل را به گامِ بعد ببر. $a × ۸ چند است؟")
            LessonModel.BUILD_FROM_FACTS -> text("Use a nearby known fact to find $a × $b. Include the group you split off.", "از یک واقعیتِ آشنای نزدیک برای پیدا کردنِ $a × $b استفاده کن. گروهِ جداشده را هم حساب کن.")
            LessonModel.TWELVE_DECOMPOSE -> text("Build $a × 12 from ten groups and two more groups.", "$a × ۱۲ را از ده گروه و دو گروهِ دیگر بساز.")
            LessonModel.PLACE_VALUE_HUNDRED -> text("Find $a × $b by counting hundreds and tracking place value.", "$a × $b را با شمردنِ صدتاها و دنبال‌کردنِ ارزش مکانی پیدا کن.")
            LessonModel.FACT_FAMILY -> text("Find $a × $b, then use the same total to write a related division fact.", "$a × $b را پیدا کن؛ بعد با همان تعداد کل یک تقسیمِ مرتبط بنویس.")
            LessonModel.STRATEGY_CHOICE -> text("Choose a sound strategy for $a × $b, then check that every group is counted.", "برای $a × $b راهبردی درست انتخاب کن و بررسی کن همهٔ گروه‌ها شمرده شده‌اند.")
            LessonModel.SPACED_REVIEW -> text("Revisit $a × $b. Choose a method and explain one step that helps you remember it.", "$a × $b را دوباره مرور کن. روشی برگزین و یک گامِ کمک‌کننده به یادآوری را توضیح بده.")
        }
    }

    private fun hintFor(model: LessonModel, challenge: MultiplicationChallenge): BilingualText {
        val a = challenge.first
        val b = challenge.second
        return when (model) {
            LessonModel.EQUAL_GROUPS -> text("Count the same number of objects in each of the $a groups.", "در هر یک از $a گروه، تعداد یکسانی چیز را بشمار.")
            LessonModel.ARRAY_COMMUTATIVE, LessonModel.AREA_GRID -> text("Count $a rows of $b, or turn the array and count $b rows of $a.", "$a ردیفِ ${b}تایی را بشمار؛ یا آرایه را بچرخان و $b ردیفِ ${a}تایی بشمار.")
            LessonModel.NUMBER_LINE -> text("Start at zero and make $a equal jumps of $b.", "از صفر شروع کن و $a پرشِ مساویِ ${b}تایی انجام بده.")
            LessonModel.DOUBLING -> text("Double the whole previous amount once for ×2, twice for ×4, and three times for ×8.", "برای ×۲ یک‌بار، برای ×۴ دو بار و برای ×۸ سه بار کلِ مقدارِ قبلی را دوبرابر کن.")
            LessonModel.NINE_METHODS -> text("Try 10 × $b − $b, or use one of the two limited 1–9 patterns.", "۱۰ × $b − $b را امتحان کن، یا یکی از دو الگوی محدودِ ۱ تا ۹ را به‌کار ببر.")
            LessonModel.ELEVEN_CARRY -> text("Keep the outside digits; add the middle digits, then carry any tens from that sum.", "رقم‌های کناری را نگه دار؛ رقم‌های میانی را جمع کن و دهگانِ حاصل را منتقل کن.")
            LessonModel.DISTRIBUTIVE, LessonModel.PARTIAL_PRODUCTS -> text("Split $a into tens and ones. Multiply both parts by $b, then add both results.", "$a را به دهگان و یکان بشکن. هر دو بخش را در $b ضرب و سپس حاصل‌ها را جمع کن.")
            LessonModel.COMPENSATION -> {
                val friendly = nearestTen(a)
                text("Use $friendly × $b, then undo the $a−$friendly group difference.", "$friendly × $b را حساب کن؛ بعد اختلافِ $a−$friendly گروه را جبران کن.")
            }
            LessonModel.AREA_BOX -> text("Split both factors into tens and ones; add all four box products.", "هر دو عامل را به دهگان و یکان بشکن؛ حاصلِ هر چهار خانه را جمع کن.")
            LessonModel.STANDARD_ALGORITHM -> text("Multiply by the ones digit first, then by each next place. Keep every row in its place and add the rows.", "اول در رقمِ یکان ضرب کن و سپس هر مرتبهٔ بعدی را انجام بده. هر ردیف را در جای خودش نگه دار و ردیف‌ها را جمع کن.")
            LessonModel.STANDARD_AND_INTERSECTION -> text("Work from the ones diagonal toward tens and hundreds; carry the extra groups forward.", "از قطرِ یکان به‌سوی دهگان و صدگان پیش برو؛ گروه‌های اضافه را به مرتبهٔ بعد منتقل کن.")
            LessonModel.REAL_LIFE -> text("Find how many equal groups there are and how many items are in each group.", "تعداد گروه‌های مساوی و تعداد چیزهای هر گروه را پیدا کن.")
            LessonModel.FIVE_FROM_TEN -> text("Find $a × 10, then halve that total.", "$a × ۱۰ را پیدا کن و سپس تعداد کل را نصف کن.")
            LessonModel.PLACE_VALUE_TEN -> text("Think of $a ones becoming $a tens.", "فکر کن $a یکان به $a دهگان تبدیل می‌شود.")
            LessonModel.ZERO_ONE -> text("Ask whether there are zero groups or one group.", "بپرس صفر گروه داریم یا یک گروه.")
            LessonModel.DOUBLE_TWICE -> text("Double $a once, then double that result again.", "$a را یک‌بار دوبرابر کن و حاصل را دوباره دوبرابر کن.")
            LessonModel.TRIPLE_DOUBLING -> text("Double the previous result three times, keeping each new result.", "هر حاصلِ تازه را نگه دار و حاصلِ قبلی را سه بار دوبرابر کن.")
            LessonModel.BUILD_FROM_FACTS -> text("Break a factor into a known fact plus the amount left over.", "یک عامل را به واقعیتِ آشنا به‌علاوهٔ بخشِ باقی‌مانده بشکن.")
            LessonModel.TWELVE_DECOMPOSE -> text("Use 10 × $b plus 2 × $b.", "از ۱۰ × $b به‌علاوهٔ ۲ × $b استفاده کن.")
            LessonModel.PLACE_VALUE_HUNDRED -> text("Rename each group as hundreds before multiplying.", "پیش از ضرب، هر گروه را به صدتا تغییرِ نام بده.")
            LessonModel.FACT_FAMILY -> text("Use the same total and ask how it splits into equal groups.", "همان تعداد کل را نگه دار و بپرس به چند گروهِ مساوی تقسیم می‌شود.")
            LessonModel.STRATEGY_CHOICE, LessonModel.SPACED_REVIEW -> text("Choose a method that accounts for every group, then check it another way.", "روشی انتخاب کن که همهٔ گروه‌ها را حساب کند؛ سپس از راهی دیگر بررسی‌اش کن.")
        }
    }

    private fun solutionFor(model: LessonModel, challenge: MultiplicationChallenge): BilingualText {
        val a = challenge.first
        val b = challenge.second
        val answer = challenge.answer
        return when (model) {
            LessonModel.NINE_METHODS -> text("$a × $b = 10 × $b − $b = $answer.", "$a × $b = ۱۰ × $b − $b = $answer.")
            LessonModel.DOUBLING -> {
                val multiplier = b
                val doubles = when (multiplier) { 2 -> 1; 4 -> 2; 8 -> 3; else -> 1 }
                val chain = MultiplicationEngine.doublingChain(a.toLong(), doubles).joinToString(" → ")
                text("$chain = $answer. Each arrow doubles the previous result.", "$chain = $answer. هر پیکان، حاصلِ قبلی را دوبرابر می‌کند.")
            }
            LessonModel.ZERO_ONE -> when {
                a == 0 || b == 0 -> text("A zero factor means the product is zero: $a × $b = 0.", "عاملِ صفر، حاصل را صفر می‌کند: $a × $b = ۰.")
                a == 1 -> text("There is one group of $b, so 1 × $b = $answer.", "یک گروهِ ${b}تایی داریم؛ پس ۱ × $b = $answer.")
                b == 1 -> text("Each of the $a groups has one object, so $a × 1 = $answer.", "در هر یک از $a گروه، یک چیز هست؛ پس $a × ۱ = $answer.")
                else -> text("$a × $b = $answer. Count the equal groups to check.", "$a × $b = $answer. برای بررسی، گروه‌های مساوی را بشمار.")
            }
            LessonModel.FIVE_FROM_TEN -> text("$a × 5 = ($a × 10) ÷ 2 = ${a * 10} ÷ 2 = $answer.", "$a × ۵ = ($a × ۱۰) ÷ ۲ = ${a * 10} ÷ ۲ = $answer.")
            LessonModel.PLACE_VALUE_TEN -> text("$a ones become $a tens: $a × 10 = $answer.", "$a یکان به $a دهگان تبدیل می‌شود: $a × ۱۰ = $answer.")
            LessonModel.DOUBLE_TWICE -> {
                val chain = MultiplicationEngine.doublingChain(a.toLong(), 2).joinToString(" → ")
                text("$chain = $answer. Two successive doubles make four groups.", "$chain = $answer. دو دوبرابرِ پیاپی، چهار گروه می‌سازد.")
            }
            LessonModel.TRIPLE_DOUBLING -> {
                val chain = MultiplicationEngine.doublingChain(a.toLong(), 3).joinToString(" → ")
                text("$chain = $answer. Three successive doubles make eight groups.", "$chain = $answer. سه دوبرابرِ پیاپی، هشت گروه می‌سازد.")
            }
            LessonModel.BUILD_FROM_FACTS -> {
                val knownGroups = if (a > 1) a - 1 else a
                val extraGroups = a - knownGroups
                val decomposition = if (extraGroups == 0) {
                    "$knownGroups × $b"
                } else {
                    "$knownGroups × $b + $extraGroups × $b"
                }
                text("$a × $b = $decomposition = $answer. Add every partial product.", "$a × $b = $decomposition = $answer. همهٔ حاصل‌های جزئی را جمع کن.")
            }
            LessonModel.TWELVE_DECOMPOSE -> text("12 × $b = (10 × $b) + (2 × $b) = ${b * 10} + ${b * 2} = $answer.", "۱۲ × $b = (۱۰ × $b) + (۲ × $b) = ${b * 10} + ${b * 2} = $answer.")
            LessonModel.PLACE_VALUE_HUNDRED -> {
                val hundredsPerGroup = b / 100
                val totalHundreds = MultiplicationEngine.wholeNumberProduct(a, hundredsPerGroup)
                text(
                    "$a × $b = $a groups of ${hundredsPerGroup} hundreds = ${totalHundreds} hundreds = $answer.",
                    "$a × $b = $a گروهِ ${hundredsPerGroup} صدتایی = ${totalHundreds} صدتا = $answer.",
                )
            }
            LessonModel.FACT_FAMILY -> text("$a × $b = $answer, so $answer ÷ $a = $b and $answer ÷ $b = $a.", "$a × $b = $answer؛ پس $answer ÷ $a = $b و $answer ÷ $b = $a.")
            LessonModel.COMPENSATION -> {
                val friendly = nearestTen(a)
                val correction = (a - friendly) * b
                val sign = if (correction >= 0) "+" else "−"
                val correctionAmount = kotlin.math.abs(correction)
                text("$friendly × $b $sign $correctionAmount = $answer.", "$friendly × $b $sign $correctionAmount = $answer.")
            }
            LessonModel.ELEVEN_CARRY -> {
                val trace = MultiplicationEngine.multiplyByEleven(a)
                text("$a × 11: ${trace.leftDigit} | ${trace.digitSum} | ${a % 10}; carry ${trace.carry} to get $answer.", "$a × ۱۱: ${trace.leftDigit} | ${trace.digitSum} | ${a % 10}؛ ${trace.carry} را منتقل کن تا $answer به‌دست آید.")
            }
            LessonModel.DISTRIBUTIVE, LessonModel.PARTIAL_PRODUCTS -> {
                val parts = MultiplicationEngine.placeValueParts(a)
                val terms = parts.joinToString(" + ") { part -> "($part × $b)" }
                text("$terms = $answer. Every part is included.", "$terms = $answer. همهٔ بخش‌ها در نظر گرفته شده‌اند.")
            }
            LessonModel.AREA_BOX -> {
                val parts = MultiplicationEngine.partialProducts(a, b)
                val products = parts.joinToString(" + ") { it.product.toString() }
                text("$a × $b = $products = $answer. The four boxes fill the rectangle.", "$a × $b = $products = $answer. چهار خانه با هم مستطیل را پُر می‌کنند.")
            }
            LessonModel.STANDARD_ALGORITHM -> {
                val rows = MultiplicationEngine.writtenMultiplication(a, b).rows
                val rowText = rows.joinToString(" + ") { it.partialProduct.toString() }
                text("$a × $b = $rowText = $answer. Keep each row aligned by place value.", "$a × $b = $rowText = $answer. هر ردیف را با ارزش مکانیِ درست هم‌تراز نگه دار.")
            }
            LessonModel.STANDARD_AND_INTERSECTION -> text("The place-value groups, including any carries, combine to $answer. This optional two-digit picture is not a general large-number shortcut.", "گروه‌های ارزش مکانی، همراه با انتقال‌ها، $answer می‌شوند. این تصویرِ دورقمیِ اختیاری میان‌بُری برای هر عددِ بزرگ نیست.")
            LessonModel.NUMBER_LINE -> text("$a jumps of $b land on $answer: ${MultiplicationEngine.numberLine(b, a).joinToString(", ")}.", "$a پرشِ ${b}تایی به $answer می‌رسد: ${MultiplicationEngine.numberLine(b, a).joinToString("، ")}.")
            else -> text("$a groups of $b make $answer. The visual and equation describe the same total.", "$a گروهِ ${b}تایی $answer می‌شود. شکل و عبارت، همان تعداد کل را نشان می‌دهند.")
        }
    }

    private fun nearestTen(value: Int): Int = ((value + 5) / 10) * 10

    private fun text(en: String, fa: String) = BilingualText(en, fa)

    private const val ANSWER_CHOICES = 4
}
