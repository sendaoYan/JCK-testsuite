/*
 * @test
 * @summary JLS 8.3.3: a reference by simple name to a class variable from a
 *          static initializer at a point to the left of its declarator (not on
 *          the left hand side of an assignment) is a compile-time error.
 * @compile/fail/ref=StaticForwardReferenceInStaticInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticForwardReferenceInStaticInitializer.java
 */
class StaticForwardReferenceInStaticInitializer {
    static {
        i = j + 2;   // error: illegal forward reference to j
    }
    static int i, j;
}
