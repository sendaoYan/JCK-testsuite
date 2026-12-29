/*
 * @test
 * @summary jdk.nashorn.internal.parser.DateParser conformance: hierarchy and declared members via reflection.
 * @run main DateParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DateParserTest {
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
        Class<?> c = load("jdk.nashorn.internal.parser.DateParser");
        check(c.getName().equals("jdk.nashorn.internal.parser.DateParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addName"), "declares addName");
        check(ms.contains("checkEcmaField"), "declares checkEcmaField");
        check(ms.contains("checkLegacyField"), "declares checkLegacyField");
        check(ms.contains("endOfTime"), "declares endOfTime");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getDateFields"), "declares getDateFields");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("isAsciiDigit"), "declares isAsciiDigit");
        check(ms.contains("isAsciiLetter"), "declares isAsciiLetter");
        check(ms.contains("isDay"), "declares isDay");
        check(ms.contains("isHour"), "declares isHour");
        check(ms.contains("isMillisecond"), "declares isMillisecond");
        check(ms.contains("isMinuteOrSecond"), "declares isMinuteOrSecond");
        check(ms.contains("isMonth"), "declares isMonth");
        check(ms.contains("isSet"), "declares isSet");
        check(ms.contains("next"), "declares next");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseEcmaDate"), "declares parseEcmaDate");
        check(ms.contains("parseLegacyDate"), "declares parseLegacyDate");
        check(ms.contains("patchResult"), "declares patchResult");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("readName"), "declares readName");
        check(ms.contains("readNumber"), "declares readNumber");
        check(ms.contains("readTimeZoneOffset"), "declares readTimeZoneOffset");
        check(ms.contains("set"), "declares set");
        check(ms.contains("setAmPm"), "declares setAmPm");
        check(ms.contains("setDateField"), "declares setDateField");
        check(ms.contains("setMonth"), "declares setMonth");
        check(ms.contains("setTimeField"), "declares setTimeField");
        check(ms.contains("setTimezone"), "declares setTimezone");
        check(ms.contains("skipDelimiter"), "declares skipDelimiter");
        check(ms.contains("skipEcmaDelimiter"), "declares skipEcmaDelimiter");
        check(ms.contains("skipNumberDelimiter"), "declares skipNumberDelimiter");
        check(ms.contains("skipParentheses"), "declares skipParentheses");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DAY"), "declares field DAY");
        check(fs.contains("HOUR"), "declares field HOUR");
        check(fs.contains("MILLISECOND"), "declares field MILLISECOND");
        check(fs.contains("MINUTE"), "declares field MINUTE");
        check(fs.contains("MONTH"), "declares field MONTH");
        check(fs.contains("SECOND"), "declares field SECOND");
        check(fs.contains("TIMEZONE"), "declares field TIMEZONE");
        check(fs.contains("YEAR"), "declares field YEAR");
        check(fs.contains("currentField"), "declares field currentField");
        check(fs.contains("fields"), "declares field fields");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("nameValue"), "declares field nameValue");
        check(fs.contains("namedMonth"), "declares field namedMonth");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("numValue"), "declares field numValue");
        check(fs.contains("pos"), "declares field pos");
        check(fs.contains("string"), "declares field string");
        check(fs.contains("token"), "declares field token");
        check(fs.contains("tokenLength"), "declares field tokenLength");
        check(fs.contains("yearSign"), "declares field yearSign");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
