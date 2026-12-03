# Лаборатори №12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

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
