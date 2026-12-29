/*
 * @test
 * @summary com.sun.xml.internal.rngom.parse.compact.JavaCharStream conformance: hierarchy and declared members via reflection.
 * @run main JavaCharStreamTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JavaCharStreamTest {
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
        Class<?> c = load("com.sun.xml.internal.rngom.parse.compact.JavaCharStream");
        check(c.getName().equals("com.sun.xml.internal.rngom.parse.compact.JavaCharStream"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("AdjustBuffSize"), "declares AdjustBuffSize");
        check(ms.contains("BeginToken"), "declares BeginToken");
        check(ms.contains("Done"), "declares Done");
        check(ms.contains("ExpandBuff"), "declares ExpandBuff");
        check(ms.contains("FillBuff"), "declares FillBuff");
        check(ms.contains("GetImage"), "declares GetImage");
        check(ms.contains("GetSuffix"), "declares GetSuffix");
        check(ms.contains("ReInit"), "declares ReInit");
        check(ms.contains("ReadByte"), "declares ReadByte");
        check(ms.contains("UpdateLineColumn"), "declares UpdateLineColumn");
        check(ms.contains("adjustBeginLineColumn"), "declares adjustBeginLineColumn");
        check(ms.contains("backup"), "declares backup");
        check(ms.contains("getBeginColumn"), "declares getBeginColumn");
        check(ms.contains("getBeginLine"), "declares getBeginLine");
        check(ms.contains("getColumn"), "declares getColumn");
        check(ms.contains("getEndColumn"), "declares getEndColumn");
        check(ms.contains("getEndLine"), "declares getEndLine");
        check(ms.contains("getLine"), "declares getLine");
        check(ms.contains("getTabSize"), "declares getTabSize");
        check(ms.contains("hexval"), "declares hexval");
        check(ms.contains("readChar"), "declares readChar");
        check(ms.contains("setTabSize"), "declares setTabSize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("available"), "declares field available");
        check(fs.contains("bufcolumn"), "declares field bufcolumn");
        check(fs.contains("buffer"), "declares field buffer");
        check(fs.contains("bufline"), "declares field bufline");
        check(fs.contains("bufpos"), "declares field bufpos");
        check(fs.contains("bufsize"), "declares field bufsize");
        check(fs.contains("column"), "declares field column");
        check(fs.contains("inBuf"), "declares field inBuf");
        check(fs.contains("inputStream"), "declares field inputStream");
        check(fs.contains("line"), "declares field line");
        check(fs.contains("maxNextCharInd"), "declares field maxNextCharInd");
        check(fs.contains("nextCharBuf"), "declares field nextCharBuf");
        check(fs.contains("nextCharInd"), "declares field nextCharInd");
        check(fs.contains("prevCharIsCR"), "declares field prevCharIsCR");
        check(fs.contains("prevCharIsLF"), "declares field prevCharIsLF");
        check(fs.contains("staticFlag"), "declares field staticFlag");
        check(fs.contains("tabSize"), "declares field tabSize");
        check(fs.contains("tokenBegin"), "declares field tokenBegin");
        check(hasCtor(c, "java.io.InputStream"), "declares ctor(java.io.InputStream)");
        check(hasCtor(c, "java.io.InputStream", "int", "int"), "declares ctor(java.io.InputStream,int,int)");
        check(hasCtor(c, "java.io.InputStream", "int", "int", "int"), "declares ctor(java.io.InputStream,int,int,int)");
        check(hasCtor(c, "java.io.InputStream", "java.lang.String"), "declares ctor(java.io.InputStream,java.lang.String)");
        check(hasCtor(c, "java.io.InputStream", "java.lang.String", "int", "int"), "declares ctor(java.io.InputStream,java.lang.String,int,int)");
        check(hasCtor(c, "java.io.InputStream", "java.lang.String", "int", "int", "int"), "declares ctor(java.io.InputStream,java.lang.String,int,int,int)");
        check(hasCtor(c, "java.io.Reader"), "declares ctor(java.io.Reader)");
        check(hasCtor(c, "java.io.Reader", "int", "int"), "declares ctor(java.io.Reader,int,int)");
        check(hasCtor(c, "java.io.Reader", "int", "int", "int"), "declares ctor(java.io.Reader,int,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
