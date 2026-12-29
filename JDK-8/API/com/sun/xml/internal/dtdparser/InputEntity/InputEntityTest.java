/*
 * @test
 * @summary com.sun.xml.internal.dtdparser.InputEntity conformance: hierarchy and declared members via reflection.
 * @run main InputEntityTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class InputEntityTest {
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
        Class<?> c = load("com.sun.xml.internal.dtdparser.InputEntity");
        check(c.getName().equals("com.sun.xml.internal.dtdparser.InputEntity"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkRecursion"), "declares checkRecursion");
        check(ms.contains("checkSurrogatePair"), "declares checkSurrogatePair");
        check(ms.contains("close"), "declares close");
        check(ms.contains("fatal"), "declares fatal");
        check(ms.contains("fillbuf"), "declares fillbuf");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getEncoding"), "declares getEncoding");
        check(ms.contains("getInputEntity"), "declares getInputEntity");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNameChar"), "declares getNameChar");
        check(ms.contains("getPublicId"), "declares getPublicId");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("getTopEntity"), "declares getTopEntity");
        check(ms.contains("getc"), "declares getc");
        check(ms.contains("ignorableWhitespace"), "declares ignorableWhitespace");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isDocument"), "declares isDocument");
        check(ms.contains("isEOF"), "declares isEOF");
        check(ms.contains("isInternal"), "declares isInternal");
        check(ms.contains("isParameterEntity"), "declares isParameterEntity");
        check(ms.contains("maybeWhitespace"), "declares maybeWhitespace");
        check(ms.contains("parsedContent"), "declares parsedContent");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("peekc"), "declares peekc");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("rememberText"), "declares rememberText");
        check(ms.contains("startRemembering"), "declares startRemembering");
        check(ms.contains("ungetc"), "declares ungetc");
        check(ms.contains("unparsedContent"), "declares unparsedContent");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("BUFSIZ"), "declares field BUFSIZ");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("errHandler"), "declares field errHandler");
        check(fs.contains("finish"), "declares field finish");
        check(fs.contains("input"), "declares field input");
        check(fs.contains("isClosed"), "declares field isClosed");
        check(fs.contains("isPE"), "declares field isPE");
        check(fs.contains("lineNumber"), "declares field lineNumber");
        check(fs.contains("locale"), "declares field locale");
        check(fs.contains("maybeInCRLF"), "declares field maybeInCRLF");
        check(fs.contains("name"), "declares field name");
        check(fs.contains("newline"), "declares field newline");
        check(fs.contains("next"), "declares field next");
        check(fs.contains("reader"), "declares field reader");
        check(fs.contains("rememberedText"), "declares field rememberedText");
        check(fs.contains("returnedFirstHalf"), "declares field returnedFirstHalf");
        check(fs.contains("start"), "declares field start");
        check(fs.contains("startRemember"), "declares field startRemember");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
