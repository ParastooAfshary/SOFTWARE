# پروژه فروشگاه اینترنتی — پیاده‌سازی Java

این پروژه پیاده‌سازی قسمت دوم فاز اول است و بر مبنای مدل دامنه و داستان‌های کاربری فروشگاه اینترنتی نوشته شده است. منطق اصلی در `Model`، اجرای سناریوها در `Service` و دریافت ورودی و نمایش خروجی در `CLI` قرار دارد. `Main` فقط اجزای برنامه و داده‌های نمونه را آماده می‌کند.

## راه‌اندازی در IntelliJ IDEA

1. پوشه `OnlineStorePhase1` را از فایل ZIP استخراج کنید.
2. در IntelliJ گزینه **Open** را بزنید و پوشه پروژه یا فایل `pom.xml` را انتخاب کنید.
3. **Project SDK** را روی JDK 17 یا جدیدتر تنظیم کنید.
4. فایل `src/main/java/com/onlinestore/Main.java` را باز کنید و دکمه **Run 'Main.main()'** را بزنید.
5. تمام منوها در کنسول اجرا می‌شوند. اطلاعات فقط در حافظه نگهداری می‌شوند و با بستن برنامه پاک می‌شوند.

با نصب بودن Java 17 یا بالاتر می‌توان فایل `OnlineStorePhase1.jar` را هم از ترمینال اجرا کرد:

```bash
java -jar OnlineStorePhase1.jar
```

## داده‌های آماده برای امتحان برنامه

حساب مدیر نمونه:

```text
Email: admin@example.com
Password: Admin123!
```

داده‌های نمونه اکنون **۲۰ محصول** در سه دستهٔ `electronics`، `books` و `fashion` دارند.
محصولات هر دسته با نام دسته، شناسه، قیمت و موجودی در منوی Catalog نمایش داده می‌شوند.
فیلترها اختیاری‌اند؛ برای دیدن همه محصولات فقط Enter را بزنید و برای انتخاب یک دسته می‌توانید اسم یا شناسه‌اش (مثلاً `Fashion` یا `fashion`) را وارد کنید.

- **Cart > Remove**: شناسه محصول و سپس **تعداد واحدی که می‌خواهید حذف کنید** را وارد کنید. برای نمونه، از ۵ عدد با حذف ۲ عدد، ۳ عدد می‌ماند. اگر تمام تعداد را وارد کنید، ردیف حذف می‌شود.
- **Reviews**: فقط محصولات سفارش‌های `PAID` قابل ارزیابی هستند؛ ابتدا Checkout و سپس Payments با نتیجه Success را انجام دهید. شناسه محصول به بزرگی/کوچکی حروف حساس نیست (`p103` و `P103` یکسان‌اند).
- **Address ID**: در Addresses، شناسه قبل از نام صاحب آدرس چاپ می‌شود (مثلاً `A...: Name`).
- **Order ID**: در Checkout نشان داده می‌شود؛ در Payments نیز تمام سفارش‌ها و شناسه‌هایشان فهرست می‌شوند. گزینهٔ `Simulate` صرفاً شبیه‌سازی نتیجهٔ پرداخت است، نه پرداخت واقعی.

## مسیر پیشنهادی آزمایش دستی

1. به‌عنوان مهمان نام یک محصول را جست‌وجو کنید؛ یک بار هم عبارتی ناموجود را امتحان کنید.
2. حساب مشتری بسازید، وارد شوید و از منوی **Addresses** آدرسی ثبت کنید.
3. محصول `P100` را به سبد اضافه کنید؛ دوباره همان محصول را اضافه کنید و افزایش تعداد همان ردیف را ببینید.
4. از منوی **Checkout** آدرس را انتخاب و سفارش بسازید. شناسه سفارش در خروجی نشان داده می‌شود.
5. از منوی **Payments** شناسه سفارش را وارد کنید و یک بار نتیجه **Failed** یا **Unverified** را انتخاب کنید؛ سپس پرداخت مجدد را با **Success** امتحان کنید.
6. بعد از پرداخت موفق، از منوی **Reviews** برای `P100` نظر ثبت کنید. قبل از خرید موفق، ثبت نظر رد می‌شود.
7. با حساب مدیر وارد شوید و محصول جدید بسازید، موجودی را تغییر دهید یا سفارش‌ها را بر اساس وضعیت فیلتر کنید.

## پوشه‌ها

