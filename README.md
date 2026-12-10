# 🎱 Billiard Club Manager — KMP Desktop + Room

Bilyard xonasini boshqarish uchun desktop app.

**Texnologiyalar:** Kotlin Multiplatform (shared + desktopApp), Compose Multiplatform Desktop (Material3, dark theme), **Room KMP 2.8.3** + `sqlite-bundled` (JVM desktop), Coroutines + StateFlow, kotlinx-datetime.

**Baza fayli:** `~/.billiardapp/billiard_club.db` (bitta ko'chiriladigan `.db` fayl)
**Cheklar:** `~/.billiardapp/cheklar/`

## Funksiyalar

### 🎱 Stollar
- Stollar soni cheksiz: qo'shish / tahrirlash / o'chirish, har bir stolga alohida soatlik narx.
- `Boshlash` → jonli taymer (1 soniyada yangilanadi) + hozirgi summa.
- Hisoblash: **daqiqabay, ceil** — `cost = hourlyPrice * ceil(sec/60) / 60`, min 1 daqiqa.
- Vaqt to'xtatilganda (partiya yopilganda yoki stol yakunlanganda) summa **1000 ga pastga yaxlitlanadi** —
  masalan `15 833` → `15 000`, va bazaga ham shu yaxlitlangan ko'rinishda yoziladi.
- **⏱ Taymerni yangilash (partiya)** → mijoz "taymerni yangila" desa:
  joriy partiya summasi hisoblanib yoziladi, taymer noldan boshlanadi.
  Har bir partiyaning vaqti/davomiyligi/summasi `📋 Ko'rish` oynasida ko'rinadi.
  Sessiya yakunida **stol hisobi = barcha partiyalar yig'indisi** (chekda ham partiyalar ro'yxati chiqadi).
