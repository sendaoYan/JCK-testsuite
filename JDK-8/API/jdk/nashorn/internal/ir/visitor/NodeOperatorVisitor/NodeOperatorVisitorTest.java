/*
 * @test
 * @summary jdk.nashorn.internal.ir.visitor.NodeOperatorVisitor conformance: hierarchy and declared members via reflection.
 * @run main NodeOperatorVisitorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NodeOperatorVisitorTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.visitor.NodeOperatorVisitor");
        check(c.getName().equals("jdk.nashorn.internal.ir.visitor.NodeOperatorVisitor"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.visitor.NodeVisitor"), "superclass jdk.nashorn.internal.ir.visitor.NodeVisitor");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("enterADD"), "declares enterADD");
        check(ms.contains("enterAND"), "declares enterAND");
        check(ms.contains("enterASSIGN"), "declares enterASSIGN");
        check(ms.contains("enterASSIGN_ADD"), "declares enterASSIGN_ADD");
        check(ms.contains("enterASSIGN_BIT_AND"), "declares enterASSIGN_BIT_AND");
        check(ms.contains("enterASSIGN_BIT_OR"), "declares enterASSIGN_BIT_OR");
        check(ms.contains("enterASSIGN_BIT_XOR"), "declares enterASSIGN_BIT_XOR");
        check(ms.contains("enterASSIGN_DIV"), "declares enterASSIGN_DIV");
        check(ms.contains("enterASSIGN_MOD"), "declares enterASSIGN_MOD");
        check(ms.contains("enterASSIGN_MUL"), "declares enterASSIGN_MUL");
        check(ms.contains("enterASSIGN_SAR"), "declares enterASSIGN_SAR");
        check(ms.contains("enterASSIGN_SHL"), "declares enterASSIGN_SHL");
        check(ms.contains("enterASSIGN_SHR"), "declares enterASSIGN_SHR");
        check(ms.contains("enterASSIGN_SUB"), "declares enterASSIGN_SUB");
        check(ms.contains("enterBIND"), "declares enterBIND");
        check(ms.contains("enterBIT_AND"), "declares enterBIT_AND");
        check(ms.contains("enterBIT_NOT"), "declares enterBIT_NOT");
        check(ms.contains("enterBIT_OR"), "declares enterBIT_OR");
        check(ms.contains("enterBIT_XOR"), "declares enterBIT_XOR");
        check(ms.contains("enterBinaryNode"), "declares enterBinaryNode");
        check(ms.contains("enterCOMMALEFT"), "declares enterCOMMALEFT");
        check(ms.contains("enterCOMMARIGHT"), "declares enterCOMMARIGHT");
        check(ms.contains("enterDECINC"), "declares enterDECINC");
        check(ms.contains("enterDELETE"), "declares enterDELETE");
        check(ms.contains("enterDIV"), "declares enterDIV");
        check(ms.contains("enterEQ"), "declares enterEQ");
        check(ms.contains("enterEQ_STRICT"), "declares enterEQ_STRICT");
        check(ms.contains("enterGE"), "declares enterGE");
        check(ms.contains("enterGT"), "declares enterGT");
        check(ms.contains("enterIN"), "declares enterIN");
        check(ms.contains("enterINSTANCEOF"), "declares enterINSTANCEOF");
        check(ms.contains("enterLE"), "declares enterLE");
        check(ms.contains("enterLT"), "declares enterLT");
        check(ms.contains("enterMOD"), "declares enterMOD");
        check(ms.contains("enterMUL"), "declares enterMUL");
        check(ms.contains("enterNE"), "declares enterNE");
        check(ms.contains("enterNEW"), "declares enterNEW");
        check(ms.contains("enterNE_STRICT"), "declares enterNE_STRICT");
        check(ms.contains("enterNOT"), "declares enterNOT");
        check(ms.contains("enterOR"), "declares enterOR");
        check(ms.contains("enterSAR"), "declares enterSAR");
        check(ms.contains("enterSHL"), "declares enterSHL");
        check(ms.contains("enterSHR"), "declares enterSHR");
        check(ms.contains("enterSUB"), "declares enterSUB");
        check(ms.contains("enterTYPEOF"), "declares enterTYPEOF");
        check(ms.contains("enterUnaryNode"), "declares enterUnaryNode");
        check(ms.contains("enterVOID"), "declares enterVOID");
        check(ms.contains("leaveADD"), "declares leaveADD");
        check(ms.contains("leaveAND"), "declares leaveAND");
        check(ms.contains("leaveASSIGN"), "declares leaveASSIGN");
        check(ms.contains("leaveASSIGN_ADD"), "declares leaveASSIGN_ADD");
        check(ms.contains("leaveASSIGN_BIT_AND"), "declares leaveASSIGN_BIT_AND");
        check(ms.contains("leaveASSIGN_BIT_OR"), "declares leaveASSIGN_BIT_OR");
        check(ms.contains("leaveASSIGN_BIT_XOR"), "declares leaveASSIGN_BIT_XOR");
        check(ms.contains("leaveASSIGN_DIV"), "declares leaveASSIGN_DIV");
        check(ms.contains("leaveASSIGN_MOD"), "declares leaveASSIGN_MOD");
        check(ms.contains("leaveASSIGN_MUL"), "declares leaveASSIGN_MUL");
        check(ms.contains("leaveASSIGN_SAR"), "declares leaveASSIGN_SAR");
        check(ms.contains("leaveASSIGN_SHL"), "declares leaveASSIGN_SHL");
        check(ms.contains("leaveASSIGN_SHR"), "declares leaveASSIGN_SHR");
        check(ms.contains("leaveASSIGN_SUB"), "declares leaveASSIGN_SUB");
        check(ms.contains("leaveBIND"), "declares leaveBIND");
        check(ms.contains("leaveBIT_AND"), "declares leaveBIT_AND");
        check(ms.contains("leaveBIT_NOT"), "declares leaveBIT_NOT");
        check(ms.contains("leaveBIT_OR"), "declares leaveBIT_OR");
        check(ms.contains("leaveBIT_XOR"), "declares leaveBIT_XOR");
        check(ms.contains("leaveBinaryNode"), "declares leaveBinaryNode");
        check(ms.contains("leaveCOMMALEFT"), "declares leaveCOMMALEFT");
        check(ms.contains("leaveCOMMARIGHT"), "declares leaveCOMMARIGHT");
        check(ms.contains("leaveDECINC"), "declares leaveDECINC");
        check(ms.contains("leaveDELETE"), "declares leaveDELETE");
        check(ms.contains("leaveDIV"), "declares leaveDIV");
        check(ms.contains("leaveEQ"), "declares leaveEQ");
        check(ms.contains("leaveEQ_STRICT"), "declares leaveEQ_STRICT");
        check(ms.contains("leaveGE"), "declares leaveGE");
        check(ms.contains("leaveGT"), "declares leaveGT");
        check(ms.contains("leaveIN"), "declares leaveIN");
        check(ms.contains("leaveINSTANCEOF"), "declares leaveINSTANCEOF");
        check(ms.contains("leaveLE"), "declares leaveLE");
        check(ms.contains("leaveLT"), "declares leaveLT");
        check(ms.contains("leaveMOD"), "declares leaveMOD");
        check(ms.contains("leaveMUL"), "declares leaveMUL");
        check(ms.contains("leaveNE"), "declares leaveNE");
        check(ms.contains("leaveNEW"), "declares leaveNEW");
        check(ms.contains("leaveNE_STRICT"), "declares leaveNE_STRICT");
        check(ms.contains("leaveNOT"), "declares leaveNOT");
        check(ms.contains("leaveOR"), "declares leaveOR");
        check(ms.contains("leaveSAR"), "declares leaveSAR");
        check(ms.contains("leaveSHL"), "declares leaveSHL");
        check(ms.contains("leaveSHR"), "declares leaveSHR");
        check(ms.contains("leaveSUB"), "declares leaveSUB");
        check(ms.contains("leaveTYPEOF"), "declares leaveTYPEOF");
        check(ms.contains("leaveUnaryNode"), "declares leaveUnaryNode");
        check(ms.contains("leaveVOID"), "declares leaveVOID");
        check(hasCtor(c, "jdk.nashorn.internal.ir.LexicalContext"), "declares ctor(jdk.nashorn.internal.ir.LexicalContext)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
