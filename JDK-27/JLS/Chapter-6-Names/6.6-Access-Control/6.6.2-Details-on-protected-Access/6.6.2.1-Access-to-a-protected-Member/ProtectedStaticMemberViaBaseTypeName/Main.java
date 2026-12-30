/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 27): the additional restriction that limits a
 *          qualified-name access to a protected member to the subclass type
 *          applies only to instance members. A protected static member is
 *          accessible from a subclass in another package via the base class
 *          type name.
 * @compile Base.java Sub.java Main.java
 * @run main psb2.Main
 */

package psb2;

import psb1.Base;

public class Main extends Base {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        check(Base.k == 5, "protected static member via base type name");
        check(Sub.viaBase() == 5, "protected static member accessed from sibling subclass");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
