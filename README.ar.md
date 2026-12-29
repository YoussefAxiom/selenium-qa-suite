# مشروع اختبارات وظيفية - Java + Selenium + TestNG

مشروع صغير لاختبار موقع بمتصفح حقيقي، بيتأكد من اللي المستخدم بيشوفه ويعمله فعلاً، ومثبت بنتيجة تشغيل حقيقية.

المشروع منشور على GitHub: <https://github.com/YoussefAxiom/selenium-qa-suite>. السويت بتشتغل في CI مع كل push، وآخر نتيجة محفوظة في `docs/results/results-report.png`.

## الموقع المستهدف وإذن الموقع نفسه

الموقع: <https://automationexercise.com/>

الإذن مكتوب على صفحة الموقع نفسها: <https://automationexercise.com/>

> Full-Fledged practice website for Automation Engineers
>
> All QA engineers can use this website for automation practice and API testing either they are at beginner or advance level. This is for everybody to help them brush up their automation skills.

وفي metadata الصفحة نفسها:

> `<meta name="description" content="This is for automation practice">`

يعني الموقع نفسه بيقول إنه معمول للـ automation practice. الكلام الكامل بالمصدر والرابط موجود في `AUTHORIZATION.md`.

![تقرير Surefire: ٧ اختبارات، ٧ ناجحة، ٠ فاشلة](docs/results/results-report.png)

## الاختبارات بتعمل إيه

| الاختبار | بيتأكد من إيه |
| --- | --- |
| `BrowseTest.homePageShowsNavigationAndFeaturedProducts` | الصفحة الرئيسية بتحمّل، والقائمة فيها Home / Products / Cart، وكل منتج في الشبكة عنده اسم وسعر بالروبية |
| `BrowseTest.catalogueListsProductsWithPrices` | الكتالوج فيه 30 منتج على الأقل، كل واحد باسم وسعر رقمي موجب وزرار Add to cart شايل id المنتج |
| `BrowseTest.productDetailsMatchCatalogueCard` | صفحة المنتج بتعرض نفس الاسم ونفس السعر اللي كانوا على الكارت في القائمة |
| `BrowseTest.subCategoryNarrowsTheCatalogue` | فلتر القسم بيفلتر فعلاً: النتيجة مش فاضية، وأقل من الكتالوج الكامل، وكل منتج فيها موجود كمان في الكتالوج الكامل |
| `CartTest.twoItemsProduceMatchingCartTotals` | منتجين بيتضافوا للسلة بأسمائهم وأسعارهم والكمية 1، وإجمالي كل سطر معروض = السعر × الكمية، ومجموع إجماليات السطور اللي الاختبار بيجمعه بنفسه = مجموع أسعار المنتجين اللي اتضافوا |
| `CartTest.quantityFromProductPageIsReflectedInLineTotal` | كمية 3 متختارة من صفحة المنتج بتوصل للسلة، وإجمالي السطر المعروض بيبقى 3 × سعر الوحدة، ومجموع إجماليات السطور بيساوي كده |
| `CartTest.removingAnItemUpdatesTheCartTotal` | حذف سطر بيشيل السطر ده بالظبط، ومجموع إجماليات السطور الباقية بيساوي السطر الباقي |

صفحة السلة بتعرض إجمالي لكل سطر، ومفيش فيها إجمالي كلي معروض. عشان كده المشروع ده مش بيتحقق من أي إجمالي كلي، ومش بيروح ناحية الـ checkout خالص: الاختبارات بتجمع إجماليات السطور اللي شايفها وتقارنها بأسعار الكتالوج لنفس المنتجات.

السلة شغالة من غير أي حساب: الموقع بيحتفظ بيها في session المتصفح، وكل اختبار بيبدأ بمتصفح جديد وسلة فاضية. مفيش تسجيل دخول، ولا checkout، ولا دفع.

## سويت تانية اختيارية (مش جزء من التشغيل الافتراضي)

`testng-optional.xml` فيه اختبارين للـ sorting على <https://the-internet.herokuapp.com/tables> (الضغط على عنوان عمود بيعيد ترتيب الصفوف فعلاً). سايبينها لوحدها بقصد، عشان التشغيل الافتراضي يفضل على موقع واحد.

```bash
mvn test -Dsuite.xml=testng-optional.xml
```

## المطلوب قبل التشغيل

