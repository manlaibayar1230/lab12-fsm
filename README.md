# Лаборатори №12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

**Нэр:** Манлайбаяр  
**Оюутны код:** B222270080

`java -version`:

```
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)
```

`mvn -version`:

```
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\tools\apache-maven-3.9.9
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A: Бохь зарагч машины FSM (Mermaid)

Спецификаци: `src/main/java/mn/edu/must/sqat/GumballMachine.java` файлын толгойн тайлбар.
Шошго нь лекцийн `event [guard] / activity (буцаах утга)` хэлбэртэй.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : 1. insertCoin / hasCoin=true (true)
    IDLE --> IDLE : 2. ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : 3. turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : 4. refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : 5. insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : 6. ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : 7. turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : 8. turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : 9. refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : 10. insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : 11. ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : 12. turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : 13. refill(n) [n > 0] / gumballs+=n (true)
```

Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. Үүнээс гадна дурын төлөвт
`refill(n) [n <= 0]` нь өөрчлөлтгүй, `false` буцаана (диаграмыг ачаалахгүйн тулд хүснэгтэд нэг мөрөөр тэмдэглэв).

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java` — шилжилт бүрд нэг тест.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positiveGumballs_goesToIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zeroGumballs_goesToSoldOut` |
| 1 | IDLE | insertCoin | — | READY (true) | `t01_idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE (true) | `t04_idle_refillPositive_staysIdle` |
| 5 | READY | insertCoin | — | READY (false) | `t05_ready_insertCoin_ignoredStaysReady` |
| 6 | READY | ejectCoin | — | IDLE (true) | `t06_ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE (true) | `t07_ready_turnCrankManyLeft_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT (true) | `t08_ready_turnCrankLastOne_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY (true) | `t09_ready_refillPositive_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE (true) | `t13_soldOut_refillPositive_goesToIdle` |
| R | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `r_any_refillNonPositive_rejectedNoChange` |

Ажиллуулалт: `mvn clean test 2>&1 | tee results/mvn-test-B.txt` →
**`Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS** (13 шилжилт + эхлэлийн 2 + refill(n<=0) 1).

**Юу батлав / юу баталж чадахгүй вэ.** Бүх тест ногоон гарсан нь 13 шилжилт тус бүрийг (мөн эхлэлийн 2-ыг)
ядаж нэг удаа гүйцэтгэхэд машин зөв төлөв рүү очиж, зөв утга буцааж, үлдэгдэл/dispensed-ээ зөв өөрчилдөгийг баталж байна.
Харин тест бүр зөвхөн нэг богино бэлтгэл + нэг event-ийг, зөвхөн бидний assert хийсэн талбаруудаар шалгадаг тул
assert хийгээгүй талбар (жишээ нь `hasCoin`) буруу үлдэх, эсвэл хэд хэдэн шилжилт дараалсны дараа инвариант зөрчигдөх
тохиолдлыг баталж чадахгүй — шилжилтийн 100% хамралт нь "алдаагүй" гэсэн үг биш.

## Хэсэг C: Мини bounded model checker

Checker: `src/test/java/mn/edu/must/sqat/ExplorerTest.java` (JUnit тест). 4 event
(`insertCoin, ejectCoin, turnCrank, refill(2)`), эхний бохь `{0, 1, 3}`, гүн 0→5 хүртэл өсгөж (iterative deepening)
бүх дарааллыг гүйцэтгээд эцсийн төлөвт I1–I3-ыг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй, эхнийхийг
(= хамгийн богино) хадгална, төгсгөлд нь `assert зөрчлийн_тоо == 0`.

`mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt` гаралтаас:

