/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): if S is a class type and T is an array type,
 *          then S must be the class Object, or a compile-time error occurs.
 * @compile/fail/ref=ClassToArrayCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassToArrayCastNegative.java
 */

class ClassToArrayCastNegative {
    void m(String s) {
        String[] a = (String[]) s;              // S = String, T = String[]
        int[] b = (int[]) new StringBuilder();  // S = StringBuilder, T = int[]
    }
}
