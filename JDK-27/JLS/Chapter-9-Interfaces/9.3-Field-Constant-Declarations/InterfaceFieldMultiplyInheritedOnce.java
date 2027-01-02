/*
 * @test
 * @summary JLS 9.3 (Example 9.3-2): a field inherited through several paths
 *          from the same interface is inherited only once and may be referred
 *          to by its simple name without ambiguity.
 * @run main InterfaceFieldMultiplyInheritedOnce
 */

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

public class InterfaceFieldMultiplyInheritedOnce {
    public static void main(String[] args) {
        if (LotsOfColors.CHARTREUSE != 91)
            throw new AssertionError("CHARTREUSE: " + LotsOfColors.CHARTREUSE);
        if (LotsOfColors.RED != 1 || LotsOfColors.GREEN != 2 || LotsOfColors.BLUE != 4)
            throw new AssertionError("multiply inherited constants");
        System.out.println("PASS");
    }
}
