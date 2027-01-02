/*
 * @test
 * @summary JLS 6.3.2.7: a labeled statement interacts with pattern variable
 *          scope through the "cannot complete normally" / reachable break rules.
 *          Here an if-then whose branch breaks the label introduces a pattern
 *          variable into the rest of the labeled block (6.3.2.2), and a labeled
 *          if-then with no reachable break targeting the label introduces a
 *          pattern variable after the labeled statement (6.3.2.7).
 * @run main LabeledStatement
 */

public class LabeledStatement {
    public static void main(String[] args) {
        Object o = "labelled";
        int len;
        L: {
            if (!(o instanceof String s)) {
                len = -1;
                break L;
            }
            len = s.length();
        }
        if (len != 8) throw new AssertionError("len " + len);

        // JLS 6.3.2.7: a labeled statement L: S introduces a pattern variable
        // iff S introduces it and S contains no reachable break for which L is
        // the break target. The then-branch throws, so there is no break L2.
        Object o2 = "labeled2";
        L2: if (!(o2 instanceof String s2)) {
            throw new IllegalArgumentException();
        }
        if (s2.length() != 8) throw new AssertionError("s2 len " + s2.length());

        System.out.println("PASS");
    }
}
