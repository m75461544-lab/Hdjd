package com.example.data

object QuestionBankCurated {
    val curatedQuestions: List<ExamQuestion> = listOf(
        // --- ستایش ---
        ExamQuestion(
            id = "cur_set_1",
            lessonId = "setayesh",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "در بیت «به نام کردگار هفت افلاک / که پیدا کرد آدم از کف خاک»، کدام نقش و حذف دستوری دیده می‌شود؟",
            options = listOf(
                "حذف مفعول به قرینه لفظی و نهاد محذوف در مصراع دوم",
                "حذف فعل به قرینه معنوی در مصراع اول و مسند بودن «آدم»",
                "حذف فعل به قرینه معنوی در مصراع اول و مفعول بودن «آدم»",
                "حذف متمم به قرینه معنوی و فک اضافه در «کردگار هفت افلاک»"
            ),
            correctIndex = 2,
            explanation = "در مصراع اول فعل «آغاز می‌کنم» به قرینه معنوی حذف شده است و در مصراع دوم «آدم» مفعول فعل «پیدا کرد» (آفرید) است.",
            bookletReference = "ستایش — ص ۲"
        ),
        ExamQuestion(
            id = "cur_set_2",
            lessonId = "setayesh",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "کدام گزینه درباره آرایه‌های ابیات ستایش («به نام کردگار») نادرست است؟",
            options = listOf(
                "میان «قوّت» و «قوت» جناس ناقص حرکتی برقرار است",
                "«گردنده ایوان» استعاره مصرحه از آسمان چرخان است",
                "مصرع «نمی‌دانم، نمی‌دانم الهی» تلمیح به اقرار عجز عارفانه و تکرار برای تاکید دارد",
                "میان «دانی» اول و دوم در بیت پایانی جناس تام با معانی کاملاً متضاد وجود دارد"
            ),
            correctIndex = 3,
            explanation = "در «تو دانی و تو دانی»، هر دو «دانی» به معنی «می‌دانی» و برای تکرار تاکیدی آمده‌اند، نه دو معنای کاملاً متضاد (در برخی قرائت‌ها دومی نیز تاکید دانش الهی است).",
            bookletReference = "ستایش — ص ۶ تا ۱۰"
        ),
        ExamQuestion(
            id = "cur_set_3",
            lessonId = "setayesh",
            category = QuestionCategory.TRUE_FALSE,
            difficulty = DifficultyLevel.STANDARD,
            prompt = "درست یا نادرست: واژه «حیوان» در بیت دوم ستایش عطار («پدید آورد از او بسیار حیوان») تنها به جانوران غیرانسان اشاره دارد.",
            options = listOf("درست است", "نادرست است (به معنای مطلق جاندار است)"),
            correctIndex = 1,
            explanation = "نادرست؛ واژه «حیوان» در متون کهن به معنای عامِ «جاندار / دارای حیات» به کار می‌رفت.",
            bookletReference = "ستایش — ص ۴"
        ),

        // --- درس ۱: چشمه ---
        ExamQuestion(
            id = "cur_l1_1",
            lessonId = "lesson_1",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "نقش دستوری واژه «چشمه» و «را» در مصرعِ «ز بخت خوشش چشمه را ره گسست» چیست؟",
            options = listOf(
                "چشمه مفعول است و «را» نشانه مفعول",
                "چشمه متمم است و «را» معادل «برای»",
                "چشمه مضاف‌الیه است و «را» نشانه فک اضافه (راهِ چشمه)",
                "چشمه نهاد است و «را» نشانه تاکید"
            ),
            correctIndex = 2,
            explanation = "«چشمه را ره» یعنی «راهِ چشمه»؛ بنابراین «را» فک اضافه است و واژه پیش از آن مضاف‌الیه می‌باشد.",
            bookletReference = "درس ۱ و قواعد درس ۲ — ص ۲۴ و ۴۹"
        ),
        ExamQuestion(
            id = "cur_l1_2",
            lessonId = "lesson_1",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "کدام جفت عبارت از دانش ادبی درس اول، به ترتیب «مجاز به علاقه محلیه» و «حس‌آمیزی» دارند؟",
            options = listOf(
                "چشمه به سنگ گفت / سر از پا نشناخت",
                "کلاس به سخن دبیر گوش داد / سخن تلخ تو دلم را آزرد",
                "قلم را برداشت / ایران در مسابقه پیروز شد",
                "دریا خروشید / کوهسار بلند"
            ),
            correctIndex = 1,
            explanation = "«کلاس» به جای دانش‌آموزانِ درون کلاس مجاز به علاقه محلیه (ظرف و مظروف) است و «سخن تلخ» شنوایی و چشایی را آمیخته است.",
            bookletReference = "دانش ادبی درس ۱ — ص ۳۳ تا ۳۸"
        ),
        ExamQuestion(
            id = "cur_l1_3",
            lessonId = "lesson_1",
            category = QuestionCategory.HISTORY_CONCEPT,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "درباره شعر «چشمه» نیما یوشیج و گنج حکمت «پیرایه خرد» کدام نکته کاملاً صحیح است؟",
            options = listOf(
                "چشمه در قالب شعر نیمایی سروده شده و ماهی عاجز با حیلت جان به در برد",
                "چشمه در قالب مثنوی سروده شده و ماهی «حازم» پیش از رسیدن صیادان آبگیر را ترک کرد",
                "چشمه سروده سهراب سپهری و پیرایه خرد از سیاست‌نامه است",
                "هر سه ماهی در پایان داستان پیرایه خرد نجات یافتند"
            ),
            correctIndex = 1,
            explanation = "شعر چشمه از سروده‌های اولیه نیما در قالب «مثنوی» است و در گنج حکمت کلیله و دمنه، ماهی حازم پیش از حادثه آبگیر را ترک کرد.",
            bookletReference = "درس ۱ — ص ۱۲ تا ۳۱"
        ),

        // --- درس ۲: از آموختن ننگ مدار ---
        ExamQuestion(
            id = "cur_l2_1",
            lessonId = "lesson_2",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "در کدام گزینه واژه «را» در نقش «متممی» (به جای حرف اضافه «به/برای») به کار رفته است؟",
            options = listOf(
                "هر که را توانی نیکویی کن",
                "سخن دانایان را به جان بشنو",
                "از آموختن ننگ مدار تا ننگ را از خود دور کنی",
                "چشمه را ره گسست"
            ),
            correctIndex = 0,
            explanation = "«هر که را توانی نیکویی کن» یعنی «به هر که می‌توانی نیکی کن» که «نیکویی» مفعول (یا جزئی از فعل مرکب) و «هر که» متمم با رای متممی است.",
            bookletReference = "درس ۲ — ص ۴۶ و ۴۹"
        ),
        ExamQuestion(
            id = "cur_l2_2",
            lessonId = "lesson_2",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "در عبارت «از آموختن ننگ مدار تا از ننگ رسته باشی»، زمان و وجه فعل «رسته باشی» و نقش «از آموختن» چیست؟",
            options = listOf(
                "ماضی بعید — مفعول",
                "ماضی نقلی التزامی (ماضی التزامی) — متمم",
                "مضارع التزامی — مسند",
                "ماضی استمراری — قید"
            ),
            correctIndex = 1,
            explanation = "«رسته باشی» (بن ماضی + ه + باشی) ماضی التزامی است و «از آموختن» گروه متممی است.",
            bookletReference = "درس ۲ — ص ۴۳ و ۵۴"
        ),

        // --- درس ۳: پاسداری از حقیقت ---
        ExamQuestion(
            id = "cur_l3_1",
            lessonId = "lesson_3",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "کدام گزینه تنها نمونه‌ای از «جناس ناقص افزایشی» به شمار می‌رود؟",
            options = listOf(
                "کار و یار / دشت و رشت",
                "مُهر و مِهر / گُل و گِل",
                "رام و آرام / دار و دیدار",
                "شیر (درنده) و شیر (خوراکی)"
            ),
            correctIndex = 2,
            explanation = "در جناس افزایشی یکی از دو واژه یک یا دو واج نسبت به دیگری بیشتر دارد (رام/آرام، دار/دیدار).",
            bookletReference = "دانش ادبی درس ۳ — ص ۷۱ و ۷۲"
        ),
        ExamQuestion(
            id = "cur_l3_2",
            lessonId = "lesson_3",
            category = QuestionCategory.TRUE_FALSE,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "درست یا نادرست: شعر «پاسداری از حقیقت» از سیدعلی موسوی گرمارودی در کتاب «خط خون» و با قالب نیمایی سروده شده است.",
            options = listOf("درست است", "نادرست است (از «گوشواره عرش» در قالب شعر سپید است)"),
            correctIndex = 1,
            explanation = "نادرست؛ این شعر در قالب «شعر سپید» و برگرفته از کتاب «گوشواره عرش» است.",
            bookletReference = "درس ۳ — ص ۶۱"
        ),

        // --- درس ۵: بیداد ظالمان + همای رحمت ---
        ExamQuestion(
            id = "cur_l5_1",
            lessonId = "lesson_5",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "در مصراع «علی ای همای رحمت تو چه آیتی خدا را»، ترکیب «همای رحمت» و کاربرد «را» به ترتیب کدام است؟",
            options = listOf(
                "استعاره مکنیه — رای مفعولی",
                "تشبیه بلیغ اضافی — رای فک اضافه (آیتِ خدا)",
                "تشبیه ۴ رکنی — رای متممی",
                "ایهام تناسب — رای تاکید"
            ),
            correctIndex = 1,
            explanation = "«همای رحمت» تشبیه بلیغ اضافی (رحمت به هما تشبیه شده یا هما در اضافه به رحمت) و «آیتی خدا را» با رای فک اضافه یعنی «آیتِ خدا».",
            bookletReference = "شعرخوانی همای رحمت — ص ۸۷ و ۹۷"
        ),
        ExamQuestion(
            id = "cur_l5_2",
            lessonId = "lesson_5",
            category = QuestionCategory.VERSE_MEANING,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "بیت «آن کس که اسب داشت غبارش فرو نشست / گَردِ سمِ خران شما نیز بگذرد» از سیف فرغانی چه پیامی را به ستمگران منتقل می‌کند؟",
            options = listOf(
                "اهمیت پرورش اسب‌های تیزرو در جنگ‌های مغولی",
                "زوال حتمی شوکت پوشالی ستمگران پست، همان‌گونه که قدرتمندان بزرگ پیشین نابود شدند",
                "تحسین حاکمان مغول برای سرعت لشکرکشی",
                "دعوت به صبر و تسلیم دائمی در برابر بی‌عدالتی"
            ),
            correctIndex = 1,
            explanation = "شاعر ستمگران را با کنایه «خران» تحقیر می‌کند و یادآور می‌شود حتی صاحبان شکوه گذشته رفتند و گرد و غبار قدرت شما نیز ناپایدار است.",
            bookletReference = "درس ۵ — ص ۷۹"
        ),

        // --- درس ۶: مهر و وفا ---
        ExamQuestion(
            id = "cur_l6_1",
            lessonId = "lesson_6",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "در کدام بیت نقش ضمیر متصل «ـش» با سایر گزینه‌ها متفاوت است؟",
            options = listOf(
                "خداش در همه حال از بلا نگه دارد",
                "فرشته‌ات به دو دست دعا نگه دارد (با مقایسه ضمیر مفعولی)",
                "چو دست‌یافت، دلش را به مهر روشن کرد",
                "عزیز مصرش خواندند و بر تخت نشاندند"
            ),
            correctIndex = 2,
            explanation = "در گزینه سوم «دلش» به معنای «دلِ او» است و «ـش» نقش مضاف‌الیه دارد؛ در حالی که در سایر موارد («خداش نگه دارد»، «فرشته‌ات نگه دارد»، «عزیز مصرش خواندند») ضمیر متصل نقش مفعولی دارد!",
            bookletReference = "درس ۶ و قواعد ضمیر — ص ۱۲۲ و ۱۲۳"
        ),
        ExamQuestion(
            id = "cur_l6_2",
            lessonId = "lesson_6",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "کدام گزینه تعریف دقیق «ایهام تناسب» بر اساس جدول و آموزش صفحه ۱۲۵ جزوه است؟",
            options = listOf(
                "هر دو معنای واژه مستقیماً در جمله معنای درست و هم‌وزن می‌سازند",
                "تنها یک معنی واژه در عبارت اراده می‌شود، اما معنای دوم آن با واژه‌ای دیگر در بیت تناسب (مراعات نظیر) می‌سازد",
                "تکرار دو بارِ یک واژه در مصراع‌های جدا با دو معنی متفاوت",
                "آوردن دلیل تخیلی برای پدیده طبیعی"
            ),
            correctIndex = 1,
            explanation = "در ایهام تناسب فقط یکی از دو معنی در بافت جمله درست است و معنی دورتر صرفاً با واژه‌های دیگر بیت شبکه تناسب می‌سازد.",
            bookletReference = "درس ۶ — ص ۱۲۵"
        ),

        // --- درس ۷: جمال و کمال ---
        ExamQuestion(
            id = "cur_l7_1",
            lessonId = "lesson_7",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "در عبارت‌های «رحمت و محبت»، «رحیم و شفیق» و «پیراسته و آراسته» نوع سجع به ترتیب کدام است؟",
            options = listOf(
                "متوازی، مطرف، متوازن",
                "مطرف، متوازن، متوازی",
                "متوازن، متوازی، مطرف",
                "مطرف، متوازی، متوازن"
            ),
            correctIndex = 1,
            explanation = "«رحمت/محبت» تنها در حرف آخر یکسانند (مطرف)؛ «رحیم/شفیق» تنها هم‌وزن و در واج پایانی متفاوت‌اند (متوازن)؛ «پیراسته/آراسته» هم‌وزن و هم‌حرف‌روی هستند (متوازی).",
            bookletReference = "درس ۷ — ص ۱۳۹ و ۱۴۰"
        ),

        // --- درس ۸: سفر به بصره ---
        ExamQuestion(
            id = "cur_l8_1",
            lessonId = "lesson_8",
            category = QuestionCategory.WORD_MEANING,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "بر اساس مبحث تحول معنایی واژگان (ص ۱۵۶–۱۵۸)، واژه‌های «شوخ» و «رعنا» در متون کهن فارسی به چه معنا بوده‌اند؟",
            options = listOf(
                "شوخ = زیبا و خوش‌قد / رعنا = بذله‌گو",
                "شوخ = چرک و آلودگی / رعنا = نادان و سست‌رای",
                "هر دو متروک شده و امروز کاربردی ندارند",
                "هر دو بدون هیچ تغییر معنایی از گذشته مانده‌اند"
            ),
            correctIndex = 1,
            explanation = "«شوخ» در قدیم به معنای چرک و کثافت و «رعنا» به معنای نادان و سبک‌سر بود که امروزه هر دو تحول معنایی مثبت یا جدید یافته‌اند.",
            bookletReference = "درس ۸ — ص ۱۵۶ تا ۱۵۸"
        ),

        // --- درس ۹: کلاس نقاشی ---
        ExamQuestion(
            id = "cur_l9_1",
            lessonId = "lesson_9",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "در کدام گزینه هر سه کاربردِ «واو» (عطف، ربط، میان‌وند) به ترتیب آمده است؟",
            options = listOf(
                "دفتر و مداد / آمد و دید / گفت‌وگو",
                "گفت‌وگو / دفتر و مداد / آمد و دید",
                "آمد و دید / گفت‌وگو / دفتر و مداد",
                "سروکار / جست‌وجو / شب و روز"
            ),
            correctIndex = 0,
            explanation = "«دفتر و مداد» (عطف دو اسم هم‌نقش)، «آمد و دید» (ربط دو جمله)، «گفت‌وگو» (میان‌وند ساخت واژه مرکب).",
            bookletReference = "درس ۹ — ص ۱۷۶"
        ),

        // --- درس ۱۰: دریادلان صف‌شکن ---
        ExamQuestion(
            id = "cur_l10_1",
            lessonId = "lesson_10",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "کدام گزینه «جمله مرکب» با پیوند وابسته‌ساز است؟",
            options = listOf(
                "غواصان به آب زدند و از اروندرود گذشتند",
                "هوا تاریک بود اما رزمندگان دلیر پیش رفتند",
                "حسرت نبرم به خواب آن مرداب / کآرام درون دشت شب خفته است",
                "سپیده‌دم در کرانه اروند فرا رسید"
            ),
            correctIndex = 2,
            explanation = "در گزینه سوم «کآرام» مخفف «که آرام» با پیوند وابسته‌ساز «که» جمله پیرو صفتی ساخته است؛ گزینه‌های اول و دوم با پیوندهای هم‌پایه‌ساز («و»، «اما») دو جمله هم‌پایه‌اند.",
            bookletReference = "درس ۱۰ — ص ۱۸۷ و ۱۹۰"
        ),

        // --- درس ۱۱: خاک آزادگان ---
        ExamQuestion(
            id = "cur_l11_1",
            lessonId = "lesson_11",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "کدام مصراع یا جمله به «شیوه عادی» سروده یا نوشته شده است؟",
            options = listOf(
                "به خون گر کشی خاک من، دشمن من",
                "بجوشد گل اندر گل از گلشن من",
                "که از شعله خیزد سر روشن من",
                "مردمِ آزاده از خاک وطن پاسداری می‌کنند"
            ),
            correctIndex = 3,
            explanation = "در سه گزینه اول به خاطر ضرورت وزن و بلاغت، جای فعل، متمم و نهاد جابه‌جا شده (شیوه بلاغی)، اما گزینه چهارم دقیقاً نظم نثر معیار (نهاد + متمم + فعل در پایان) را دارد.",
            bookletReference = "درس ۱۱ — ص ۲۰۵ و ۲۰۶"
        ),

        // --- درس ۱۲: رستم و اشکبوس ---
        ExamQuestion(
            id = "cur_l12_1",
            lessonId = "lesson_12",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "چهار زمینه اصلی حماسه در آموزش صفحه ۲۳۳ جزوه کدام‌اند؟",
            options = listOf(
                "عاشقانه، عرفانی، تعلیمی، طنز",
                "داستانی، قهرمانی، ملی، خرق عادت (فراواقعی)",
                "قافیه، ردیف، جناس، سجع",
                "تاریخی، جغرافیایی، فلسفی، مذهبی"
            ),
            correctIndex = 1,
            explanation = "حماسه بر پایه چهار زمینه داستانی، قهرمانی، ملی و خرق عادت استوار است و اغلب با اغراق همراه می‌شود.",
            bookletReference = "درس ۱۲ — ص ۲۳۳ تا ۲۳۵"
        ),

        // --- درس ۱۳: گردآفرید ---
        ExamQuestion(
            id = "cur_l13_1",
            lessonId = "lesson_13",
            category = QuestionCategory.WORD_MEANING,
            difficulty = DifficultyLevel.STANDARD,
            prompt = "واژه‌های «دِرع»، «فروهِشت» و «لختی» در رزم گردآفرید به ترتیب چه معنایی دارند؟",
            options = listOf(
                "شمشیر، پوشید، فراوان",
                "زره جنگی، آویخت/رها کرد، اندکی",
                "سپر، بست، ناگهان",
                "کلاه‌خود، شکست، بسیار"
            ),
            correctIndex = 1,
            explanation = "«درع» زره، «فرو هشت» رها/آویزان کرد و «لختی» یعنی اندکی (ص ۲۴۳–۲۵۵).",
            bookletReference = "درس ۱۳ — ص ۲۴۳ تا ۲۵۵"
        ),

        // --- درس ۱۴: طوطی و بقال ---
        ExamQuestion(
            id = "cur_l14_1",
            lessonId = "lesson_14",
            category = QuestionCategory.LITERARY_DEVICE,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "بیت «کار پاکان را قیاس از خود مگیر / گرچه ماند در نبشتن شیر و شیر» دربردارنده کدام ویژگی ادبی و مفهومی است؟",
            options = listOf(
                "جناس ناقص حرکتی و ستایش قیاس ظاهری",
                "جناس تام («شیر و شیر») و اسلوب تمثیل در نقد قیاس سطحی",
                "سجع متوازن و تشبیه بلیغ اضافی",
                "ایهام تناسب و حسن تعلیل"
            ),
            correctIndex = 1,
            explanation = "دو واژه «شیر» (درنده) و «شیر» (نوشیدنی) هم‌نگاره و جناس تام‌اند و خطای طوطی در قیاس خودش با درویش جولقی را تبیین می‌کنند.",
            bookletReference = "درس ۱۴ — ص ۲۸۳"
        ),

        // --- درس ۱۶: خسرو + طراران ---
        ExamQuestion(
            id = "cur_l16_1",
            lessonId = "lesson_16",
            category = QuestionCategory.HISTORY_CONCEPT,
            difficulty = DifficultyLevel.STANDARD,
            prompt = "در داستان «خسرو» (عبدالحسین وجدانی) و روان‌خوانی «طرّاران» (عوفی)، کدام عبارت صحیح است؟",
            options = listOf(
                "خسرو با تشویق میرزا مسیح‌خان تا پایان عمر از هر لغزشی مصون ماند",
                "خسرو با وجود استعداد خواندن گلستان و قهرمانی کشتی به دام رفیق ناباب و اعتیاد افتاد",
                "طراران بغداد کتابی تاریخی درباره نبردهای رستم است",
                "کیف حلبی مرباجات متعلق به یکی از طراران بغداد بود"
            ),
            correctIndex = 1,
            explanation = "خسرو نوجوانی بااستعداد بود که غزل و گلستان را در محضر میرزا مسیح‌خان می‌خواند و قهرمان کشتی شد، اما گرفتار اعتیاد گردید.",
            bookletReference = "درس ۱۶ — ص ۲۹۱ تا ۳۰۶"
        ),

        // --- درس ۱۷: سپیده‌دم + مزار شاعر ---
        ExamQuestion(
            id = "cur_l17_1",
            lessonId = "lesson_17",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.ADVANCED,
            prompt = "در عبارت «تو را جنوب نامیدم»، نقش دستوری واژه‌های «تو» و «جنوب» به ترتیب کدام است؟",
            options = listOf(
                "نهاد و مفعول",
                "مفعول و مسند (فعل دوپاره مسندساز)",
                "متمم و مضاف‌الیه",
                "منادا و مسند"
            ),
            correctIndex = 1,
            explanation = "فعل «نامیدن» در معنای لقب دادن هم مفعول («تو را») و هم مسند («جنوب») می‌پذیرد.",
            bookletReference = "درس ۱۷ و نکات مسند — ص ۵۲ و ۳۱۱"
        ),

        // --- درس ۱۸: عظمت نگاه + نیایش ---
        ExamQuestion(
            id = "cur_l18_1",
            lessonId = "lesson_18",
            category = QuestionCategory.GRAMMAR_SYNTAX,
            difficulty = DifficultyLevel.CONCEPTUAL_TRAP,
            prompt = "در جمله «ما بی تو هیچیم» (نیایش الهی خواجه عبدالله انصاری) و عبارت «بدان می‌نگری»، تجزیه دستوری صحیح کدام است؟",
            options = listOf(
                "«هیچ» مفعول و «بدان» فعل ماضی است",
                "«هیچ» مسند برای فعل اسنادی «ـیم» (هستیم) و «بدان» ترکیبِ حرف اضافه «به» + «آن» (متمم) است",
                "«هیچ» قید مقدار و «بدان» صفت اشاره است",
                "«هیچیم» فعل لازم غیر اسنادی است"
            ),
            correctIndex = 1,
            explanation = "«ـیم» در «هیچیم» مخفف فعل اسنادی «هستیم» و «هیچ» مسند آن است؛ «بدان» نیز شکل ادبی «به آن» (متمم) است.",
            bookletReference = "درس ۱۸ و نیایش — ص ۳۲۵ تا ۳۳۳"
        )
    )
}
