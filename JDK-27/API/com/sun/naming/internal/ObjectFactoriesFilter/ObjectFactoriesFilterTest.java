/*
 * @test
 * @summary com.sun.naming.internal.ObjectFactoriesFilter conformance: internal class reflection.
 * @modules java.naming/com.sun.naming.internal:+open
 * @run main ObjectFactoriesFilterTest
 */
public class ObjectFactoriesFilterTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("com.sun.naming.internal.ObjectFactoriesFilter", false, ObjectFactoriesFilterTest.class.getClassLoader());
        check(c != null, "loads");
        check(c.getName().equals("com.sun.naming.internal.ObjectFactoriesFilter"), "name");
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
            check(String.join(";", n).equals(""), "interfaces");
        }
        {
            java.util.TreeSet<String> s = new java.util.TreeSet<>();
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                int mod = m.getModifiers();
                if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isProtected(mod)) s.add(m.getName());
            }
                        String got = String.join(";", s);
            // 27 GA: 3 methods; 27.0.1 adds checkURLContextFactory/ldapFactoryFilter/ldapFollowsURL.
            check(got.equals("checkGlobalFilter;checkLdapFilter;checkRmiFilter")
                  || got.equals("checkGlobalFilter;checkLdapFilter;checkRmiFilter;checkURLContextFactory;ldapFactoryFilter;ldapFollowsURL"),
                  "methods: " + got);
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