- **🔔 Eslatma (budilnik)** → stolga summa yoki vaqt chegarasi qo'yiladi va yetganda dastur xabar beradi:
  - **Summa bo'yicha** — «stol hisobi (yoki stol + bar) 100 000 so'mga yetganda»;
  - **Vaqt bo'yicha** — necha soatga (`1`, `1.5`, `2` ...) — shu soat o'tgach;
  - yetganda: **ovozli signal + tray bildirishnomasi + ekranda katta dialog**
    (stol summasi, bar va jami ko'rsatiladi), kartada esa eslatma holati (`yana 18 000 so'm` / `yana 12 daq`).
  - bir eslatma faqat bir marta signal beradi; sessiya yopilganda/bekor qilinganda o'chiriladi.
- `+ Bar` → ochiq sessiyaga mahsulot yozish (stok avtomatik kamayadi, yetmasa xato).
- `🍺 Zakazlar (N)` → stolga yozilgan barcha bar zakazlarini ko'rish, o'chirish yoki yana qo'shish.
- `Yopish` → chegirma + to'lov turi (Naqd/Karta/Click) → **chek** generatsiya.
- `Bekor qilish` → stokni qaytaradi.

### 🍺 Bar
- Mahsulot: nomi, kategoriya, **kirish narxi**, **sotish narxi**, qoldiq, birlik.
- Qidiruv, kirim (`+` omborga), tahrirlash, o'chirish.
- **Ombor tannarxi** — qoldiqdagi mahsulotlarning **kirish narxi** bo'yicha umumiy summasi
  (pastda «Tannarx», yonida sotish qiymati «Kassa» ko'rsatiladi).
- `To'g'ridan-to'g'ri savdo` — stolsiz mijozga sotish (alohida chek + jurnal).

### 💸 Xarajatlar
- Xarajat qo'shish: **sababi** (majburiy), kategoriya, summa, to'lov turi, sana va izoh.
- Zametkalar bo'limidan **«💸 Xarajatga o'tkazish»** qilingan yozuvlar shu yerga avtomatik
  xarajat sifatida tushadi (kategoriya — *Boshqa*, to'lov — *Naqd*).
- Kategoriyalar: Oylik, Ijara, Kommunal, Ta'mirlash, Mahsulot, Transport, Boshqa.
- Ro'yxatda qidiruv, kategoriya bo'yicha filtr, tahrirlash va o'chirish.
- Sana oralig'i paneli: Bugun / Hafta / Oy / Jami / Oraliq bo'yicha filtr va davr summasi.
- **📥 Excel eksporti**: ko'rinib turgan ro'yxat `.xlsx` ga yoziladi.
  Ustunlar dasturdagi jadval bilan bir xil: **SANA | SABAB | KATEGORIYA | TO'LOV | SUMMA**
  (izoh sabab ostida shu katakda chiqadi), oxirida **JAMI** qatori.

### 📝 Zametkalar
- Zametka qo'shish: **sana**, **sabab** (majburiy) va **qancha pul** + ixtiyoriy izoh.
- Ro'yxatda qidiruv, «Kelayotgan / O'tgan» filtri, tahrirlash va **o'chirish**.
- Saqlashda **«Qayerga o'tkazish?»** tanlovi:
  - *📝 Zametkada qolsin* — yozuv shu ro'yxatda qoladi;
  - *📤 Atchotga topshirish* — summa **«Topshirilgan atchot»** bo'limiga o'tadi;
  - *💸 Xarajatga o'tkazish* — summa **«Xarajatlar»** bo'limiga xarajat sifatida yoziladi.
- O'tkazilgan yozuvlar zametkalar ro'yxatida **qolmaydi** va bu yerdagi jami summalarga kirmaydi.
- Yuqorida kelayotgan zametkalar soni va umumiy summasi ko'rsatiladi.
- Summa kiritilmasa ham bo'ladi — oddiy eslatma sifatida saqlanadi.
- **Zametka summasi hisobotda sof foydadan ayriladi** — sanasi hisobot davriga tushadigan zametkalar yig'indisi ayriladi.
- Summasiz zametkalar faqat eslatma bo'lib qoladi (foydaga ta'sir qilmaydi).

### 📤 Topshirilgan atchot
- Zametkalarda «📤 Atchotga topshirish» qilingan yozuvlar shu bo'limga yig'iladi.
- Sana oralig'i paneli (Bugun / Hafta / Oy / Jami / Oraliq) bo'yicha filtr.
- **Davr summasi** va **jami topshirilgan** summa alohida ko'rsatiladi.
- Har bir yozuv yonida:
  - **↩** — zametkalarga qaytarish (atchotdan chiqarish);
  - **🗑** — xato yozuvni butunlay o'chirish (tasdiqlash bilan).
- **Bu summa hisobotlarda «📤 Atchotlar» yacheykasida ko'rsatiladi.**

### 📊 Hisobotlar
- **Kunlik / Haftalik / Oylik / Jami** tablar.
- Kartalar: Stol daromadi, Bar savdo, Bar foydasi (sotish−kirish), JAMI daromad,
  Xarajatlar, faol Zametkalar, **Sof foyda** va **Atchotlar**.
- Sessiyalar soni, chegirmalar, TOP-10 mahsulot, cheklar ro'yxati.
- Xato yozilgan chekni **🗑 o'chirish** (tasdiqlash bilan). Chek bog'langan sessiya yoki
  to'g'ridan-to'g'ri bar savdosi ham bekor qilinadi — summalar hisobotdan chiqadi, stolga
  yozilgan bar mahsulotlari omborga qaytadi.

**Hisobot qoidasi (chalkashmasligi uchun):**
- **Stollar** kartasi — faqat vaqt puli (`tableSum`).
- **Bar savdo/foyda** — barcha bar savdosi: to'g'ridan-to'g'ri savdo **va** stolga biriktirilgan savdo.
  Stoldagi savdo faqat **stol yopilganda** hisobga olinadi (to'lov o'sha paytda olinadi),
  bekor qilingan sessiyalarning savdosi esa hisobotga kirmaydi.
- **JAMI daromad = Stollar + Bar savdo − chegirma.** Stol kartasidagi jami summada bar bo'lsa ham,
  u bar qatorida bir marta hisoblanadi — ikki marta qo'shilmaydi.
- **Sof foyda = JAMI daromad − xarajatlar − zametkalar** (faqat zametkada qolgan yozuvlar ayriladi).
- **Atchotlar = shu davrda topshirilgan atchot summasi** (alohida yacheyka).
- **Zametkalar** kartasida faqat zametkada qolgan (o'tkazilmagan) yozuvlar yig'indisi ko'rsatiladi —
  atchotga topshirilganlar sof foyda bo'ladi, xarajatga o'tkazilganlar xarajatlar qatorida hisoblanadi.
- Hisobotda "stolga" va "alohida" savdo yorliqlari ko'rsatiladi, Excelda ham shu taqsimot bor.

### 📅 Sana oralig'i (barcha hisob sahifalarida)
- **Hisobotlar, Xarajatlar, Zametkalar va Tarix/Jurnal** sahifalarida bir xil panel:
  **Bugun / Hafta / Oy / Jami / Oraliq**.
- **Oraliq** → *Dan* va *Gacha* kalendarlaridan ixtiyoriy davr tanlanadi.
- Tanlangan davr har doim panelda yozib ko'rsatiladi (masalan `📅 Davr: 01.11.2026 – 03.11.2026`),
  shuning uchun qaysi davr hisoblanayotgani doim ko'rinib turadi.
- Ro'yxatlar, jami summalar va kartalar tanlangan davr bo'yicha qayta hisoblanadi.

### 🧾 Chek
- Chiroyli matnli chek: klub nomi, stol, davomiylik, tarif, **partiyalar ro'yxati va ularning jami**,
  bar pozitsiyalari, chegirma, JAMI.
- **Chop etish** (PrinterJob dialog) + **faylga saqlash** (.txt).

### 🧾 Tarix / Jurnal
- Barcha harakatlar `logs` jadvalida: TABLE_START/STOP, BAR_SALE, PRODUCT, EXPENSE, NOTE, SYSTEM — summa bilan.
- Yuqoridagi sana oralig'i paneli bilan kerakli davr tanlanadi; ro'yxat va summa shu davr bo'yicha ko'rsatiladi.

### ⚙️ Sozlamalar
- Klub nomi, standart soatlik narx. Birinchi ishga tushishda 6 ta stol + 4 demo mahsulot avtomatik yaratiladi.
- **Portable baza:** joriy `.db` yo'lini ko'rish, boshqa `.db` tanlash, izchil nusxa saqlash, standart joyga qaytish.

## Portable baza (`.db` ni ko'chirish)

Butun baza — **bitta `.db` fayl**. WAL (Write-Ahead Logging) rejimi ishlatiladi, lekin dastur
yopilganda baza checkpoint qilinadi va `-wal` / `-shm` yon fayllari o'chiriladi — papkada
faqat `.db` fayl qoladi. (WAL Windows, Linux va macOS'da bir xil ishlaydi; eski `TRUNCATE`
rejimi Windows'da yozishda "disk I/O error" berardi.)

> Muhim: dastur **ochiq turganda** `.db` faylni qo'lda nusxalamang — oxirgi yozuvlar hali
> `-wal` faylida bo'lishi mumkin. Buning uchun **Sozlamalar → 💾 Nusxa saqlash** ishlatiladi
> (u `VACUUM INTO` bilan bitta yaroqli `.db` yaratadi).

**Boshqa kompyuterga / papkaga ko'chirish:**
1. `.db` faylni nusxalang (masalan USB yoki tarmoq orqali).
2. Yangi kompyuterda: **Sozlamalar → 💾 Ma'lumotlar bazasi → 📂 Boshqa .db tanlash**.
3. Dasturni qayta ishga tushiring — barcha ma'lumotlar shu fayldan o'qiladi.

Fayl `~/.billiardapp/billiard_club.db` ustiga ko'chirilsa, hech narsa tanlash shart emas.

**Nusxa (backup):** Sozlamalardagi `💾 Nusxa saqlash` `VACUUM INTO` bilan izchil nusxa oladi —
dastur ishlab turgan paytda ham xavfsiz. Standart papka: `~/.billiardapp/backup/`.

**Yo'lni qo'lda berish** (konfiguratsiya faylidan ustun turadi):
```bash
BILLIARD_DB=/home/user/baza.db ./gradlew :desktopApp:run
# yoki
./gradlew :desktopApp:run -Dbilliard.db=/home/user/baza.db
```

Tanlangan yo'l `~/.billiardapp/db_path.txt` da saqlanadi. Fayl topilmasa yoki o'qilmasa,
dastur xavfsiz tarzda standart joyga qaytadi. Tanlashdan oldin fayl tekshiriladi:
SQLite sarlavhasi, `PRAGMA user_version` (1..9) va `tables` jadvali mavjudligi.

## Loyiha strukturasi

```
shared/src/commonMain/.../data/entity/Entities.kt   — 14 ta Room entity
shared/src/commonMain/.../data/dao/Daos.kt          — 13 ta DAO (Flow + suspend)
shared/src/commonMain/.../data/BilliardDatabase.kt  — RoomDatabase
shared/src/commonMain/.../data/DatabaseBuilder.kt   — expect + BundledSQLiteDriver (WAL)
shared/src/jvmMain/.../data/DatabaseBuilder.jvm.kt  — DatabaseLocation.activePath() (actual)
shared/src/commonMain/.../data/DatabaseLocation.kt  — portable `.db` yo'li (expect)
shared/src/jvmMain/.../data/DatabaseLocation.jvm.kt — yo'l, tekshirish, VACUUM INTO nusxa
shared/src/commonMain/.../data/repository/         — barcha biznes operatsiyalar
shared/src/commonMain/.../domain/Billing.kt         — tarif, format, report, check text
shared/src/commonMain/.../domain/TableAlerts.kt     — stol eslatmalari (summa/vaqt budilniki)
shared/src/commonMain/.../ui/screens/              — Tables, Bar, Reports, History, Settings
shared/src/commonMain/.../ui/viewmodel/            — AppViewModel (yagona state)
desktopApp/src/main/.../main.kt                     — Window 1280x800 + DB init
```

## Moslashuvchan UI (responsive)

- Oyna o'lchamiga qarab 3 rejim ishlaydi: **Compact** (kontent < 760dp), **Medium** (760–1040dp), **Expanded** (>= 1040dp).
- Tor oynada yon menyu ikonkalar paneliga (rail) aylanadi, keng jadvallar kartalar ko'rinishiga o'tadi, filtrlar/tugmalar keyingi qatorga tushadi.
- Hisobotlarda 4 ta karta tor ekranda 2×2 ko'rinishida, pastki bloklar ustma-ust joylashadi.
- Eng kichik oyna o'lchami: **780×560** (`main.kt` dagi `window.minimumSize`).

## Ishga tushirish

```bash
./gradlew :desktopApp:run
# yoki hot reload:
./gradlew :desktopApp:hotRun --auto
```

Distributiv (msi/deb/dmg):
```bash
./gradlew :desktopApp:createDistributable
./gradlew :desktopApp:packageDistributionForCurrentOS
```

## Windows setup (.exe / .msi) yasash

Muhim: Windows installer **faqat Windows da** yig'iladi (jpackage + WiX talabi —
Linux da MSI/EXE qilib bo'lmaydi). 2 ta yo'l:

**1-usul — Windows kompyuterda (JDK 17+ o'rnatilgan bo'lsin):**
```bat
cd BilliardApp
gradlew.bat :desktopApp:packageMsi
gradlew.bat :desktopApp:packageExe
```
Tayyor fayllar:
- `desktopApp\build\compose\binaries\main\msi\BilliardClubManager-2.4.0.msi`
- `desktopApp\build\compose\binaries\main\exe\BilliardClubManager-2.4.0.exe`

O'rnatishda papka tanlash oynasi chiqadi, Start menyuga yorliq qo'shiladi.
Keyingi versiyalar ustiga o'rnatiladi (`upgradeUuid` qotirilgan — uni o'zgartirmang).

**2-usul — GitHub Actions (Windows sizda bo'lmasa):**
Repo ni GitHub ga push qiling → Actions → `Windows installer (MSI + EXE)` →
`Run workflow` → tugagach `windows-msi` / `windows-exe` artifact ni yuklab oling.
`v1.0` kabi tag push qilinsa avtomatik ishga tushadi.

Test:
```bash
./gradlew :shared:jvmTest
```

## Muhim Gradle eslatma
- Kotlin `2.3.10` + KSP `2.3.10` + Room `2.8.3` + SQLite `2.7.1` — KSP hali Kotlin 2.4 ni qo'llamagani uchun atay 2.3.10 ga tushirilgan.
- `shared/build.gradle.kts` da `kspJvm(room-compiler)` va `room { schemaDirectory }` shart.