```
=== Bounded model checker (depth 0..5, starts {0,1,3}, 4 events) ===
Executions checked (incl. empty sequence): 4095
Non-empty sequences checked:               4092
Sequences violating an invariant:          196
Shortest counterexample: start gumballs=1, depth=2, sequence=[insertCoin, turnCrank], violated=[I3 (hasCoin <=> READY)], final state=SOLD_OUT hasCoin=true gumballs=0
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

- Нийт шалгасан: **4095** гүйцэтгэл (1365 дараалал × 3 эхлэл; хоосон дарааллыг тооцохгүй бол 4092).
- Зөрчилтэй дараалал: **196**.
- **Хамгийн богино сөрөг жишээ:** `new GumballMachine(1)` → `insertCoin, turnCrank` → төлөв `SOLD_OUT`, гэтэл
  `hasCoin == true` → **I3 зөрчигдөв**.

**Хэсэг B яагаад алдсан бэ?** Яг энэ дараалал Хэсэг B-д `t08_ready_turnCrankLastOne_goesToSoldOut` тестээр
гүйцэтгэгдсэн (READY, 1 бохь → turnCrank → SOLD_OUT). Гэвч тэр тест зөвхөн очих төлөв, буцаах утга, үлдэгдэл ба
dispensed-ийг assert хийсэн бөгөөд `hasCoin`-ийг шалгаагүй тул ногоон гарсан. Шилжилтийн хамралт нь "энэ мөрийг
ажиллуулсан"-ыг л баталдаг, ажиллуулсны дараах БҮХ төлвийн хувьсагч зөв эсэхийг биш; харин checker нь инвариантыг
assert-ийн сонголтоос үл хамааран ямар ч дарааллын дараа бүхэлд нь шалгадаг тул шууд барьсан.

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()`-д `hasCoin = false` зөвхөн `gumballs > 0` (→ IDLE) салбарт байсан. Сүүлийн бохь зарагдаж
SOLD_OUT руу ороход зоос "мартагдаж" `hasCoin == true` хэвээр үлддэг → I3 зөрчигдөнө.

**D1 — регресс тест (засахаас өмнө, улаан).** Сөрөг жишээг `GumballMachineTest.regression_lastGumballSold_coinIsConsumed`
болгож нэмэв. `mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt`:

```
[ERROR]   GumballMachineTest.regression_lastGumballSold_coinIsConsumed:179 I3: no coin may remain in SOLD_OUT ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

**D2 — засвар** (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн; `git diff Starter HEAD -- src/main`):

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;          // зоос аль ч салбарт зарцуулагдана (SOLD_OUT-д мартагдаж байсан)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
```

Засварын дараа:

- `results/checker-clean.txt` (`mvn test -Dtest=ExplorerTest`): `Executions checked (incl. empty sequence): 4095`,
  `Non-empty sequences checked: 4092`, `Sequences violating an invariant: 0` → **гүн 5 хүртэл зөрчилгүй**, BUILD SUCCESS.
