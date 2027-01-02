/*
 * @test
 * @summary JVMS 5.4.5 / 5.4.6: the transitive overriding example -- package P
 *          has A with package-private m(), B extends A with public m(), C
 *          extends B with package-private m(); package Q has D extends C with
 *          m().  D.m overrides B.m and transitively A.m, but cannot override
 *          C.m, so ((B)d).m() selects D.m and ((C)d).m() selects C.m.  A
 *          private method is never overridden: invokevirtual on a private
 *          method always selects the private declaration.
 * @compile MethodOverridingTransitive.jasm
 * @run main MethodOverridingTransitiveTest
 */

public class MethodOverridingTransitiveTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        // Private method is not overridden.
        Class<?> base = Class.forName("PrivateBase");
        Class<?> sub = Class.forName("PrivateSub");
        Object s = sub.getConstructor().newInstance();
        Object r = base.getMethod("call", base).invoke(null, s);
        check(r.equals(1), "invokevirtual on private method selects the private declaration, got " + r);

        // Transitive overriding example in packages P and Q.
        Class<?> a = Class.forName("P.A");
        Class<?> b = Class.forName("P.B");
        Class<?> c = Class.forName("P.C");
        Class<?> d = Class.forName("Q.D");
        Object dobj = d.getConstructor().newInstance();

        Object viaB = b.getMethod("m").invoke(dobj);
        check("D".equals(viaB),
                "((B) d).m() selects D.m (overrides B.m and A.m), got " + viaB);
        java.lang.reflect.Method cm = c.getDeclaredMethod("m");
        cm.setAccessible(true);
        Object viaC = cm.invoke(dobj);
        check("C".equals(viaC),
                "((C) d).m() selects C.m (D.m does not override C.m), got " + viaC);

        java.lang.reflect.Method am = a.getDeclaredMethod("m");
        am.setAccessible(true);
        Object viaA = am.invoke(dobj);
        check("D".equals(viaA),
                "((A) d).m() selects D.m (transitive override of A.m), got " + viaA);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
