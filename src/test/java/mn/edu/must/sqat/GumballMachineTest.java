package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: бэлтгэл (эх төлөвт хүргэх) -> event -> assert (очих төлөв, буцаах утга, үлдэгдэл/dispensed).
 */
class GumballMachineTest {

    /** READY төлөвт байгаа машин (n бохьтой). */
    private static GumballMachine readyWith(int n) {
        GumballMachine m = new GumballMachine(n);
        m.insertCoin();
        return m;
    }

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    void init_positiveGumballs_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zeroGumballs_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE ----------

    @Test
    void t01_idle_insertCoin_goesToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refillPositive_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY ----------

    @Test
    void t05_ready_insertCoin_ignoredStaysReady() {
        GumballMachine m = readyWith(3);
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void t06_ready_ejectCoin_goesToIdle() {
        GumballMachine m = readyWith(3);
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t07_ready_turnCrankManyLeft_goesToIdle() {
        GumballMachine m = readyWith(3);
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrankLastOne_goesToSoldOut() {
        GumballMachine m = readyWith(1);
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refillPositive_staysReady() {
        GumballMachine m = readyWith(3);
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- SOLD_OUT ----------

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refillPositive_goesToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---------- refill(n <= 0): дурын төлөвт өөрчлөлтгүй ----------

    @Test
    void r_any_refillNonPositive_rejectedNoChange() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- Хэсэг D: регресс (checker-ийн хамгийн богино сөрөг жишээ) ----------

    /** Сөрөг жишээ: new GumballMachine(1), [insertCoin, turnCrank] -> SOLD_OUT боловч hasCoin==true (I3). */
    @Test
    void regression_lastGumballSold_coinIsConsumed() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "I3: no coin may remain in SOLD_OUT");
    }
}
