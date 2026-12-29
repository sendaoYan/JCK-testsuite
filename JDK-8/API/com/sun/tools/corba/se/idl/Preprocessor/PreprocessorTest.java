/*
 * @test
 * @summary com.sun.tools.corba.se.idl.Preprocessor conformance: hierarchy and declared members via reflection.
 * @run main PreprocessorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PreprocessorTest {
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
        Class<?> c = load("com.sun.tools.corba.se.idl.Preprocessor");
        check(c.getName().equals("com.sun.tools.corba.se.idl.Preprocessor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("andExpr"), "declares andExpr");
        check(ms.contains("booleanConstExpr"), "declares booleanConstExpr");
        check(ms.contains("clone"), "declares clone");
        check(ms.contains("closeScope"), "declares closeScope");
        check(ms.contains("constExpr"), "declares constExpr");
        check(ms.contains("currentToken"), "declares currentToken");
        check(ms.contains("define"), "declares define");
        check(ms.contains("definedExpr"), "declares definedExpr");
        check(ms.contains("elif"), "declares elif");
        check(ms.contains("embedded"), "declares embedded");
        check(ms.contains("equalityExpr"), "declares equalityExpr");
        check(ms.contains("expandMacro"), "declares expandMacro");
        check(ms.contains("getEntryForName"), "declares getEntryForName");
        check(ms.contains("getFilename"), "declares getFilename");
        check(ms.contains("getParmValues"), "declares getParmValues");
        check(ms.contains("getStringToEOL"), "declares getStringToEOL");
        check(ms.contains("getUntil"), "declares getUntil");
        check(ms.contains("idPragma"), "declares idPragma");
        check(ms.contains("ifClause"), "declares ifClause");
        check(ms.contains("ifDefine"), "declares ifDefine");
        check(ms.contains("ifdef"), "declares ifdef");
        check(ms.contains("inQuotes"), "declares inQuotes");
        check(ms.contains("include"), "declares include");
        check(ms.contains("include2"), "declares include2");
        check(ms.contains("include3"), "declares include3");
        check(ms.contains("include4"), "declares include4");
        check(ms.contains("init"), "declares init");
        check(ms.contains("issueTokenWarnings"), "declares issueTokenWarnings");
        check(ms.contains("localPragma"), "declares localPragma");
        check(ms.contains("localServantPragma"), "declares localServantPragma");
        check(ms.contains("macro"), "declares macro");
        check(ms.contains("macroParmValues"), "declares macroParmValues");
        check(ms.contains("macroParms"), "declares macroParms");
        check(ms.contains("macroParms2"), "declares macroParms2");
        check(ms.contains("match"), "declares match");
        check(ms.contains("miniMatch"), "declares miniMatch");
        check(ms.contains("nextToken"), "declares nextToken");
        check(ms.contains("notExpr"), "declares notExpr");
        check(ms.contains("openScope"), "declares openScope");
        check(ms.contains("orExpr"), "declares orExpr");
        check(ms.contains("otherPragmas"), "declares otherPragmas");
        check(ms.contains("parseException"), "declares parseException");
        check(ms.contains("pragma"), "declares pragma");
        check(ms.contains("prefixPragma"), "declares prefixPragma");
        check(ms.contains("primaryExpr"), "declares primaryExpr");
        check(ms.contains("process"), "declares process");
        check(ms.contains("registerPragma"), "declares registerPragma");
        check(ms.contains("removeDoublePound"), "declares removeDoublePound");
        check(ms.contains("replaceAll"), "declares replaceAll");
        check(ms.contains("scopedName"), "declares scopedName");
        check(ms.contains("skipToEOL"), "declares skipToEOL");
        check(ms.contains("skipToEndif"), "declares skipToEndif");
        check(ms.contains("skipToEndiforElse"), "declares skipToEndiforElse");
        check(ms.contains("skipUntil"), "declares skipUntil");
        check(ms.contains("tokenToString"), "declares tokenToString");
        check(ms.contains("undefine"), "declares undefine");
        check(ms.contains("versionPragma"), "declares versionPragma");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PragmaIDs"), "declares field PragmaIDs");
        check(fs.contains("alreadyProcessedABranch"), "declares field alreadyProcessedABranch");
        check(fs.contains("indent"), "declares field indent");
        check(fs.contains("lastWasMacroID"), "declares field lastWasMacroID");
        check(fs.contains("macros"), "declares field macros");
        check(fs.contains("parser"), "declares field parser");
        check(fs.contains("pragmaHandlers"), "declares field pragmaHandlers");
        check(fs.contains("scanner"), "declares field scanner");
        check(fs.contains("symbols"), "declares field symbols");
        check(fs.contains("token"), "declares field token");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
