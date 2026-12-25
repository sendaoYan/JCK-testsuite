/*
 * @test
 * @summary com.sun.rowset.internal.XmlErrorHandler conformance: internal class reflection.
 * @modules java.sql.rowset/com.sun.rowset.internal:+open
 * @run main XmlErrorHandlerTest
 */
public class XmlErrorHandlerTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static boolean subset(String actual, String expected) {
        java.util.Set<String> a = new java.util.HashSet<>();
        for (String s : actual.split(";")) if (!s.isEmpty()) a.add(s);
        for (String e : expected.split(";")) if (!e.isEmpty() && !a.contains(e)) return false;
        return true;
    }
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
            check(subset(String.join(";", s), "error;warning"), "methods");
        }
        {
            java.util.TreeSet<String> s = new java.util.TreeSet<>();
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                int mod = f.getModifiers();
                if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isProtected(mod)) s.add(f.getName());
            }
            check(subset(String.join(";", s), ""), "fields");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
