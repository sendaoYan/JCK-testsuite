/*
 * @test
 * @summary JLS 8.3.3: a reference by simple name to an instance variable from an
 *          instance initializer at a point to the left of the variable's
 *          declarator is a compile-time error.
 * @compile/fail/ref=ForwardReferenceInInstanceInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForwardReferenceInInstanceInitializer.java
 */
class ForwardReferenceInInstanceInitializer {
    {
        int y = x + 1;   // error: illegal forward reference
    }
    int x;
}
