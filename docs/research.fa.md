# یادداشت‌های پژوهش و منابع طراحی

پیش از انتخاب فعالیت‌های یادگیری و معماری Android، منابع زیر بررسی شدند. آن‌ها از تصمیم‌های محتاطانهٔ طراحی پشتیبانی می‌کنند، اما ثابت نمی‌کنند همین برنامه یادگیری ضرب را بهتر می‌کند. صفحه‌ها و یادداشت‌های انتشار در ۲۰ دسامبر ۲۰۲۶ بررسی شدند. سازگاری وابستگی‌های Android همچنان باید از روی AARهای حل‌شده و ساخت واقعی CI سنجیده شود.

## یادگیری ریاضی

۱. **مؤسسهٔ علوم آموزش آمریکا / What Works Clearinghouse (۲۰۰۹)، _Assisting Students Struggling with Mathematics: Response to Intervention (RtI) for Elementary and Middle Schools_.** راهنمای مداخله به آموزش صریح و نظام‌مند، بازنمایی دیداری، تمرین روانیِ واقعیت‌های پایه، پایش پیشرفت و انگیزش اشاره می‌کند. ترتیب گروه مساوی/آرایه، توضیح راهبرد، ثبت مرور و بازخورد کم‌فشار از این توصیه‌ها اثر گرفته‌اند. این راهنمای کلی، ارزیابی زربی‌کو نیست. [راهنمای WWC](https://ies.ed.gov/ncee/wwc/PracticeGuide/2).
۲. **شورای ملی معلمان ریاضی (۲۰۲۳)، _Procedural Fluency in Mathematics_.** NCTM روانیِ رویه‌ای را با دقت، کارآمدی، انعطاف‌پذیری و انتقال توضیح می‌دهد و پیوند مفهوم و رویه را مهم می‌داند. به همین دلیل برنامه، در کنار یادآوری، بازنمایی و انتخاب راهبرد دارد و سرعت را تنها معیار پیشرفت نمی‌گیرد. [بیانیهٔ موضع](https://www.nctm.org/Standards-and-Positions/Position-Statements/Procedural-Fluency-in-Mathematics/).
۳. **Murray، Horner و Göbel (۲۰۲۵)، _A Meta-analytic Review of the Effectiveness of Spacing and Retrieval Practice for Mathematics Learning_، جلد ۳۷ مجلهٔ Educational Psychology Review، مقالهٔ ۷۵.** فراتحلیل برای تمرین فاصله‌دار در برابر تمرین فشرده اثری کوچک تا متوسط گزارش می‌کند (`g = 0.28`، در ۲۷ مطالعه). برآورد یادآوری در برابر بازخوانی `g = 0.18` در هفت مطالعه بود و فاصلهٔ اطمینان ۹۵٪ آن صفر را دربر می‌گرفت. این نتیجه از ارائهٔ مرور فاصله‌دار به‌عنوان امکانی قابل‌کنترل پشتیبانی می‌کند، اما ادعای قوی دربارهٔ یادآوری فعال در ریاضی را توجیه نمی‌کند. همچنین فاصله‌های دقیق ۱۵دقیقه‌ای/روزانهٔ برنامه را تعیین نمی‌کند. [DOI](https://doi.org/10.1007/s10648-025-10035-1).
۴. **Dunlosky و همکاران (۲۰۱۳)، _Improving Students’ Learning With Effective Learning Techniques_.** مرور کلیِ روش‌های یادگیری، آزمون‌گیری از خود و تمرین فاصله‌دار را در بسیاری از موقعیت‌ها سودمند می‌داند. این پژوهش عمومی است و مستقیماً دربارهٔ آموزش ضرب نیست. [DOI](https://doi.org/10.1177/1529100612453266).
۵. **Roediger و Karpicke (۲۰۰۶)، _Test-enhanced learning: Taking memory tests improves long-term retention_.** این پژوهش با دانشجویان و متن‌های نثری انجام شد؛ انگیزه‌ای برای فرصت‌های سنجیدهٔ یادآوری است، نه شاهد مستقیم دربارهٔ حساب یا ضرب. [DOI](https://doi.org/10.1111/j.1467-9280.2006.01693.x).
۶. **خط اعداد، Math Learning Center.** پرش‌های مساوی در برنامه از خط اعداد به‌عنوان بازنمایی ضرب و جمع الهام گرفته‌اند. [منبع](https://www.mathlearningcenter.org/apps/number-line).

## مهندسی و دسترس‌پذیری Android

- [توصیه‌های معماری Android](https://developer.android.com/topic/architecture/recommendations) جداسازی قواعد خالص دامنه، مرز مخزن، وضعیت آگاه از چرخهٔ عمر و رابط کاربری را راهنمایی کردند. برنامه عمداً کوچک است و ادعا نمی‌کند همهٔ کتابخانه‌های پیشنهادی را به‌کار گرفته است.
- [چیدمان‌های تطبیقی Compose](https://developer.android.com/develop/ui/compose/layouts/adaptive) الهام‌بخش تغییر ناوبری بر اساس عرض، محدودکردن عرض محتوا و پیمایش‌پذیرکردن جدول‌اند. آزمون واقعی روی دستگاه و تاشو همچنان لازم است.
- [آزمون دسترس‌پذیری Compose](https://developer.android.com/develop/ui/compose/accessibility/testing) ترکیب آزمون معنا/رابط و بررسی دستی ابزارهای کمکی را توصیه می‌کند. آزمون معنایی instrumentation وجود دارد؛ بررسی TalkBack ادعا نشده است.
- [مبانی آزمون Android](https://developer.android.com/training/testing/fundamentals) جداسازی آزمون‌های JVM برای منطق خالص از آزمون‌های رابط روی شبیه‌ساز را راهنمایی کردند.
- [یادداشت انتشار AGP 8.13](https://developer.android.com/build/releases/agp-8-13-0-release-notes)، [آماده‌سازی SDK اندروید ۱۶](https://developer.android.com/about/versions/16/setup-sdk) و [یادداشت انتشار Compose](https://developer.android.com/jetpack/androidx/releases/compose) در پیکربندی نسخه‌های ثابت اثر داشتند. این لینک‌ها به معنی تازه‌ترین‌بودن API 36 در زمان ساخت آینده نیستند.
- [یادداشت‌های Activity](https://developer.android.com/jetpack/androidx/releases/activity) و [Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) برای قید `minSdk=21` مهم‌اند. نسخه‌های سازگار نگه داشته شوند و بهتر است آزمون ساخت/AAR ناسازگاری را آشکار کند، نه اینکه حداقل API بی‌سروصدا بالا برود.

## چگونگی استفاده از شواهد

- از مفهوم به مدل دیداری، سپس راهبرد و تمرین متنوع برو؛ نه اینکه با یادآوری زمان‌دار شروع شود.
- زمان‌بندی و پیشرفت محلی و شفاف باشند؛ یادگیرنده آن‌ها را بفهمد و با انتخاب فعالیت دیگری بتواند مسیر را تغییر دهد.
- سنجش اختیاری، غیرقضاوتی و قابل‌ردکردن باشد.
- شواهد پیاده‌سازی را از شواهد اثربخشی جدا کن: آزمون واحد و instrumentation مسیر کد را بررسی می‌کنند، نه نتیجهٔ آموزشی را.