```text
OnlineStorePhase1/
├── pom.xml
├── README.md
├── IMPLEMENTATION_MODEL.md
├── OnlineStorePhase1.jar
├── run.sh
├── run.bat
├── src/
│   ├── main/java/com/onlinestore/
│   │   ├── Main.java
│   │   ├── model/       # Entity / Value Object / Enum
│   │   ├── service/     # Use cases and in-memory Map
│   │   └── cli/         # Console UI
│   └── test/java/com/onlinestore/
│       └── SmokeTest.java
└── docs/
    └── Domain_Model_Final_Corrected.pdf
```

## تست خودکار

یک تست مستقل از JUnit در `src/test/java/com/onlinestore/SmokeTest.java` قرار دارد. برای اجرای آن بدون نیاز به Maven، ابتدا کد را کامپایل کنید:

**Linux / macOS:**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java src/test/java -name '*.java')
java -ea -cp out com.onlinestore.SmokeTest
```

**Windows (PowerShell)** — از پوشه پروژه:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = @(Get-ChildItem src/main/java,src/test/java -Filter *.java -Recurse | ForEach-Object FullName)
javac -encoding UTF-8 -d out $files
java -ea -cp out com.onlinestore.SmokeTest
```

خروجی مورد انتظار شامل عبارت `PASS` و تعداد آزمون‌های موفق است.

## محدوده پروژه و تصمیم‌های پیاده‌سازی

- برای پرداخت فقط **درگاه شبیه‌سازی‌شده** داریم. به بانک واقعی وصل نمی‌شویم و انتخاب موفق، ناموفق یا تأییدنشده فقط برای آزمایش سناریوهاست.
- توکن بازیابی رمز در کنسول نمایش داده می‌شود تا بدون ارسال پیامک/ایمیل واقعی امکان تست داشته باشیم. این کار صرفاً برای اجرای نمونه است و شیوه امن تحویل توکن در محصول واقعی نیست.
- رمز عبور خام در کاربر ذخیره نمی‌شود؛ از `PBKDF2WithHmacSHA256` همراه نمک تصادفی استفاده شده است.
- هنگام ساخت سفارش، قیمت فعلی محصولات و نسخه ثابت آدرس در `Order` ثبت می‌شود. سبد پس از آماده‌سازی سفارش خالی می‌شود؛ برای پرداخت ناموفق می‌توان همان سفارش را دوباره پرداخت کرد.
- مطابق محدوده مدل، **موجودی پس از خرید خودکار کم نمی‌شود** و ارسال سفارش، لغو سفارش، مالیات، تخفیف یا بازپرداخت پیاده‌سازی نشده‌اند.
- کلاس‌های `Model` به `Service` و `CLI` وابستگی ندارند. `Map`های حافظه داخل سرویس‌ها هستند، نه در یک لایه پایگاه‌داده جداگانه.
- `ProductService` دسته‌های آغازین را از `Main` می‌گیرد؛ چون در سناریوهای مدل، عملیات ایجاد دسته جدید برای مدیر تعریف نشده است.
- نام متدهای اصلی مطابق فایل مدل است. سازنده‌ها، getterها و متدهای داخلی اضافه‌شده به‌صورت دقیق در `IMPLEMENTATION_MODEL.md` ثبت شده‌اند تا بتوان جزئیات مدل را با Java تطبیق داد.

## نکته درباره مجوز دسترسی

کنسول شناسه کاربر را از نشست فعال می‌گیرد و اجازه واردکردن شناسه دلخواه برای مشاهده سفارش دیگران را نمی‌دهد. در سرویس‌های مربوط به مشتری هم نشست فعال بررسی می‌شود. با این حال، چون مدل اولیه متدهایی با ورودی `customerId` تعریف کرده و نه توکن نشست، این پیاده‌سازی یک **برنامه آموزشی محلی** است و API احراز هویت مناسب برای اتصال مستقیم به کلاینت غیرقابل‌اعتماد محسوب نمی‌شود؛ برای چنین کاربردی باید امضاهای سرویس‌ها را به دریافت session/token تغییر داد و مدل نیز همزمان اصلاح شود
## Phase 2 Execution and Testing

### Requirements

- Java Development Kit (JDK) 17
- Windows or Linux
- Command-line terminal

### Running the Application

Open a terminal in the `phase1-baseline` directory.

On Windows:

```bash
run.bat
```

On Linux:

```bash
bash run.sh
```

### Running the Tests

On Windows:

```bash
test.bat
```

On Linux:

```bash
bash test.sh
```

### Test Results

- SmokeTest: 44 checks passed.
- SolidContractTest: 8 checks passed.
- Total: 52 checks passed.

### Phase 2 Documentation

The UML diagrams, design report and test results
are available in the `docs/phase2` directory..