- JDK 11 أو أحدث (`java -version`)
- Maven 3.8 أو أحدث (`mvn -v`)
- Google Chrome متثبت
- إنترنت عشان dependencies والـ driver

الـ ChromeDriver: لو `chromedriver` موجود في الـ `PATH` مفيش حاجة تانية مطلوبة. لو مش موجود، ابعت المسار: `-Dwebdriver.chrome.driver=/absolute/path/to/chromedriver`.

## طريقة التشغيل

```bash
# 1. نزّل الـ dependencies وشغّل كل حاجة (headless افتراضي)
mvn clean test

# 2. لو عندك chromedriver لوحدك
mvn clean test -Dwebdriver.chrome.driver=/absolute/path/to/chromedriver

# 3. تشوف المتصفح بعينك بدل الـ headless
mvn clean test -Dheadless=false

# 4. السويت الاختيارية بتاعة الـ sorting
mvn test -Dsuite.xml=testng-optional.xml
```

التشغيل الناجح بينتهي بـ `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` و `BUILD SUCCESS`. التقارير بتطلع في `target/surefire-reports/`، ولو اختبار فشل بيتحفظ screenshot و page source في `target/screenshots/`.

## إعدادات تقدر تغيّرها

| Property | الافتراضي | معناه |
| --- | --- | --- |
| `-Dheadless` | `true` | تشغيل Chrome من غير نافذة |
| `-Dbrowser` | `chrome` | Chrome بس هو المتوصّل |
| `-Dae.baseUrl` | `https://automationexercise.com` | الموقع الأساسي |
| `-Dinternet.baseUrl` | `https://the-internet.herokuapp.com` | الموقع الاختياري |
| `-Dtimeout.seconds` | `20` | مدة الانتظار في الـ explicit waits |
| `-Dscreenshot.dir` | `target/screenshots` | مكان صور الفشل |

## النتيجة الحقيقية هنا

التشغيل الافتراضي على الموقع: 7 اختبارات، صفر فشل، `BUILD SUCCESS`، الوقت 25.95 ثانية للاختبارات و32.868 ثانية للمشروع كله.

السويت الاختيارية: اختبارين، صفر فشل، 9.055 ثانية للاختبارات و10.807 ثانية للمشروع كله.

التفاصيل واللوج والمشاكل اللي ظهرت واتصلحت: `EXECUTION-REPORT.md`، واللوجات `docs/evidence/default-run-v2.log` و `docs/evidence/optional-run-v2.log`.

## ملاحظات من الشغل

- الموقع بيحقن markup بتاع Google auto-annotations جوّه اسم المنتج (anchor حوالين جزء من الاسم + بادج نصّه مش من الاسم). `Dom.cleanText` بيشيل البادج ويسيب الاسم، عشان نفس المنتج يتقرأ زي بعضه في القائمة وفي السلة.
- جدول السلة بيترسم بعد ما السكريبت يملاه، عشان كده الـ page objects بتستنى الجدول وعدد الصفوف، مش بتنام وقت ثابت.
- الأسعار بتتحول من النص (`Rs. 500`) لـ `BigDecimal` قبل أي حساب، عشان المقارنة تكون أرقام مش نصوص.
- حماية المتصفح شغالة زي ما هي: الـ driver مش بيبعت أي flag بيقفل الـ sandbox، ولا أي origin مفتوح للـ debugging. المشروع بيشتغل بمستخدم عادي (uid 1000) في بيئة معزولة، و`docs/evidence/chrome-command-line.txt` فيه command line المتصفح من تشغيل تحقّق، ومفيش فيه ولا واحد من الاتنين.
- Selenium 4.27 بيطبع تحذير CDP مع نسخ Chrome الجديدة. ده مجرد كلام في اللوج: المشروع مش بيستخدم أي حاجة من CDP.

## الحدود اللي المشروع ماشي عليها

- مفيش تسجيل، ولا تسجيل دخول، ولا أي حساب.
- مفيش شراء، ولا دفع، ولا عنوان، ولا بيانات شخصية.
- مفيش إرسال أي فورم (contact form أو نشرة البريد مش مستخدمين).
- مفيش vulnerability scanning، ولا محاولة تخطي أي حماية.
- مفيش load testing: متصفح واحد، مستخدم واحد، اختبارات ورا بعضها.
- مفيش أي بيانات بتتبعت لأي حد. مفيش نشر ولا deploy.
