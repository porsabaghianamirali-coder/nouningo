package com.example.data

object BooksCatalogData {

    val books: List<FamousBook> = listOf(
        FamousBook(
            id = "english_grammar_in_use",
            titleEn = "English Grammar in Use",
            titleFa = "گرامر انگلیسی در کاربرد (مورفی آبی)",
            author = "Raymond Murphy",
            publisher = "Cambridge University Press",
            category = BookCategory.GRAMMAR,
            levelRange = "B1 – B2",
            rating = 4.9f,
            accentHex = 0xFF1D6FE2,
            secondaryHex = 0xFF0EA5E9,
            shortTaglineFa = "پرفروش‌ترین و محبوب‌ترین کتاب خودآموز گرامر جهان",
            fullDescriptionFa = "کتاب معروف «گرامر آبی کمبریج» نوشته ریموند مورفی، استاندارد طلایی یادگیری گرامر انگلیسی در سراسر دنیاست. هر درس در دو صفحه طراحی شده: صفحه سمت چپ توضیح بسیار ساده و مصور گرامر با مثال‌های واقعی و صفحه سمت راست تمرین‌های هدفمند همراه با پاسخنامه کامل در انتهای کتاب.",
            keyTopicsFa = listOf(
                "تمام زمان‌های انگلیسی با مقایسه دقیق کاربردها",
                "افعال وجهی (Modals)، مجهول و جملات شرطی",
                "حروف اضافه، عبارات فعلی و ساختارهای پیوندی",
                "بیش از ۱۴۵ درس مستقل با قابلیت مطالعه غیرخطی"
            ),
            bestForFa = "زبان‌آموزان سطح متوسط (Intermediate) که می‌خواهند گرامر را اصولی، خودآموز و بدون پیچیدگی مسلط شوند."
        ),
        FamousBook(
            id = "oxford_word_skills",
            titleEn = "Oxford Word Skills",
            titleFa = "مهارت‌های واژگان آکسفورد (سه سطح)",
            author = "Ruth Gairns & Stuart Redman",
            publisher = "Oxford University Press",
            category = BookCategory.VOCABULARY,
            levelRange = "A1 – C1",
            rating = 4.9f,
            accentHex = 0xFF2563EB,
            secondaryHex = 0xFF38BDF8,
            shortTaglineFa = "یادگیری کاربردی هزاران واژه در بافت واقعی زندگی",
            fullDescriptionFa = "مجموعه سه‌جلدی Oxford Word Skills (سطوح Basic، Intermediate و Advanced) واژگان انگلیسی را نه به‌صورت لیست خشک، بلکه درون دیالوگ‌ها و متن‌های طبیعی روزمره آموزش می‌دهد. هر درس شامل بخش Spotlight برای نکات ظریف و تمرین‌های تثبیت حافظه است.",
            keyTopicsFa = listOf(
                "واژگان موضوعی: سفر، کار، احساسات، رسانه و دانشگاه",
                "اصطلاحات محاوره‌ای و کالوکیشن‌های طبیعی",
                "تلفظ دقیق و تفاوت کاربردهای رسمی و غیررسمی",
                "بیش از ۲۰۰۰ واژه و عبارت کلیدی در هر جلد"
            ),
            bestForFa = "کسانی که می‌خواهند دایره لغات فعال خود را در مکالمه و نوشتار به‌صورت اصولی گسترش دهند."
        ),
        FamousBook(
            id = "504_essential_words",
            titleEn = "504 Absolutely Essential Words",
            titleFa = "۵۰۴ واژه کاملاً ضروری انگلیسی",
            author = "Murray Bromberg, Julius Liebb & Arthur Traiger",
            publisher = "Barron's Educational Series",
            category = BookCategory.VOCABULARY,
            levelRange = "B1 – C1",
            rating = 4.7f,
            accentHex = 0xFF0284C7,
            secondaryHex = 0xFF60A5FA,
            shortTaglineFa = "کلاسیک‌ترین منبع لغات کلیدی برای آزمون‌ها و متون",
            fullDescriptionFa = "کتاب کلاسیک ۵۰۴ در ۴۲ درس (هر درس ۱۲ واژه) مهم‌ترین کلمات پرتکرار در مقالات، اخبار، فیلم‌ها و آزمون‌های زبان را ارائه می‌دهد. هر کلمه با سه جمله مثال، یک داستان کوتاه خواندنی و تمرین‌های جای‌خالی و انتخاب کلمه همراه است.",
            keyTopicsFa = listOf(
                "۴۲ درس منظم هر کدام شامل ۱۲ واژه ضروری",
                "متن داستانی کوتاه در پایان هر درس برای درک بافت",
                "تمرین‌های مروری (Word Review) پس از هر ۶ درس",
                "مناسب برای آمادگی تافل، آیلتس و کنکور زبان"
            ),
            bestForFa = "داوطلبان آزمون‌های بین‌المللی و زبان‌آموزانی که به یک برنامه منظم ۴۲ روزه واژگان علاقه دارند."
        ),
        FamousBook(
            id = "american_english_file",
            titleEn = "American English File",
            titleFa = "مجموعه جامع امریکن انگلیش فایل",
            author = "Christina Latham-Koenig & Clive Oxenden",
            publisher = "Oxford University Press",
            category = BookCategory.IELTS_GENERAL,
            levelRange = "A1 – C1",
            rating = 4.9f,
            accentHex = 0xFF1E40AF,
            secondaryHex = 0xFF3B82F6,
            shortTaglineFa = "بهترین مجموعه چهارمهارتی با تمرکز ویژه بر مکالمه",
            fullDescriptionFa = "سری کتاب‌های American English File از سطح Starter تا سطح ۵، هر چهار مهارت Listening، Speaking، Reading و Writing را به‌طور متوازن با لهجه آمریکایی آموزش می‌دهد. طراحی جذاب، موضوعات به‌روز و تمرین‌های تلفظ منظم، آن را به محبوب‌ترین کتاب آموزشگاه‌ها تبدیل کرده است.",
            keyTopicsFa = listOf(
                "آموزش هم‌زمان گرامر، واژگان و تلفظ در هر درس",
                "بخش‌های Practical English برای موقعیت‌های واقعی",
                "فایل‌های صوتی و ویدیویی متنوع با لهجه طبیعی",
                "کتاب کار (Workbook) قوی برای تمرین خانگی"
            ),
            bestForFa = "تمام زبان‌آموزانی که یک مسیر کامل و چهارمهارتی از پایه تا پیشرفته با لهجه آمریکایی می‌خواهند."
        ),
        FamousBook(
            id = "tactics_for_listening",
            titleEn = "Tactics for Listening",
            titleFa = "تاکتیک‌های تقویت مهارت شنیداری",
            author = "Jack C. Richards",
            publisher = "Oxford University Press",
            category = BookCategory.LISTENING_SPEAKING,
            levelRange = "A1 – B2",
            rating = 4.8f,
            accentHex = 0xFF0891B2,
            secondaryHex = 0xFF22D3EE,
            shortTaglineFa = "سه‌گانه بی‌نظیر برای تقویت گوش و درک مکالمات واقعی",
            fullDescriptionFa = "مجموعه سه‌جلدی Tactics for Listening (Basic، Developing و Expanding) نوشته جک ریچاردز، مهارت شنیداری شما را از طریق مکالمات کوتاه و واقعی روزمره (خرید، تلفن، رستوران، سفر، اخبار) به‌صورت پله‌پله تقویت می‌کند.",
            keyTopicsFa = listOf(
                "۲۴ درس موضوعی در هر سطح با تمرین‌های تدریجی",
                "تمرکز بر تشخیص جزئیات، لحن گوینده و ایده اصلی",
                "بخش Pronunciation & Dictation در پایان هر واحد",
                "مناسب برای رفع مشکل نفهمیدن صحبت سریع نیتیوها"
            ),
            bestForFa = "زبان‌آموزانی که متن را خوب می‌فهمند اما در شنیدن مکالمات طبیعی و فایل‌های صوتی چالش دارند."
        ),
        FamousBook(
            id = "practical_english_usage",
            titleEn = "Practical English Usage",
            titleFa = "کاربرد عملی زبان انگلیسی (مرجع مایکل سوان)",
            author = "Michael Swan",
            publisher = "Oxford University Press",
            category = BookCategory.GRAMMAR,
            levelRange = "B2 – C2",
            rating = 4.8f,
            accentHex = 0xFF3730A3,
            secondaryHex = 0xFF6366F1,
            shortTaglineFa = "دایره‌المعارف دقیق پاسخ به تمام ظرایف و استثناهای انگلیسی",
            fullDescriptionFa = "اثر ماندگار مایکل سوان یک کتاب مرجع تمام‌عیار برای حل تمام ابهامات گرامری و واژگانی است. هر زمان بین دو ساختار شک داشتید (مثلاً تفاوت big و large یا کاربرد دقیق subjunctive)، این کتاب با دقت علمی و مثال‌های شفاف پاسخ می‌دهد.",
            keyTopicsFa = listOf(
                "بیش از ۶۰۰ مدخل تخصصی درباره نکات حساس گرامر",
                "مقایسه انگلیسی بریتانیایی و آمریکایی",
                "تحلیل اشتباهات رایج زبان‌آموزان غیربومی",
                "منبع شماره یک مدرسان و دانشجویان مترجمی و آیلتس"
            ),
            bestForFa = "زبان‌آموزان سطح متوسط رو به بالا، پیشرفته و مدرسان زبان به عنوان کتاب مرجع همیشگی."
        ),
        FamousBook(
            id = "4000_essential_words",
            titleEn = "4000 Essential English Words",
            titleFa = "۴۰۰۰ واژه ضروری زبان انگلیسی (۶ جلدی)",
            author = "Paul Nation",
            publisher = "Compass Publishing",
            category = BookCategory.VOCABULARY,
            levelRange = "A1 – C1",
            rating = 4.8f,
            accentHex = 0xFF0369A1,
            secondaryHex = 0xFF38BDF8,
            shortTaglineFa = "پوشش ۹۰ درصد واژگان متون عمومی و آکادمیک",
            fullDescriptionFa = "این مجموعه شش‌جلدی توسط پروفسور پل نیشن (برجسته‌ترین پژوهشگر یادگیری واژگان) طراحی شده است. هر جلد ۶۰۰ واژه پرتکرار را با تصویر، تعریف ساده انگلیسی، جمله مثال و داستان خواندنی در پایان هر درس آموزش می‌دهد.",
            keyTopicsFa = listOf(
                "پربسامدترین کلمات زبان انگلیسی بر اساس پژوهش علمی",
                "داستان‌های جذاب و کوتاه برای تثبیت واژگان در حافظه بلندمدت",
                "تلفظ صوتی شفاف برای همه کلمات و داستان‌ها",
                "پیشرفت تدریجی از سطح کاملاً مبتدی تا آکادمیک"
            ),
            bestForFa = "کسانی که می‌خواهند با روشی علمی، تصویری و داستانی دایره لغات خود را از صفر تا ۴۰۰۰ کلمه کلیدی برسانند."
        ),
        FamousBook(
            id = "english_collocations_in_use",
            titleEn = "English Collocations in Use",
            titleFa = "همایندها و ترکیب‌های طبیعی انگلیسی",
            author = "Michael McCarthy & Felicity O'Dell",
            publisher = "Cambridge University Press",
            category = BookCategory.VOCABULARY,
            levelRange = "B1 – C2",
            rating = 4.9f,
            accentHex = 0xFF1D4ED8,
            secondaryHex = 0xFF60A5FA,
            shortTaglineFa = "راز طبیعی و بومی صحبت کردن به انگلیسی",
            fullDescriptionFa = "یکی از مهم‌ترین دلایل غیرطبیعی به نظر رسیدن مکالمه، اشتباه در ترکیب کلمات است (مثلاً گفتن do a mistake به‌جای make a mistake). این کتاب از سری محبوب In Use کمبریج، صدها کالوکیشن طبیعی و حرفه‌ای را در ۶۰ درس کاربردی آموزش می‌دهد.",
            keyTopicsFa = listOf(
                "ترکیب‌های طبیعی فعل+اسم و صفت+اسم",
                "بخش‌های اختصاصی برای Writing و Speaking آیلتس",
                "هشدارهای اشتباهات رایج زبان‌آموزان",
                "تمرین‌های کاربردی با پاسخنامه کامل"
            ),
            bestForFa = "زبان‌آموزان B1 به بالا و داوطلبان آیلتس که به دنبال نمره ۷ به بالا در واژگان و مکالمه هستند."
        ),
        FamousBook(
            id = "speakout",
            titleEn = "Speakout (with BBC)",
            titleFa = "اسپیک‌اوت — آموزش مکالمه با ویدیوهای BBC",
            author = "Antonia Clare & JJ Wilson",
            publisher = "Pearson & BBC",
            category = BookCategory.LISTENING_SPEAKING,
            levelRange = "A1 – C1",
            rating = 4.8f,
            accentHex = 0xFF0E7490,
            secondaryHex = 0xFF38BDF8,
            shortTaglineFa = "مکالمه واقعی بریتانیایی و بین‌المللی با مستندهای BBC",
            fullDescriptionFa = "حاصل همکاری انتشارات پیرسون و شبکه BBC؛ کتاب Speakout با بهره‌گیری از مصاحبه‌های خیابانی واقعی و کلیپ‌های مستند، زبان‌آموز را با انگلیسی اصیل، لهجه‌های متنوع و تکنیک‌های مکالمه روان آشنا می‌کند.",
            keyTopicsFa = listOf(
                "تمرکز ویژه بر گفت‌وگوهای واقعی و مصاحبه‌های خیابانی",
                "تقویت هم‌زمان شنیداری لهجه‌های مختلف انگلیسی",
                "بخش‌های Speaking Function برای موقعیت‌های اجتماعی و کاری",
                "ساختار منظم از سطح Starter تا Advanced"
            ),
            bestForFa = "علاقه‌مندان به انگلیسی اصیل بریتانیایی و یادگیری مکالمه از طریق محتوای واقعی و مستند."
        ),
        FamousBook(
            id = "cambridge_ielts",
            titleEn = "Cambridge IELTS Authentic Practice Tests",
            titleFa = "مجموعه آزمون‌های رسمی کمبریج آیلتس",
            author = "Cambridge Assessment English",
            publisher = "Cambridge University Press",
            category = BookCategory.IELTS_GENERAL,
            levelRange = "B2 – C2",
            rating = 4.9f,
            accentHex = 0xFF1E3A8A,
            secondaryHex = 0xFF2563EB,
            shortTaglineFa = "معتبرترین منبع شبیه‌سازی دقیق آزمون رسمی آیلتس",
            fullDescriptionFa = "مجموعه رسمی آزمون‌های واقعی آیلتس (به‌ویژه جلدهای ۱۴ تا ۱۹) دقیقاً همان ساختار، سطح دشواری و سبک سوالات آزمون اصلی IELTS را در اختیار داوطلبان قرار می‌دهد. شامل پاسخنامه تشریحی، متن فایل‌های شنیداری و نمونه رایتینگ‌های نمره‌دهی‌شده.",
            keyTopicsFa = listOf(
                "۴ آزمون کامل و استاندارد در هر جلد (آکادمیک و جنرال)",
                "نمونه پاسخ‌های Writing همراه با تحلیل مصحح رسمی",
                "فایل‌های صوتی با لهجه‌های بریتانیایی، استرالیایی و آمریکایی",
                "ضروری‌ترین منبع برای مدیریت زمان و کسب نمره هدف"
            ),
            bestForFa = "داوطلبان آزمون آیلتس (آکادمیک یا جنرال) در ۳ تا ۶ ماه پایانی پیش از آزمون."
        )
    )
}
