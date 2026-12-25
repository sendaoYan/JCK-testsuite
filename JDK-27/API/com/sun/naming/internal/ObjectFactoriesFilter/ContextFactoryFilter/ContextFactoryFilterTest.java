/*
 * @test
 * @summary com.sun.naming.internal.ObjectFactoriesFilter.ContextFactoryFilter conformance: internal class reflection.
 * @modules java.naming/com.sun.naming.internal:+open
 * @run main ContextFactoryFilterTest
 */
public class ContextFactoryFilterTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    public static void main(String[] args) throws Exception {
        Class<?> c;
        try {
            c = Class.forName("com.sun.naming.internal.ObjectFactoriesFilter$ContextFactoryFilter", false, ContextFactoryFilterTest.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            // nested filter added in 27.0.1; must exist on patch builds, absent only on 27 GA.
            check(Runtime.version().update() == 0,
                  "ContextFactoryFilter absent only on 27 GA (update=0), got " + Runtime.version());
            System.out.println("PASS (skipped: class absent in 27 GA)");
            return;
        }
        check(c != null, "loads");
        check(c.getName().equals("com.sun.naming.internal.ObjectFactoriesFilter$ContextFactoryFilter"), "name");
        check(c.isInterface() == false, "isInterface");
        check(c.isEnum() == false, "isEnum");
        check(c.isAnnotation() == false, "isAnnotation");
        check(java.lang.reflect.Modifier.isAbstract(c.getModifiers()) == false, "abstract");
        check(java.lang.reflect.Modifier.isFinal(c.getModifiers()) == true, "final");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass");
        {
            java.lang.Class<?>[] arr = c.getInterfaces();
            String[] n = new String[arr.length];
            for (int i = 0; i < arr.length; i++) n[i] = arr[i].getName();
            java.util.Arrays.sort(n);
            check(String.join(";", n).equals("java.util.function.Predicate"), "interfaces");
        }
        {
            java.util.TreeSet<String> s = new java.util.TreeSet<>();
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                int mod = m.getModifiers();
                if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isProtected(mod)) s.add(m.getName());
            }
            check(String.join(";", s).equals("checkURLContextFactory;negate;test"), "methods");
        }
        {
            java.util.TreeSet<String> s = new java.util.TreeSet<>();
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                int mod = f.getModifiers();
                if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isProtected(mod)) s.add(f.getName());
            }
            check(String.join(";", s).equals(""), "fields");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
