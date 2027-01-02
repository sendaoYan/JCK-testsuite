/*
 * @test
 * @summary JLS 6.6.2.2 (Java SE 8): a protected constructor is accessible from
 *          a subclass in another package via a qualified superclass
 *          constructor invocation E.super(...) and via a qualified anonymous
 *          class instance creation expression E.new C(...){...}.
 * @compile Outer.java Base.java SubInner.java Main.java
 * @run main pcq2.Main
 */

package pcq2;

import pcq1.Outer;

public class Main {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        Outer o = new Outer();
        SubInner si = new SubInner(o, 7);
        check(si.v == 7, "qualified superclass constructor invocation o.super(7)");
        Outer.Inner anon = o.new Inner(3) { };           // qualified anonymous class creation
        check(anon.v == 3, "qualified anonymous class creation o.new Inner(3){}");
        Outer.Inner anon2 = new Outer().new Inner(4) { };
        check(anon2.v == 4, "qualified anonymous class creation on a Primary expression");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
