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
