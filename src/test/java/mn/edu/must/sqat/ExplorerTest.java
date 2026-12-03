package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 * Гүн 0..5 хүртэлх БҮХ event-дарааллыг 3 эхлэлийн төлөвөөс гүйцэтгэж, I1-I3 инвариантыг шалгана.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул эхний олдсон зөрчил нь хамгийн богино сөрөг жишээ.
 */
class ExplorerTest {

    static final int MAX_DEPTH = 5;
    static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    static final String[] NAMES = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final List<Consumer<GumballMachine>> EVENTS = List.of(
            GumballMachine::insertCoin,
            GumballMachine::ejectCoin,
            GumballMachine::turnCrank,
            m -> m.refill(2));

    /** Зөрчигдсөн инвариантуудын нэр; хоосон бол зөрчилгүй. */
    static List<String> violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1 (gumballs >= 0)");
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0))
            v.add("I2 (SOLD_OUT <=> gumballs == 0)");
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY))
            v.add("I3 (hasCoin <=> READY)");
        return v;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        int checked = 0, nonEmpty = 0, bad = 0;
        String firstCounterexample = null;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.size(), depth);
            for (int start : INITIAL_GUMBALLS) {
                for (int code = 0; code < count; code++) {
                    // code-ийг 4-тын тооллын системээр задлаж depth урттай дараалал гаргана
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.size()) seq[i] = c % EVENTS.size();

                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) EVENTS.get(e).accept(m);
                    checked++;
                    if (depth > 0) nonEmpty++;

                    List<String> v = violations(m);
                    if (!v.isEmpty()) {
                        bad++;
                        if (firstCounterexample == null) {
                            StringBuilder sb = new StringBuilder();
                            for (int e : seq) sb.append(sb.length() == 0 ? "" : ", ").append(NAMES[e]);
                            firstCounterexample = "start gumballs=" + start + ", depth=" + depth
                                    + ", sequence=[" + sb + "], violated=" + v
                                    + ", final state=" + m.getState() + " hasCoin=" + m.hasCoin()
                                    + " gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
        }
        System.out.println("=== Bounded model checker (depth 0.." + MAX_DEPTH + ", starts {0,1,3}, 4 events) ===");
        System.out.println("Executions checked (incl. empty sequence): " + checked);
        System.out.println("Non-empty sequences checked:               " + nonEmpty);
        System.out.println("Sequences violating an invariant:          " + bad);
        System.out.println("Shortest counterexample: "
                + (firstCounterexample == null ? "none (no violation up to depth " + MAX_DEPTH + ")" : firstCounterexample));

        assertEquals(4095, checked, "all sequences up to depth 5 must be explored");
        assertEquals(0, bad, "invariant violated; shortest counterexample: " + firstCounterexample);
    }
}