- `results/mvn-test-final.txt` (`mvn clean test`): `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS
  (GumballMachineTest 17 = 16 шилжилтийн тест + 1 регресс, ExplorerTest 1). Регресс тест улаан → ногоон болов.

**"Гүн 5-д зөрчилгүй" = баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн бидний сонгосон хязгаарлагдмал орчинд — эхний бохь
{0, 1, 3}, 4 event (refill зөвхөн 2-оор), 5-аас ихгүй алхам — инвариант зөрчигдөхгүйг бүрэн шалгасан гэсэн үг;
6+ алхамтай, өөр эхний утгатай (жишээ нь маш том тоо, overflow), эсвэл өөр refill(n) утгатай дараалалд алдаа гарах
боломжийг үгүйсгэхгүй. Мөн бид зөвхөн I1–I3-ыг шалгасан тул спецификацийн бусад шаардлага (буцаах утга, dispensed)
энд хамрагдаагүй. Энэ машины төлвийн орон зай жижиг тул практикт итгэл өндөр боловч математик баталгаа биш —
бүрэн баталгаанд бүх хүрэх боломжтой төлвийг (хязгааргүй гүнд) хамрах эсвэл индукцээр батлах хэрэгтэй.

## Дүгнэлт

Загвараас тест гаргах (Хэсэг B) нь FSM-ийн 13 шилжилт тус бүрийг ядаж нэг удаа ажиллуулж, хүлээгдэж буй төлөв ба
буцаах утгыг баримтжуулсан, уншихад ойлгомжтой, алдаа гарвал яг аль шилжилт эвдэрснийг заадаг тестүүдийг өгсөн.
Гэвч эдгээр тест бидний бичсэн assert-аар хязгаарлагддаг тул `t08` яг алдаатай дарааллыг ажиллуулсан ч `hasCoin`-ийг
шалгаагүйгээс ногоон гарч, алдааг алдсан. Инвариант шалгалт (Хэсэг C) нь "юуг assert хийх вэ" гэдгийг тест бүрт
биш, нэг удаа ерөнхий шинж (I1–I3) хэлбэрээр тодорхойлж, түүнийгээ 4095 гүйцэтгэл дээр автоматаар шалгасан тул
алдааг шууд, хамгийн богино сөрөг жишээтэй нь (`[insertCoin, turnCrank]`, эхний бохь 1) олсон. Хоёулаа бие биенээ
нөхдөг: checker алдааг олж, B-гийн загварчлалын тест түүнийг регресс тест болгон мөнхөлсөн. TLA+ шиг багаж энэ
лабын Хэсэг C-г "том" болгодог: бид гараараа бичсэн 30 мөрийн brute-force-ийн оронд TLC model checker төлвийн
орон зайг өөрөө (давхардсан төлвийг хасаж, BFS-ээр) хайж, хүрэх боломжтой БҮХ төлвийг гүний хязгааргүйгээр шалгаж,
сөрөг жишээг хамгийн богино trace хэлбэрээр гаргана. Мөн TLA+ нь инвариантаас гадна liveness ("зоос хийвэл
эцэст нь бохь эсвэл зоосоо авна") зэрэг цаг хугацааны шинж, зэрэгцээ үйлдлүүдийг шалгах боломж олгоно. Гэхдээ TLA+
нь кодыг бус загварыг шалгадаг тул загвар ба Java кодын хооронд зөрүү гарах эрсдэл үлдэх бөгөөд үүнийг
Хэсэг B маягийн тестүүд нөхнө.

## Нэмэлт даалгавар: AI-ийн диаграм ба инвариантыг харьцуулах

AI туслахад (Claude, шинэ контекст) зөвхөн кодын толгойн спецификацийг өгч "Mermaid stateDiagram гарга" болон
"инвариант санал болго" гэж асуув; бүтэн хариулт: [`ai/ai-assistant-answer.md`](ai/ai-assistant-answer.md).

AI-ийн диаграм 13 шилжилт + эхлэлийн 2-ыг бүгдийг нь оруулсан, шилжилт алдаагүй, зохиогоогүй, үл тоомсорлогдох
6 өөр рүүгээ буцах шилжилтийг (IDLE/SOLD_OUT-ийн ejectCoin, turnCrank, READY/SOLD_OUT-ийн insertCoin) ч санасан.
Харин `refill(n <= 0)` (false, өөрчлөлтгүй)-ийг огт дурдаагүй — бид хүснэгтэд тусад нь тэмдэглэсэн.
Guard-уудын хувьд READY + turnCrank-ийг `[gumballs > 0 after dispensing]` / `[gumballs == 0 after dispensing]` гэж
бохь гаргасны ДАРААХ утгаар бичсэн нь утгын хувьд манай `[gumballs > 1]` / `[gumballs == 1]`-тэй тэнцүү боловч
лекцийн хэлбэрт guard нь шилжилтийн ӨМНӨХ төлвөөр шалгагддаг тул манайх илүү зөв; мөн refill-ийн guard-ыг
`refill(n > 0)` гэж хаалт дотор бичиж `[guard]` хэлбэрийг мөрдөөгүй.
Инвариантын хувьд AI нь I1, I2, I3-ыг (№1, 4, 5) бүгдийг олсон; №6, 7, 8 (жишээ нь SOLD_OUT ⇒ hasCoin == false,
READY ⇒ gumballs > 0) нь I1–I3-аас шууд гарах үр дагавар тул шинэ мэдээлэл биш, харин №10–12, 14 нь төлвийн
инвариант биш, метод тус бүрийн өмнөх/дараах нөхцөл (pre/postcondition) юм.
ШИНЭ утгатай инвариант бол №3 — "эхний бохь + нийт refill = gumballs + dispensed" (бохь хадгалагдах хууль) ба
№2 "dispensed буурдаггүй": эдгээрийг манай checker шалгадаггүй бөгөөд бохь "алга болох" эсвэл давхар тоологдох
алдааг барих байсан тул checker-т нэмэх үнэтэй санаа.
Сонирхолтой нь, AI №7, 11-д "SOLD_OUT-д зоос байх ёсгүй, turnCrank-ийн дараа hasCoin == false" гэж хэлсэн нь яг
starter кодын нуугдмал алдаа байсан — спецификацийг уншсан AI зөв зан төлөвийг тодорхойлж чадсан ч кодыг
шалгаагүй тул алдааг өөрөө олоогүй, үүнийг checker олсон.
