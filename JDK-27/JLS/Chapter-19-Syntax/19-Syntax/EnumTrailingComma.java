/*
 * @test
 * @summary JLS 19 (EnumBody): an enum body may have a trailing comma after
 *          the last enum constant, with or without enum body declarations.
 * @run main EnumTrailingComma
 */

public class EnumTrailingComma {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum E { A, B, }
    enum F { A, B,; int f = 7; }

    public static void main(String[] args) {
        check(E.values().length == 2 && E.values()[1] == E.B,
              "trailing comma without enum body declarations");
        check(F.values().length == 2 && F.A.f == 7 && F.B.f == 7,
              "trailing comma before enum body declarations");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
