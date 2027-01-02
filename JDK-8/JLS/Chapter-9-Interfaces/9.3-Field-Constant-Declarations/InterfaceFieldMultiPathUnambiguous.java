/*
 * @test
 * @summary JLS 9.3 (Java SE 8), Example 9.3-2: if a single field is inherited
 *          multiple times from the same interface through different paths,
 *          only a single member results and a simple-name reference to it is
 *          not ambiguous.
 * @run main InterfaceFieldMultiPathUnambiguous
 */

public class InterfaceFieldMultiPathUnambiguous {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface BaseColors {
        int RED = 1, GREEN = 2, BLUE = 4;
    }
    interface RainbowColors extends BaseColors {
        int YELLOW = 3, ORANGE = 5, INDIGO = 6, VIOLET = 7;
    }
    interface PrintColors extends BaseColors {
        int YELLOW = 8, CYAN = 16, MAGENTA = 32;
    }
    interface LotsOfColors extends RainbowColors, PrintColors {
        int FUCHSIA = 17, VERMILION = 43, CHARTREUSE = RED + 90;
    }

    public static void main(String[] args) {
        check(LotsOfColors.RED == 1, "RED inherited through multiple paths is unambiguous");
        check(LotsOfColors.CHARTREUSE == 91, "initializer referencing RED compiles and evaluates");
        check(RainbowColors.YELLOW == 3 && PrintColors.YELLOW == 8,
              "distinct YELLOW fields remain separately accessible through their declaring interfaces");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
