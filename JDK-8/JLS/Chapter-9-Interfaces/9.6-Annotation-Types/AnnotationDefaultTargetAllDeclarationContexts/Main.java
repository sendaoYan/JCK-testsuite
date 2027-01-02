/*
 * @test
 * @summary JLS 9.6.4.1 (Java SE 8): an annotation type without Target is
 *          applicable in all eight declaration contexts: package, class,
 *          interface, enum, annotation type, method, constructor, field,
 *          formal parameter, and local variable declarations.
 * @compile A.java package-info.java Main.java
 * @run main pkg.Main
 */

package pkg;

@A class C {}
@A interface I {}
@A enum E { X }
@A @interface Ann {}
@A class D {
    @A int f;
    @A D() {}
    @A void m(@A int p) {
        @A int local = 0;
    }
}

public class Main {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        check(Main.class.getPackage().getAnnotation(A.class) != null, "package declaration");
        check(C.class.isAnnotationPresent(A.class), "class declaration");
        check(I.class.isAnnotationPresent(A.class), "interface declaration");
        check(E.class.isAnnotationPresent(A.class), "enum declaration");
        check(Ann.class.isAnnotationPresent(A.class), "annotation type declaration");
        check(D.class.isAnnotationPresent(A.class), "class declaration with members");
        check(D.class.getDeclaredField("f").isAnnotationPresent(A.class), "field declaration");
        check(D.class.getDeclaredConstructor().isAnnotationPresent(A.class), "constructor declaration");
        check(D.class.getDeclaredMethod("m", int.class).isAnnotationPresent(A.class), "method declaration");
        check(D.class.getDeclaredMethod("m", int.class).getParameterAnnotations()[0][0].annotationType() == A.class,
              "formal parameter declaration");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
