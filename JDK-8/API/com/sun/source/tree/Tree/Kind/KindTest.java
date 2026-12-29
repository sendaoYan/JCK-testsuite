/*
 * @test
 * @summary com.sun.source.tree.Tree.Kind conformance: hierarchy and declared members via reflection.
 * @run main KindTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class KindTest {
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
        Class<?> c = load("com.sun.source.tree.Tree$Kind");
        check(c.getName().equals("com.sun.source.tree.Tree$Kind"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == true, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Enum"), "superclass java.lang.Enum");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asInterface"), "declares asInterface");
        check(ms.contains("valueOf"), "declares valueOf");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("AND"), "declares field AND");
        check(fs.contains("AND_ASSIGNMENT"), "declares field AND_ASSIGNMENT");
        check(fs.contains("ANNOTATED_TYPE"), "declares field ANNOTATED_TYPE");
        check(fs.contains("ANNOTATION"), "declares field ANNOTATION");
        check(fs.contains("ANNOTATION_TYPE"), "declares field ANNOTATION_TYPE");
        check(fs.contains("ARRAY_ACCESS"), "declares field ARRAY_ACCESS");
        check(fs.contains("ARRAY_TYPE"), "declares field ARRAY_TYPE");
        check(fs.contains("ASSERT"), "declares field ASSERT");
        check(fs.contains("ASSIGNMENT"), "declares field ASSIGNMENT");
        check(fs.contains("BITWISE_COMPLEMENT"), "declares field BITWISE_COMPLEMENT");
        check(fs.contains("BLOCK"), "declares field BLOCK");
        check(fs.contains("BOOLEAN_LITERAL"), "declares field BOOLEAN_LITERAL");
        check(fs.contains("BREAK"), "declares field BREAK");
        check(fs.contains("CASE"), "declares field CASE");
        check(fs.contains("CATCH"), "declares field CATCH");
        check(fs.contains("CHAR_LITERAL"), "declares field CHAR_LITERAL");
        check(fs.contains("CLASS"), "declares field CLASS");
        check(fs.contains("COMPILATION_UNIT"), "declares field COMPILATION_UNIT");
        check(fs.contains("CONDITIONAL_AND"), "declares field CONDITIONAL_AND");
        check(fs.contains("CONDITIONAL_EXPRESSION"), "declares field CONDITIONAL_EXPRESSION");
        check(fs.contains("CONDITIONAL_OR"), "declares field CONDITIONAL_OR");
        check(fs.contains("CONTINUE"), "declares field CONTINUE");
        check(fs.contains("DIVIDE"), "declares field DIVIDE");
        check(fs.contains("DIVIDE_ASSIGNMENT"), "declares field DIVIDE_ASSIGNMENT");
        check(fs.contains("DOUBLE_LITERAL"), "declares field DOUBLE_LITERAL");
        check(fs.contains("DO_WHILE_LOOP"), "declares field DO_WHILE_LOOP");
        check(fs.contains("EMPTY_STATEMENT"), "declares field EMPTY_STATEMENT");
        check(fs.contains("ENHANCED_FOR_LOOP"), "declares field ENHANCED_FOR_LOOP");
        check(fs.contains("ENUM"), "declares field ENUM");
        check(fs.contains("EQUAL_TO"), "declares field EQUAL_TO");
        check(fs.contains("ERRONEOUS"), "declares field ERRONEOUS");
        check(fs.contains("EXPRESSION_STATEMENT"), "declares field EXPRESSION_STATEMENT");
        check(fs.contains("EXTENDS_WILDCARD"), "declares field EXTENDS_WILDCARD");
        check(fs.contains("FLOAT_LITERAL"), "declares field FLOAT_LITERAL");
        check(fs.contains("FOR_LOOP"), "declares field FOR_LOOP");
        check(fs.contains("GREATER_THAN"), "declares field GREATER_THAN");
        check(fs.contains("GREATER_THAN_EQUAL"), "declares field GREATER_THAN_EQUAL");
        check(fs.contains("IDENTIFIER"), "declares field IDENTIFIER");
        check(fs.contains("IF"), "declares field IF");
        check(fs.contains("IMPORT"), "declares field IMPORT");
        check(fs.contains("INSTANCE_OF"), "declares field INSTANCE_OF");
        check(fs.contains("INTERFACE"), "declares field INTERFACE");
        check(fs.contains("INTERSECTION_TYPE"), "declares field INTERSECTION_TYPE");
        check(fs.contains("INT_LITERAL"), "declares field INT_LITERAL");
        check(fs.contains("LABELED_STATEMENT"), "declares field LABELED_STATEMENT");
        check(fs.contains("LAMBDA_EXPRESSION"), "declares field LAMBDA_EXPRESSION");
        check(fs.contains("LEFT_SHIFT"), "declares field LEFT_SHIFT");
        check(fs.contains("LEFT_SHIFT_ASSIGNMENT"), "declares field LEFT_SHIFT_ASSIGNMENT");
        check(fs.contains("LESS_THAN"), "declares field LESS_THAN");
        check(fs.contains("LESS_THAN_EQUAL"), "declares field LESS_THAN_EQUAL");
        check(fs.contains("LOGICAL_COMPLEMENT"), "declares field LOGICAL_COMPLEMENT");
        check(fs.contains("LONG_LITERAL"), "declares field LONG_LITERAL");
        check(fs.contains("MEMBER_REFERENCE"), "declares field MEMBER_REFERENCE");
        check(fs.contains("MEMBER_SELECT"), "declares field MEMBER_SELECT");
        check(fs.contains("METHOD"), "declares field METHOD");
        check(fs.contains("METHOD_INVOCATION"), "declares field METHOD_INVOCATION");
        check(fs.contains("MINUS"), "declares field MINUS");
        check(fs.contains("MINUS_ASSIGNMENT"), "declares field MINUS_ASSIGNMENT");
        check(fs.contains("MODIFIERS"), "declares field MODIFIERS");
        check(fs.contains("MULTIPLY"), "declares field MULTIPLY");
        check(fs.contains("MULTIPLY_ASSIGNMENT"), "declares field MULTIPLY_ASSIGNMENT");
        check(fs.contains("NEW_ARRAY"), "declares field NEW_ARRAY");
        check(fs.contains("NEW_CLASS"), "declares field NEW_CLASS");
        check(fs.contains("NOT_EQUAL_TO"), "declares field NOT_EQUAL_TO");
        check(fs.contains("NULL_LITERAL"), "declares field NULL_LITERAL");
        check(fs.contains("OR"), "declares field OR");
        check(fs.contains("OR_ASSIGNMENT"), "declares field OR_ASSIGNMENT");
        check(fs.contains("OTHER"), "declares field OTHER");
        check(fs.contains("PARAMETERIZED_TYPE"), "declares field PARAMETERIZED_TYPE");
        check(fs.contains("PARENTHESIZED"), "declares field PARENTHESIZED");
        check(fs.contains("PLUS"), "declares field PLUS");
        check(fs.contains("PLUS_ASSIGNMENT"), "declares field PLUS_ASSIGNMENT");
        check(fs.contains("POSTFIX_DECREMENT"), "declares field POSTFIX_DECREMENT");
        check(fs.contains("POSTFIX_INCREMENT"), "declares field POSTFIX_INCREMENT");
        check(fs.contains("PREFIX_DECREMENT"), "declares field PREFIX_DECREMENT");
        check(fs.contains("PREFIX_INCREMENT"), "declares field PREFIX_INCREMENT");
        check(fs.contains("PRIMITIVE_TYPE"), "declares field PRIMITIVE_TYPE");
        check(fs.contains("REMAINDER"), "declares field REMAINDER");
        check(fs.contains("REMAINDER_ASSIGNMENT"), "declares field REMAINDER_ASSIGNMENT");
        check(fs.contains("RETURN"), "declares field RETURN");
        check(fs.contains("RIGHT_SHIFT"), "declares field RIGHT_SHIFT");
        check(fs.contains("RIGHT_SHIFT_ASSIGNMENT"), "declares field RIGHT_SHIFT_ASSIGNMENT");
        check(fs.contains("STRING_LITERAL"), "declares field STRING_LITERAL");
        check(fs.contains("SUPER_WILDCARD"), "declares field SUPER_WILDCARD");
        check(fs.contains("SWITCH"), "declares field SWITCH");
        check(fs.contains("SYNCHRONIZED"), "declares field SYNCHRONIZED");
        check(fs.contains("THROW"), "declares field THROW");
        check(fs.contains("TRY"), "declares field TRY");
        check(fs.contains("TYPE_ANNOTATION"), "declares field TYPE_ANNOTATION");
        check(fs.contains("TYPE_CAST"), "declares field TYPE_CAST");
        check(fs.contains("TYPE_PARAMETER"), "declares field TYPE_PARAMETER");
        check(fs.contains("UNARY_MINUS"), "declares field UNARY_MINUS");
        check(fs.contains("UNARY_PLUS"), "declares field UNARY_PLUS");
        check(fs.contains("UNBOUNDED_WILDCARD"), "declares field UNBOUNDED_WILDCARD");
        check(fs.contains("UNION_TYPE"), "declares field UNION_TYPE");
        check(fs.contains("UNSIGNED_RIGHT_SHIFT"), "declares field UNSIGNED_RIGHT_SHIFT");
        check(fs.contains("UNSIGNED_RIGHT_SHIFT_ASSIGNMENT"), "declares field UNSIGNED_RIGHT_SHIFT_ASSIGNMENT");
        check(fs.contains("VARIABLE"), "declares field VARIABLE");
        check(fs.contains("WHILE_LOOP"), "declares field WHILE_LOOP");
        check(fs.contains("XOR"), "declares field XOR");
        check(fs.contains("XOR_ASSIGNMENT"), "declares field XOR_ASSIGNMENT");
        check(fs.contains("associatedInterface"), "declares field associatedInterface");
        check(hasCtor(c, "java.lang.String", "int", "java.lang.Class"), "declares ctor(java.lang.String,int,java.lang.Class)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
