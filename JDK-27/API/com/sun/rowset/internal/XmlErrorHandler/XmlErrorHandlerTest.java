/*
 * @test
 * @summary com.sun.rowset.internal.XmlErrorHandler conformance: internal class reflection.
 * @modules java.sql.rowset/com.sun.rowset.internal:+open
 * @run main XmlErrorHandlerTest
 */
public class XmlErrorHandlerTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("com.sun.rowset.internal.XmlErrorHandler", false, XmlErrorHandlerTest.class.getClassLoader());
        check(c != null, "loads");
        check(c.getName().equals("com.sun.rowset.internal.XmlErrorHandler"), "name");
        check(c.isInterface() == false, "isInterface");
        check(c.isEnum() == false, "isEnum");
        check(c.isAnnotation() == false, "isAnnotation");
        check(java.lang.reflect.Modifier.isAbstract(c.getModifiers()) == false, "abstract");
        check(java.lang.reflect.Modifier.isFinal(c.getModifiers()) == false, "final");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("org.xml.sax.helpers.DefaultHandler"), "superclass");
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
            // 27 GA also declares fatalError.
            check(got.equals("error;warning") || got.equals("error;fatalError;warning"), "methods: " + got);
        }
        {
            java.util.TreeSet<String> s = new java.util.TreeSet<>();
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                int mod = f.getModifiers();
                if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isProtected(mod)) s.add(f.getName());
            }
                        String got = String.join(";", s);
            // 27 GA also declares errorCounter.
            check(got.isEmpty() || got.equals("errorCounter"), "fields: " + got);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
