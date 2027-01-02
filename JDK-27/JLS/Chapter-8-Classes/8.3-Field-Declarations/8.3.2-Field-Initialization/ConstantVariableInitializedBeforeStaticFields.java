/*
 * @test
 * @summary JLS 8.3.2 / 12.4.2: static fields that are constant variables are
 *          initialized before other static fields, so a qualified forward
 *          reference to a constant variable observes its initialized value,
 *          never its default value (contrast ForwardReferenceViaQualifiedName
 *          where a non-constant field reads the default). Simple-name forward
 *          references are still a compile-time error under 8.3.3.
 * @run main ConstantVariableInitializedBeforeStaticFields
 */

class T {
    static int x = T.C;
    static int y;
    static { y = T.C; }
    int z = T.C;
    static final int C = 5;
}

interface I {
    int X = 5;
}

class U implements I {
    static int w = U.X;
}

public class ConstantVariableInitializedBeforeStaticFields {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        check(T.x == 5, "qualified forward reference to constant variable is 5, not 0");
        check(T.y == 5, "constant variable initialized before static initializer reads it");
        check(new T().z == 5, "instance initializer reads initialized constant variable");
        check(U.w == 5, "interface constant variable available before other static fields");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
