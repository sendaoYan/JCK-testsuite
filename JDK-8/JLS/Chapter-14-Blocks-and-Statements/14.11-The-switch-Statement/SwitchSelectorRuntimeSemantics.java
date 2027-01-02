/*
 * @test
 * @summary JLS 14.11 (Java SE 8): evaluating a switch whose selector is null
 *          throws NullPointerException (unboxing a null wrapper or switching on
 *          a null String); when no case matches and there is no default label,
 *          the switch statement completes normally; String and boxed integral
 *          selectors are supported.
 * @run main SwitchSelectorRuntimeSemantics
 */

public class SwitchSelectorRuntimeSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        // Null Integer selector: unboxing throws NullPointerException.
        Integer i = null;
        boolean caught = false;
        try {
            switch (i) {
                default: break;
            }
        } catch (NullPointerException expected) {
            caught = true;
        }
        check(caught, "null Integer selector throws NullPointerException");

        // Null String selector: switch throws NullPointerException.
        String nullStr = null;
        caught = false;
        try {
            switch (nullStr) {
                case "a": break;
                default: break;
            }
        } catch (NullPointerException expected) {
            caught = true;
        }
        check(caught, "null String selector throws NullPointerException");

        // No matching case and no default: completes normally, no branch runs.
        int count = 0;
        switch (9) {
            case 1: count++; break;
            case 2: count++; break;
        }
        check(count == 0, "no match and no default completes normally");

        // String selector.
        String result = "";
        switch ("b") {
            case "a": result = "A"; break;
            case "b": result = "B"; break;
            case "c": result = "C"; break;
            default: result = "D";
        }
        check("B".equals(result), "String selector selects matching case");

        // Boxed Character and Byte selectors.
        Character ch = 'b';
        int r = 0;
        switch (ch) {
            case 'a': r = 1; break;
            case 'b': r = 2; break;
        }
        check(r == 2, "Character selector unboxes to char");

        Byte b = 3;
        r = 0;
        switch (b) {
            case 1: r = 1; break;
            case 3: r = 3; break;
        }
        check(r == 3, "Byte selector unboxes to byte");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
