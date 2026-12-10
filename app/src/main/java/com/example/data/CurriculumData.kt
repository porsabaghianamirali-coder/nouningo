package com.example.data

object CurriculumData {

    val allLessons: List<Lesson> = listOf(
        // ==================== LISTENING (4 Lessons) ====================
        Lesson(
            id = "listening_1",
            skill = SkillType.LISTENING,
            lessonNumber = 1,
            titleFa = "سفارش در کافه و رستوران",
            titleEn = "Ordering at a Coffee Shop",
            level = "A1",
            durationMinutes = 6,
            introFa = "در این درس یاد می‌گیرید جملات رایج باریستا و سفارش نوشیدنی در کافه را با تلفظ طبیعی تشخیص دهید.",
            audioTranscript = "Good morning! Welcome to Blue Sky Cafe. Would you like your cappuccino for here or to go? We also have fresh croissants today. That will be six dollars fifty, please.",
            items = listOf(
                LessonItem("for here or to go", "/fɔːr hɪər ɔːr tuː ɡoʊ/", "همین‌جا میل می‌کنید یا بیرون‌بر؟", "Would you like your coffee for here or to go?", "قهوه‌تان را همین‌جا میل می‌کنید یا بیرون‌بر؟", "در انگلیسی بریتانیایی معمولاً می‌گویند eat in or take away."),
                LessonItem("oat milk", "/oʊt mɪlk/", "شیر جو دوسر", "Can I get an iced latte with oat milk?", "می‌تونم یک آیس لاته با شیر جو دوسر بگیرم؟"),
                LessonItem("receipt", "/rɪˈsiːt/", "رسید خرید", "Would you like a receipt with that?", "آیا رسید هم می‌خواهید؟", "حرف p در کلمه receipt خوانده نمی‌شود."),
                LessonItem("on the house", "/ɒn ðə haʊs/", "مهمان کافه / رایگان", "Since it is your birthday, the dessert is on the house.", "چون تولد شماست، دسر مهمان کافه است.")
            ),
            quiz = LessonQuiz(
                questionFa = "عبارت «for here or to go» به چه معناست؟",
                options = listOf("داغ یا سرد", "همین‌جا میل می‌کنید یا بیرون‌بر", "نقد یا با کارت", "شیرین یا تلخ"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "listening_2",
            skill = SkillType.LISTENING,
            lessonNumber = 2,
            titleFa = "اطلاعیه‌های فرودگاه و سفر",
            titleEn = "Airport Announcements",
            level = "A2",
            durationMinutes = 7,
            introFa = "اعلان‌های گیت پرواز، تاخیرها و شماره پروازها را در محیط شلوغ فرودگاه به‌دقت بشنوید و درک کنید.",
            audioTranscript = "Attention passengers on Flight 408 to London. Boarding will begin in fifteen minutes at Gate B12. Please have your boarding pass and passport ready for inspection.",
            items = listOf(
                LessonItem("boarding pass", "/ˈbɔːr.dɪŋ pæs/", "کارت پرواز", "Please keep your boarding pass ready at the gate.", "لطفاً کارت پرواز خود را در گیت آماده نگه دارید."),
                LessonItem("delayed", "/dɪˈleɪd/", "با تاخیر مواجه شده", "Our flight has been delayed due to heavy fog.", "پرواز ما به‌دلیل مه غلیظ با تاخیر مواجه شده است."),
                LessonItem("carry-on luggage", "/ˈkær.i.ɒn ˈlʌɡ.ɪdʒ/", "چمدان دستی داخل کابین", "Place your carry-on luggage in the overhead bin.", "چمدان دستی خود را در محفظه بالای سر قرار دهید."),
                LessonItem("departure gate", "/dɪˈpɑːr.tʃər ɡeɪt/", "گیت خروج پرواز", "Check the screen for your departure gate.", "صفحه نمایش را برای شماره گیت خروج بررسی کنید.")
            ),
            quiz = LessonQuiz(
                questionFa = "اگر پرواز با تاخیر باشد، کدام واژه در اعلان شنیده می‌شود؟",
                options = listOf("boarding", "delayed", "arrived", "luggage"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "listening_3",
            skill = SkillType.LISTENING,
            lessonNumber = 3,
            titleFa = "گزارش آب‌وهوا و اخبار روز",
            titleEn = "Weather Forecast & Daily News",
            level = "B1",
            durationMinutes = 8,
            introFa = "واژگان پرتکرار گزارش هواشناسی و بولتن‌های خبری را با آهنگ سریع‌تر و پیوسته تمرین کنید.",
            audioTranscript = "Good evening. Tomorrow morning brings clear skies and mild temperatures around twenty-two degrees. However, expect scattered showers and gusty winds by late afternoon.",
            items = listOf(
                LessonItem("scattered showers", "/ˈskæt.ərd ˈʃaʊ.ərz/", "بارش‌های پراکنده", "There will be scattered showers across the coast.", "در طول ساحل بارش‌های پراکنده خواهیم داشت."),
                LessonItem("mild temperatures", "/maɪld ˈtem.prə.tʃərz/", "دمای معتدل", "Spring brings mild temperatures and sunny mornings.", "بهار دمای معتدل و صبح‌های آفتابی به همراه دارد."),
                LessonItem("gusty winds", "/ˈɡʌs.ti wɪndz/", "بادهای تند و ناگهانی", "Watch out for gusty winds near the mountains.", "مراقب بادهای تند در نزدیکی کوهستان باشید."),
                LessonItem("forecast", "/ˈfɔːr.kæst/", "پیش‌بینی (آب‌وهوا یا اقتصاد)", "The weekend forecast looks warm and bright.", "پیش‌بینی آخر هفته گرم و آفتابی است.")
            ),
            quiz = LessonQuiz(
                questionFa = "معنی «scattered showers» در گزارش هواشناسی چیست؟",
                options = listOf("طوفان شدید", "بارش‌های پراکنده", "آسمان کاملاً صاف", "یخبندان شبانه"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "listening_4",
            skill = SkillType.LISTENING,
            lessonNumber = 4,
            titleFa = "پادکست‌های علمی و کاری",
            titleEn = "Tech & Career Podcasts",
            level = "B2",
            durationMinutes = 9,
            introFa = "درک مکالمات طبیعی و اصطلاحات دنیای کار و فناوری در پادکست‌های انگلیسی‌زبان.",
            audioTranscript = "In today's episode, we explore how remote teams maintain productivity without burning out. The key takeaway is setting clear boundaries between deep work and rest.",
            items = listOf(
                LessonItem("key takeaway", "/kiː ˈteɪk.ə.weɪ/", "نکته کلیدی و برداشت اصلی", "The key takeaway from the talk was consistency.", "برداشت کلیدی از سخنرانی، استمرار بود."),
                LessonItem("burnout", "/ˈbɜːrn.aʊt/", "فرسودگی شغلی", "Regular breaks help prevent burnout.", "استراحت‌های منظم از فرسودگی شغلی جلوگیری می‌کند."),
                LessonItem("deep work", "/diːp wɜːrk/", "کار عمیق و بدون حواس‌پرتی", "She schedules two hours of deep work every morning.", "او هر صبح دو ساعت کار عمیق برنامه‌ریزی می‌کند."),
                LessonItem("set boundaries", "/set ˈbaʊn.də.riz/", "مرزبندی مشخص تعیین کردن", "Healthy teams know how to set boundaries.", "تیم‌های سالم می‌دانند چطور مرزبندی مشخص تعیین کنند.")
            ),
            quiz = LessonQuiz(
                questionFa = "عبارت «key takeaway» در پادکست‌ها به چه چیزی اشاره دارد؟",
                options = listOf("سفارش غذا", "نکته کلیدی و مهم‌ترین پیام", "توقف برنامه", "تبلیغات میانی"),
                correctIndex = 1
            )
        ),

        // ==================== VOCABULARY (4 Lessons) ====================
        Lesson(
            id = "vocab_1",
            skill = SkillType.VOCABULARY,
            lessonNumber = 1,
            titleFa = "واژگان ضروری زندگی روزمره",
            titleEn = "Everyday Essential Words",
            level = "A1",
            durationMinutes = 6,
            introFa = "پنج واژه بسیار پرکاربرد برای توصیف روتین روزانه، عادت‌ها و تعاملات ساده.",
            items = listOf(
                LessonItem("habit", "/ˈhæb.ɪt/", "عادت", "Reading for twenty minutes is a wonderful daily habit.", "بیست دقیقه مطالعه یک عادت روزانه فوق‌العاده است."),
                LessonItem("reliable", "/rɪˈlaɪ.ə.bəl/", "قابل اعتماد، مطمئن", "Ali is a reliable friend who always keeps his promises.", "علی دوست قابل اعتمادی است که همیشه به قولش عمل می‌کند."),
                LessonItem("schedule", "/ˈskedʒ.uːl/", "برنامه زمانی", "My study schedule is much lighter on Fridays.", "برنامه مطالعاتی من جمعه‌ها خیلی سبک‌تر است."),
                LessonItem("commute", "/kəˈmjuːt/", "رفت‌وآمد روزانه به محل کار یا دانشگاه", "I listen to English podcasts during my morning commute.", "در مسیر رفت‌وآمد صبحگاهی به پادکست انگلیسی گوش می‌دهم."),
                LessonItem("refreshing", "/rɪˈfreʃ.ɪŋ/", "تازه‌کننده، نشاط‌آور", "A cool glass of water feels so refreshing after a walk.", "یک لیوان آب خنک بعد از پیاده‌روی بسیار نشاط‌آور است.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام واژه به معنی «قابل اعتماد» است؟",
                options = listOf("commute", "reliable", "schedule", "habit"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "vocab_2",
            skill = SkillType.VOCABULARY,
            lessonNumber = 2,
            titleFa = "توصیف احساسات و شخصیت",
            titleEn = "Emotions & Personality",
            level = "A2",
            durationMinutes = 7,
            introFa = "دایره واژگان خود را فراتر از happy و sad ببرید و احساسات و ویژگی‌های شخصیتی را دقیق بیان کنید.",
            items = listOf(
                LessonItem("enthusiastic", "/ɪnˌθjuː.ziˈæs.tɪk/", "مشتاق، پرشور", "The students were enthusiastic about the new project.", "دانش‌آموزان درباره پروژه جدید بسیار مشتاق بودند."),
                LessonItem("overwhelmed", "/ˌoʊ.vərˈwelmd/", "غرق در فشار یا احساسات، کلافه", "Don't feel overwhelmed; take one lesson at a time.", "احساس کلافگی نکنید؛ هر بار فقط یک درس را جلو ببرید."),
                LessonItem("generous", "/ˈdʒen.ər.əs/", "بخشنده، دست‌ودلباز", "She is generous with both her time and advice.", "او هم در وقت گذاشتن و هم در راهنمایی بسیار بخشنده است."),
                LessonItem("confident", "/ˈkɒn.fɪ.dənt/", "بااعتمادبه‌نفس", "Practice makes you feel confident when speaking.", "تمرین باعث می‌شود هنگام صحبت کردن اعتمادبه‌نفس داشته باشید.")
            ),
            quiz = LessonQuiz(
                questionFa = "اگر کسی نسبت به کاری بسیار پرشور و مشتاق باشد، کدام صفت مناسب است؟",
                options = listOf("overwhelmed", "enthusiastic", "delayed", "scattered"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "vocab_3",
            skill = SkillType.VOCABULARY,
            lessonNumber = 3,
            titleFa = "واژگان محیط کار و موفقیت",
            titleEn = "Work & Career Growth",
            level = "B1",
            durationMinutes = 8,
            introFa = "کلمات حرفه‌ای برای رزومه، مصاحبه شغلی و جلسات کاری بین‌المللی.",
            items = listOf(
                LessonItem("collaborate", "/kəˈlæb.ə.reɪt/", "همکاری مشترک کردن", "Designers and engineers collaborate closely on every feature.", "طراحان و مهندسان روی هر قابلیت همکاری نزدیکی دارند."),
                LessonItem("deadline", "/ˈded.laɪn/", "مهلت نهایی تحویل کار", "We managed to submit the report ahead of the deadline.", "توانستیم گزارش را زودتر از مهلت نهایی تحویل دهیم."),
                LessonItem("initiative", "/ɪˈnɪʃ.ə.tɪv/", "ابتکار عمل، پیش‌قدمی", "Taking initiative helps you stand out at work.", "ابتکار عمل نشان دادن باعث می‌شود در کار متمایز شوید."),
                LessonItem("accomplish", "/əˈkʌm.plɪʃ/", "به انجام رساندن، محقق کردن", "You can accomplish big goals through small daily steps.", "می‌توانید اهداف بزرگ را با قدم‌های کوچک روزانه محقق کنید.")
            ),
            quiz = LessonQuiz(
                questionFa = "معنی فعل «collaborate» چیست؟",
                options = listOf("لغو کردن جلسه", "همکاری مشترک کردن", "تمدید مهلت", "ارسال ایمیل"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "vocab_4",
            skill = SkillType.VOCABULARY,
            lessonNumber = 4,
            titleFa = "واژگان آکادمیک و آیلتس",
            titleEn = "Academic & IELTS Power Words",
            level = "B2",
            durationMinutes = 9,
            introFa = "واژگان سطح بالا برای نگارش مقالات و کسب نمره بالاتر در بخش Writing و Speaking آیلتس.",
            items = listOf(
                LessonItem("resilient", "/rɪˈzɪl.jənt/", "تاب‌آور، انعطاف‌پذیر در برابر سختی", "Resilient learners treat mistakes as stepping stones.", "زبان‌آموزان تاب‌آور، اشتباهات را پله‌های پیشرفت می‌بینند."),
                LessonItem("inevitable", "/ɪˈnev.ɪ.tə.bəl/", "اجتناب‌ناپذیر، حتمی", "Technological change is inevitable in modern education.", "تحول فناوری در آموزش مدرن اجتناب‌ناپذیر است."),
                LessonItem("sustainable", "/səˈsteɪ.nə.bəl/", "پایدار، ماندگار", "A sustainable study routine beats last-minute cramming.", "یک برنامه مطالعاتی پایدار از شب‌امتحانی خواندن بهتر است."),
                LessonItem("articulate", "/ɑːrˈtɪk.jə.lət/", "شیوا، خوش‌بیان", "She is an articulate speaker who explains complex ideas clearly.", "او سخنران شیوایی است که ایده‌های پیچیده را شفاف توضیح می‌دهد.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام واژه به معنی «اجتناب‌ناپذیر» است؟",
                options = listOf("resilient", "articulate", "inevitable", "generous"),
                correctIndex = 2
            )
        ),

        // ==================== GRAMMAR (4 Lessons) ====================
        Lesson(
            id = "grammar_1",
            skill = SkillType.GRAMMAR,
            lessonNumber = 1,
            titleFa = "حال ساده در برابر حال استمراری",
            titleEn = "Present Simple vs Continuous",
            level = "A1",
            durationMinutes = 7,
            introFa = "تفاوت میان عادت‌ها و حقایق همیشگی (Present Simple) با کارهایی که دقیقاً همین الان در حال انجام‌اند (Present Continuous).",
            items = listOf(
                LessonItem("Subject + V(s/es)", "Present Simple", "برای عادت‌ها، روتین‌ها و حقایق علمی", "She practices English every evening.", "او هر عصر انگلیسی تمرین می‌کند.", "برای he / she / it در جمله مثبت s یا es اضافه می‌شود."),
                LessonItem("am / is / are + V-ing", "Present Continuous", "برای کاری که همین لحظه یا در این دوره موقت در حال انجام است", "I am learning new grammar rules right now.", "من دقیقاً الان در حال یادگیری قواعد جدید گرامر هستم."),
                LessonItem("Stative Verbs", "know, love, believe, want", "افعال حالت معمولاً با ing به‌کار نمی‌روند", "I know the answer. (NOT: I am knowing)", "من جواب را می‌دانم.", "افعال ادراکی و احساسی مثل understand و need استمراری نمی‌شوند.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام جمله از نظر گرامری کاملاً صحیح است؟",
                options = listOf(
                    "I am knowing this word.",
                    "She practice English every day.",
                    "He is reading an English book right now.",
                    "They plays football on Fridays."
                ),
                correctIndex = 2
            )
        ),
        Lesson(
            id = "grammar_2",
            skill = SkillType.GRAMMAR,
            lessonNumber = 2,
            titleFa = "گذشته ساده و ماضی نقلی",
            titleEn = "Past Simple vs Present Perfect",
            level = "A2",
            durationMinutes = 8,
            introFa = "یکی از مهم‌ترین مباحث زبان‌آموزان فارسی‌زبان: چه زمانی از Past Simple و چه زمانی از Present Perfect استفاده کنیم؟",
            items = listOf(
                LessonItem("Past Simple (V2 / did)", "زمان مشخص در گذشته", "وقتی زمان دقیق وقوع کار در گذشته تمام شده و مشخص است", "I visited Shiraz last spring.", "بهار پارسال به شیراز سفر کردم.", "نشانه‌ها: yesterday, last week, in 2022, two days ago"),
                LessonItem("have / has + P.P.", "Present Perfect", "برای تجربه زندگی یا کاری که اثر آن هنوز در زمان حال باقی است", "I have finished three lessons today.", "امروز سه درس را تمام کرده‌ام.", "نشانه‌ها: already, yet, ever, never, since, for"),
                LessonItem("since vs for", "مبدا زمان در برابر طول مدت", "since قبل از نقطه شروع و for قبل از مدت زمان می‌آید", "I have studied English for two years / since 2024.", "دو سال است / از ۲۰۲۴ انگلیسی می‌خوانم.")
            ),
            quiz = LessonQuiz(
                questionFa = "جای خالی را کامل کنید: «I have lived here ____ five years.»",
                options = listOf("since", "for", "ago", "last"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "grammar_3",
            skill = SkillType.GRAMMAR,
            lessonNumber = 3,
            titleFa = "افعال کمکی وجهی (Modals)",
            titleEn = "Modal Verbs: Should, Must, Might",
            level = "B1",
            durationMinutes = 7,
            introFa = "نحوه بیان توصیه، الزام، احتمال و درخواست محترمانه با افعال کمکی وجهی.",
            items = listOf(
                LessonItem("should / ought to", "توصیه و پیشنهاد دوستانه", "بعد از همه modalها فعل به شکل ساده (بدون to) می‌آید", "You should review your flashcards before sleep.", "بهتر است فلش‌کارت‌هایت را قبل از خواب مرور کنی."),
                LessonItem("must / have to", "الزام قوی و ضرورت", "must بیشتر الزام درونی/قانونی و have to الزام بیرونی است", "You must bring your passport to the exam center.", "باید گذرنامه خود را به مرکز آزمون بیاورید."),
                LessonItem("might / could", "احتمال (شاید)", "برای بیان احتمالی که قطعی نیست", "It might rain later, so take an umbrella.", "شاید بعداً باران ببارد، پس چتر ببر.")
            ),
            quiz = LessonQuiz(
                questionFa = "پس از افعال وجهی مانند should و must شکل فعل چگونه است؟",
                options = listOf("فعل با to", "فعل ساده (Base Form)", "فعل با ing", "شکل گذشته فعل"),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "grammar_4",
            skill = SkillType.GRAMMAR,
            lessonNumber = 4,
            titleFa = "جملات شرطی نوع اول و دوم",
            titleEn = "First & Second Conditionals",
            level = "B2",
            durationMinutes = 9,
            introFa = "بیان شرط‌های واقعی در آینده و موقعیت‌های فرضی و تخیلی با ساختار دقیق جملات شرطی.",
            items = listOf(
                LessonItem("If + Present, will + V", "شرطی نوع اول (محتمل)", "برای اتفاقات واقعی و محتمل در آینده", "If you practice daily, your speaking will improve quickly.", "اگر روزانه تمرین کنی، مکالمه‌ات سریع پیشرفت می‌کند."),
                LessonItem("If + Past, would + V", "شرطی نوع دوم (فرضی)", "برای موقعیت‌های غیرواقعی یا تخیلی در زمان حال", "If I had more free time, I would learn a third language.", "اگر وقت آزاد بیشتری داشتم، زبان سومی یاد می‌گرفتم."),
                LessonItem("If I were you...", "پیشنهاد محترمانه", "در شرطی نوع دوم برای I/he/she معمولاً were به‌کار می‌رود", "If I were you, I would read Oxford Word Skills.", "اگر جای تو بودم، کتاب Oxford Word Skills را می‌خواندم.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام گزینه ساختار صحیح شرطی نوع دوم است؟",
                options = listOf(
                    "If I have wings, I would fly.",
                    "If I had more time, I would travel more.",
                    "If I would study, I pass.",
                    "If I studied, I will succeed."
                ),
                correctIndex = 1
            )
        ),

        // ==================== SPEAKING (4 Lessons) ====================
        Lesson(
            id = "speaking_1",
            skill = SkillType.SPEAKING,
            lessonNumber = 1,
            titleFa = "معرفی خود با اعتمادبه‌نفس",
            titleEn = "Confident Self-Introduction",
            level = "A1",
            durationMinutes = 6,
            introFa = "روی دکمه میکروفون بزنید و جملات معرفی خود را با صدای بلند بخوانید تا تلفظ و روانی گفتارتان بررسی شود.",
            items = listOf(
                LessonItem("Hi, I am excited to meet you.", "/haɪ aɪ æm ɪkˈsaɪ.tɪd tuː miːt juː/", "سلام، از آشنایی با شما خوشحالم.", "Hi, I am excited to meet you and practice English together.", "سلام، از آشنایی با شما و تمرین مشترک انگلیسی خوشحالم."),
                LessonItem("I am currently learning English.", "/aɪ æm ˈkʌr.ənt.li ˈlɜːr.nɪŋ ˈɪŋ.ɡlɪʃ/", "در حال حاضر مشغول یادگیری انگلیسی هستم.", "I am currently learning English to improve my career.", "در حال حاضر برای پیشرفت شغلی انگلیسی می‌خوانم."),
                LessonItem("In my free time, I enjoy reading.", "/ɪn maɪ friː taɪm aɪ ɪnˈdʒɔɪ ˈriː.dɪŋ/", "در اوقات فراغت از مطالعه لذت می‌برم.", "In my free time, I enjoy reading books and watching films.", "در اوقات فراغت از کتاب خواندن و فیلم دیدن لذت می‌برم.")
            ),
            quiz = LessonQuiz(
                questionFa = "طبیعی‌ترین جمله انگلیسی برای بیان سرگرمی در اوقات فراغت چیست؟",
                options = listOf(
                    "In my free time, I enjoy reading.",
                    "In my free time, I am liking to read.",
                    "My free time is reading very.",
                    "I enjoy to reading free time."
                ),
                correctIndex = 0
            )
        ),
        Lesson(
            id = "speaking_2",
            skill = SkillType.SPEAKING,
            lessonNumber = 2,
            titleFa = "مکالمه طبیعی روزمره و درخواست‌ها",
            titleEn = "Polite Requests & Small Talk",
            level = "A2",
            durationMinutes = 7,
            introFa = "استفاده از عبارات مودبانه برای پرسیدن آدرس، کمک خواستن و شروع گفت‌وگوی صمیمی.",
            items = listOf(
                LessonItem("Could you please repeat that?", "/kʊd juː pliːz rɪˈpiːt ðæt/", "ممکن است لطفاً دوباره تکرار کنید؟", "Sorry, I missed the last part. Could you please repeat that?", "ببخشید، بخش آخر را متوجه نشدم. ممکن است دوباره تکرار کنید؟"),
                LessonItem("How is your day going so far?", "/haʊ ɪz jʊər deɪ ˈɡoʊ.ɪŋ soʊ fɑːr/", "روزت تا الان چطور گذشته؟", "Hey there! How is your day going so far?", "سلام! روزت تا اینجا چطور بوده؟"),
                LessonItem("Would you mind helping me?", "/wʊd juː maɪnd ˈhel.pɪŋ miː/", "زحمتی نیست اگر کمکم کنید؟", "Excuse me, would you mind helping me find the station?", "ببخشید، زحمتی نیست کمکم کنید ایستگاه را پیدا کنم؟", "بعد از Would you mind همیشه فعل با ing می‌آید.")
            ),
            quiz = LessonQuiz(
                questionFa = "بعد از عبارت مودبانه «Would you mind ...» فعل چگونه می‌آید؟",
                options = listOf("با ing (مثل helping)", "با to (مثل to help)", "زمان گذشته", "شکل سوم فعل"),
                correctIndex = 0
            )
        ),
        Lesson(
            id = "speaking_3",
            skill = SkillType.SPEAKING,
            lessonNumber = 3,
            titleFa = "بیان نظر و استدلال در بحث",
            titleEn = "Expressing Opinions Clearly",
            level = "B1",
            durationMinutes = 8,
            introFa = "جملات کلیدی برای بیان نظر شخصی، موافقت یا مخالفت محترمانه در مکالمات و آزمون Speaking.",
            items = listOf(
                LessonItem("From my perspective, practice matters most.", "/frɒm maɪ pərˈspek.tɪv/", "از دیدگاه من، تمرین از همه چیز مهم‌تر است.", "From my perspective, daily speaking practice matters most.", "از دیدگاه من، تمرین مکالمه روزانه بیشترین اهمیت را دارد."),
                LessonItem("That is a great point.", "/ðæt ɪz ə ɡreɪt pɔɪnt/", "نکته بسیار خوبی اشاره کردی.", "That is a great point, and I completely agree with you.", "نکته خیلی خوبی گفتی و کاملاً با تو موافقم."),
                LessonItem("I see what you mean, however...", "/aɪ siː wɒt juː miːn haʊˈev.ər/", "منظورت را می‌فهمم، اما...", "I see what you mean, however I look at it differently.", "منظورت را متوجه می‌شوم، اما نگاه متفاوتی به آن دارم.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام عبارت برای مخالفت محترمانه بسیار حرفه‌ای و طبیعی است؟",
                options = listOf(
                    "You are totally wrong.",
                    "I see what you mean, however...",
                    "Stop talking about this.",
                    "No, never."
                ),
                correctIndex = 1
            )
        ),
        Lesson(
            id = "speaking_4",
            skill = SkillType.SPEAKING,
            lessonNumber = 4,
            titleFa = "آمادگی مصاحبه و ارائه انگلیسی",
            titleEn = "Interviews & Presentations",
            level = "B2",
            durationMinutes = 9,
            introFa = "تلفظ واضح و ساختار حرفه‌ای برای معرفی دستاوردها در مصاحبه‌های شغلی و ارائه‌های دانشگاهی.",
            items = listOf(
                LessonItem("Thank you for this opportunity.", "/θæŋk juː fɔːr ðɪs ˌɒp.əˈtjuː.nə.ti/", "از این فرصتی که در اختیارم گذاشتید سپاسگزارم.", "Thank you for this opportunity to share my experience.", "سپاسگزارم از این فرصت برای به اشتراک گذاشتن تجربه‌ام."),
                LessonItem("My greatest strength is problem solving.", "/maɪ ˈɡreɪ.tɪst streŋθ/", "بزرگ‌ترین نقطه قوت من حل مسئله است.", "My greatest strength is creative problem solving under pressure.", "بزرگ‌ترین نقطه قوت من حل خلاقانه مسئله تحت فشار است."),
                LessonItem("To summarize my main idea...", "/tuː ˈsʌm.ə.raɪz maɪ meɪn aɪˈdɪə/", "برای جمع‌بندی ایده اصلی‌ام...", "To summarize my main idea, teamwork drives innovation.", "برای جمع‌بندی ایده اصلی‌ام، کار تیمی موتور نوآوری است.")
            ),
            quiz = LessonQuiz(
                questionFa = "کدام عبارت برای جمع‌بندی پایان یک ارائه انگلیسی مناسب‌تر است؟",
                options = listOf(
                    "To summarize my main idea...",
                    "For here or to go...",
                    "Could you repeat that...",
                    "Once upon a time..."
                ),
                correctIndex = 0
            )
        )
    )

    fun lessonsForSkill(skill: SkillType): List<Lesson> =
        allLessons.filter { it.skill == skill }.sortedBy { it.lessonNumber }

    fun findLessonById(id: String): Lesson? =
        allLessons.firstOrNull { it.id == id }
}
