/*
 * @test
 * @summary jdk.nashorn.internal.parser.JSONParser conformance: hierarchy and declared members via reflection.
 * @run main JSONParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JSONParserTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("jdk.nashorn.internal.parser.JSONParser");
        check(c.getName().equals("jdk.nashorn.internal.parser.JSONParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addArrayElement"), "declares addArrayElement");
        check(ms.contains("addObjectProperty"), "declares addObjectProperty");
        check(ms.contains("createObject"), "declares createObject");
        check(ms.contains("error"), "declares error");
        check(ms.contains("expectColon"), "declares expectColon");
        check(ms.contains("expectedError"), "declares expectedError");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("isDigit"), "declares isDigit");
        check(ms.contains("next"), "declares next");
        check(ms.contains("numberError"), "declares numberError");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseArray"), "declares parseArray");
        check(ms.contains("parseEscapeSequence"), "declares parseEscapeSequence");
        check(ms.contains("parseHexDigit"), "declares parseHexDigit");
        check(ms.contains("parseKeyword"), "declares parseKeyword");
        check(ms.contains("parseLiteral"), "declares parseLiteral");
        check(ms.contains("parseNumber"), "declares parseNumber");
        check(ms.contains("parseObject"), "declares parseObject");
        check(ms.contains("parseString"), "declares parseString");
        check(ms.contains("parseUnicodeEscape"), "declares parseUnicodeEscape");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("quote"), "declares quote");
        check(ms.contains("skipDigits"), "declares skipDigits");
        check(ms.contains("skipWhiteSpace"), "declares skipWhiteSpace");
        check(ms.contains("syntaxError"), "declares syntaxError");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EOF"), "declares field EOF");
        check(fs.contains("FALSE"), "declares field FALSE");
        check(fs.contains("NULL"), "declares field NULL");
        check(fs.contains("STATE_COMMA_PARSED"), "declares field STATE_COMMA_PARSED");
        check(fs.contains("STATE_ELEMENT_PARSED"), "declares field STATE_ELEMENT_PARSED");
        check(fs.contains("STATE_EMPTY"), "declares field STATE_EMPTY");
        check(fs.contains("TRUE"), "declares field TRUE");
        check(fs.contains("dualFields"), "declares field dualFields");
        check(fs.contains("global"), "declares field global");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("source"), "declares field source");
        check(hasCtor(c, "java.lang.String", "jdk.nashorn.internal.objects.Global", "boolean"), "declares ctor(java.lang.String,jdk.nashorn.internal.objects.Global,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
