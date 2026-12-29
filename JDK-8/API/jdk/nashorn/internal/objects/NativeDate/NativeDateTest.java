/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeDate conformance: hierarchy and declared members via reflection.
 * @run main NativeDateTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeDateTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeDate");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeDate"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("UTC"), "declares UTC");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("convertArgs"), "declares convertArgs");
        check(ms.contains("convertCtorArgs"), "declares convertCtorArgs");
        check(ms.contains("day"), "declares day");
        check(ms.contains("dayFromMonth"), "declares dayFromMonth");
        check(ms.contains("dayFromTime"), "declares dayFromTime");
        check(ms.contains("dayFromYear"), "declares dayFromYear");
        check(ms.contains("dayWithinYear"), "declares dayWithinYear");
        check(ms.contains("daysInYear"), "declares daysInYear");
        check(ms.contains("ensureNativeDate"), "declares ensureNativeDate");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getDate"), "declares getDate");
        check(ms.contains("getDay"), "declares getDay");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getField"), "declares getField");
        check(ms.contains("getFullYear"), "declares getFullYear");
        check(ms.contains("getHours"), "declares getHours");
        check(ms.contains("getLocalTime"), "declares getLocalTime");
        check(ms.contains("getMilliseconds"), "declares getMilliseconds");
        check(ms.contains("getMinutes"), "declares getMinutes");
        check(ms.contains("getMonth"), "declares getMonth");
        check(ms.contains("getNativeDate"), "declares getNativeDate");
        check(ms.contains("getSeconds"), "declares getSeconds");
        check(ms.contains("getTO_ISO_STRING"), "declares getTO_ISO_STRING");
        check(ms.contains("getTime"), "declares getTime");
        check(ms.contains("getTimeZone"), "declares getTimeZone");
        check(ms.contains("getTimezoneOffset"), "declares getTimezoneOffset");
        check(ms.contains("getUTCDate"), "declares getUTCDate");
        check(ms.contains("getUTCDay"), "declares getUTCDay");
        check(ms.contains("getUTCField"), "declares getUTCField");
        check(ms.contains("getUTCFullYear"), "declares getUTCFullYear");
        check(ms.contains("getUTCHours"), "declares getUTCHours");
        check(ms.contains("getUTCMilliseconds"), "declares getUTCMilliseconds");
        check(ms.contains("getUTCMinutes"), "declares getUTCMinutes");
        check(ms.contains("getUTCMonth"), "declares getUTCMonth");
        check(ms.contains("getUTCSeconds"), "declares getUTCSeconds");
        check(ms.contains("getYear"), "declares getYear");
        check(ms.contains("hourFromTime"), "declares hourFromTime");
        check(ms.contains("isLeapYear"), "declares isLeapYear");
        check(ms.contains("isValidDate"), "declares isValidDate");
        check(ms.contains("localTime"), "declares localTime");
        check(ms.contains("makeDate"), "declares makeDate");
        check(ms.contains("makeDay"), "declares makeDay");
        check(ms.contains("makeTime"), "declares makeTime");
        check(ms.contains("minFromTime"), "declares minFromTime");
        check(ms.contains("monthFromTime"), "declares monthFromTime");
        check(ms.contains("msFromTime"), "declares msFromTime");
        check(ms.contains("now"), "declares now");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseDateString"), "declares parseDateString");
        check(ms.contains("safeToString"), "declares safeToString");
        check(ms.contains("secFromTime"), "declares secFromTime");
        check(ms.contains("setDate"), "declares setDate");
        check(ms.contains("setFields"), "declares setFields");
        check(ms.contains("setFullYear"), "declares setFullYear");
        check(ms.contains("setHours"), "declares setHours");
        check(ms.contains("setMilliseconds"), "declares setMilliseconds");
        check(ms.contains("setMinutes"), "declares setMinutes");
        check(ms.contains("setMonth"), "declares setMonth");
        check(ms.contains("setSeconds"), "declares setSeconds");
        check(ms.contains("setTime"), "declares setTime");
        check(ms.contains("setUTCDate"), "declares setUTCDate");
        check(ms.contains("setUTCFullYear"), "declares setUTCFullYear");
        check(ms.contains("setUTCHours"), "declares setUTCHours");
        check(ms.contains("setUTCMilliseconds"), "declares setUTCMilliseconds");
        check(ms.contains("setUTCMinutes"), "declares setUTCMinutes");
        check(ms.contains("setUTCMonth"), "declares setUTCMonth");
        check(ms.contains("setUTCSeconds"), "declares setUTCSeconds");
        check(ms.contains("setYear"), "declares setYear");
        check(ms.contains("timeClip"), "declares timeClip");
        check(ms.contains("timeFromYear"), "declares timeFromYear");
        check(ms.contains("timeWithinDay"), "declares timeWithinDay");
        check(ms.contains("toDateString"), "declares toDateString");
        check(ms.contains("toGMTString"), "declares toGMTString");
        check(ms.contains("toGMTStringImpl"), "declares toGMTStringImpl");
        check(ms.contains("toISOString"), "declares toISOString");
        check(ms.contains("toISOStringImpl"), "declares toISOStringImpl");
        check(ms.contains("toJSON"), "declares toJSON");
        check(ms.contains("toLocaleDateString"), "declares toLocaleDateString");
        check(ms.contains("toLocaleString"), "declares toLocaleString");
        check(ms.contains("toLocaleTimeString"), "declares toLocaleTimeString");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("toStringImpl"), "declares toStringImpl");
        check(ms.contains("toTimeString"), "declares toTimeString");
        check(ms.contains("toUTCString"), "declares toUTCString");
        check(ms.contains("utc"), "declares utc");
        check(ms.contains("valueFromTime"), "declares valueFromTime");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("weekDay"), "declares weekDay");
        check(ms.contains("yearFromTime"), "declares yearFromTime");
        check(ms.contains("zeroPad"), "declares zeroPad");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("DAY"), "declares field DAY");
        check(fs.contains("FORMAT_DATE"), "declares field FORMAT_DATE");
        check(fs.contains("FORMAT_DATE_TIME"), "declares field FORMAT_DATE_TIME");
        check(fs.contains("FORMAT_LOCAL_DATE"), "declares field FORMAT_LOCAL_DATE");
        check(fs.contains("FORMAT_LOCAL_DATE_TIME"), "declares field FORMAT_LOCAL_DATE_TIME");
        check(fs.contains("FORMAT_LOCAL_TIME"), "declares field FORMAT_LOCAL_TIME");
        check(fs.contains("FORMAT_TIME"), "declares field FORMAT_TIME");
        check(fs.contains("HOUR"), "declares field HOUR");
        check(fs.contains("INVALID_DATE"), "declares field INVALID_DATE");
        check(fs.contains("MILLISECOND"), "declares field MILLISECOND");
        check(fs.contains("MINUTE"), "declares field MINUTE");
        check(fs.contains("MONTH"), "declares field MONTH");
        check(fs.contains("SECOND"), "declares field SECOND");
        check(fs.contains("TO_ISO_STRING"), "declares field TO_ISO_STRING");
        check(fs.contains("YEAR"), "declares field YEAR");
        check(fs.contains("firstDayInMonth"), "declares field firstDayInMonth");
        check(fs.contains("hoursPerDay"), "declares field hoursPerDay");
        check(fs.contains("minutesPerHour"), "declares field minutesPerHour");
        check(fs.contains("months"), "declares field months");
        check(fs.contains("msPerDay"), "declares field msPerDay");
        check(fs.contains("msPerHour"), "declares field msPerHour");
        check(fs.contains("msPerMinute"), "declares field msPerMinute");
        check(fs.contains("msPerSecond"), "declares field msPerSecond");
        check(fs.contains("secondsPerMinute"), "declares field secondsPerMinute");
        check(fs.contains("time"), "declares field time");
        check(fs.contains("timezone"), "declares field timezone");
        check(fs.contains("weekDays"), "declares field weekDays");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "double"), "declares ctor(double)");
        check(hasCtor(c, "double", "jdk.nashorn.internal.objects.Global"), "declares ctor(double,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "double", "jdk.nashorn.internal.runtime.ScriptObject"), "declares ctor(double,jdk.nashorn.internal.runtime.ScriptObject)");
        check(hasCtor(c, "double", "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(double,jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.runtime.PropertyMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
