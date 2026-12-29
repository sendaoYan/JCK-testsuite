/*
 * @test
 * @summary jdk.nashorn.internal.ir.BinaryNode conformance: hierarchy and declared members via reflection.
 * @run main BinaryNodeTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class BinaryNodeTest {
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
        Class<?> c = load("jdk.nashorn.internal.ir.BinaryNode");
        check(c.getName().equals("jdk.nashorn.internal.ir.BinaryNode"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.ir.Expression"), "superclass jdk.nashorn.internal.ir.Expression");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.ir.Assignment"), "implements jdk.nashorn.internal.ir.Assignment");
        check(in.contains("jdk.nashorn.internal.ir.Optimistic"), "implements jdk.nashorn.internal.ir.Optimistic");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accept"), "declares accept");
        check(ms.contains("booleanToInt"), "declares booleanToInt");
        check(ms.contains("canBeOptimistic"), "declares canBeOptimistic");
        check(ms.contains("decideType"), "declares decideType");
        check(ms.contains("getAssignmentDest"), "declares getAssignmentDest");
        check(ms.contains("getAssignmentSource"), "declares getAssignmentSource");
        check(ms.contains("getMostOptimisticType"), "declares getMostOptimisticType");
        check(ms.contains("getMostPessimisticType"), "declares getMostPessimisticType");
        check(ms.contains("getProgramPoint"), "declares getProgramPoint");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getTypeUncached"), "declares getTypeUncached");
        check(ms.contains("getWidestOperandType"), "declares getWidestOperandType");
        check(ms.contains("getWidestOperationType"), "declares getWidestOperationType");
        check(ms.contains("isAlwaysFalse"), "declares isAlwaysFalse");
        check(ms.contains("isAlwaysTrue"), "declares isAlwaysTrue");
        check(ms.contains("isAssignment"), "declares isAssignment");
        check(ms.contains("isComparison"), "declares isComparison");
        check(ms.contains("isLocal"), "declares isLocal");
        check(ms.contains("isLogical"), "declares isLogical");
        check(ms.contains("isOptimisticUndecidedType"), "declares isOptimisticUndecidedType");
        check(ms.contains("isRelational"), "declares isRelational");
        check(ms.contains("isSelfModifying"), "declares isSelfModifying");
        check(ms.contains("isString"), "declares isString");
        check(ms.contains("lhs"), "declares lhs");
        check(ms.contains("rhs"), "declares rhs");
        check(ms.contains("setAssignmentDest"), "declares setAssignmentDest");
        check(ms.contains("setLHS"), "declares setLHS");
        check(ms.contains("setOperands"), "declares setOperands");
        check(ms.contains("setProgramPoint"), "declares setProgramPoint");
        check(ms.contains("setRHS"), "declares setRHS");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("undefinedToNumber"), "declares undefinedToNumber");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CAN_OVERFLOW"), "declares field CAN_OVERFLOW");
        check(fs.contains("OPTIMISTIC_UNDECIDED_TYPE"), "declares field OPTIMISTIC_UNDECIDED_TYPE");
        check(fs.contains("cachedType"), "declares field cachedType");
        check(fs.contains("lhs"), "declares field lhs");
        check(fs.contains("programPoint"), "declares field programPoint");
        check(fs.contains("rhs"), "declares field rhs");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("type"), "declares field type");
        check(hasCtor(c, "jdk.nashorn.internal.ir.BinaryNode", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.codegen.types.Type", "int"), "declares ctor(jdk.nashorn.internal.ir.BinaryNode,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.codegen.types.Type,int)");
        check(hasCtor(c, "long", "jdk.nashorn.internal.ir.Expression", "jdk.nashorn.internal.ir.Expression"), "declares ctor(long,jdk.nashorn.internal.ir.Expression,jdk.nashorn.internal.ir.Expression)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
