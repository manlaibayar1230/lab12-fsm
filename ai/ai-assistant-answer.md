# AI туслахын гаралт (нэмэлт даалгавар)

AI: Claude. Шинэ контекст, зөвхөн `GumballMachine.java`-гийн толгойн спецификацийн текст (+ конструктор ба талбаруудын нэр) өгсөн.
Асуулт 1: "Mermaid stateDiagram гарга". Асуулт 2: "Энэ машинд байж болох инвариантуудыг санал болго".
Доорх нь AI-ийн хариулт, өөрчлөлтгүй.

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n), n > 0
    [*] --> SOLD_OUT: new GumballMachine(0)

    IDLE --> READY: insertCoin / true (hasCoin = true)
    IDLE --> IDLE: ejectCoin / false
    IDLE --> IDLE: turnCrank / false

    READY --> READY: insertCoin / false (extra coin returned)
    READY --> IDLE: ejectCoin / true (coin returned, hasCoin = false)
    READY --> IDLE: turnCrank [gumballs > 0 after dispensing] / true (gumballs--, dispensed++)
    READY --> SOLD_OUT: turnCrank [gumballs == 0 after dispensing] / true (gumballs--, dispensed++)

    SOLD_OUT --> SOLD_OUT: insertCoin / false (coin returned immediately)
    SOLD_OUT --> SOLD_OUT: ejectCoin / false
    SOLD_OUT --> SOLD_OUT: turnCrank / false

    SOLD_OUT --> IDLE: refill(n > 0) / true (gumballs += n)
    IDLE --> IDLE: refill(n > 0) / true (gumballs += n)
    READY --> READY: refill(n > 0) / true (gumballs += n)
```

Invariants (AI):

1. gumballs >= 0 at all times.
2. dispensed >= 0, and dispensed never decreases. It increases by exactly 1 only on a successful turnCrank from READY.
3. The initial gumballs value plus the total refilled amount equals gumballs + dispensed. The total number of gumballs is conserved.
4. state == SOLD_OUT if and only if gumballs == 0.
5. state == READY if and only if hasCoin == true.
6. state == IDLE implies hasCoin == false and gumballs > 0.
7. state == SOLD_OUT implies hasCoin == false. A coin is never held in SOLD_OUT because it is returned immediately.
8. state == READY implies gumballs > 0. A coin cannot be accepted when the machine is empty.
9. state is always exactly one of IDLE, READY or SOLD_OUT, and is never null.
10. A method returns true if and only if it changed the machine (a transition occurred). It returns false when the call is ignored, and an ignored call leaves state, hasCoin, gumballs and dispensed unchanged.
11. turnCrank dispenses a gumball (gumballs decreases by 1 and dispensed increases by 1) only when state == READY before the call. After it, hasCoin == false.
12. refill(n) with n <= 0 does not change the machine. With n > 0, gumballs increases by exactly n. If the state was SOLD_OUT it becomes IDLE. Otherwise the state and hasCoin are unchanged.
13. At most one coin is held at any time (hasCoin is boolean), so a second insertCoin in READY never increases the coin count.
14. The constructor rejects a negative initialGumballs. The initial state is SOLD_OUT if initialGumballs == 0, otherwise IDLE, with hasCoin == false and dispensed == 0.
