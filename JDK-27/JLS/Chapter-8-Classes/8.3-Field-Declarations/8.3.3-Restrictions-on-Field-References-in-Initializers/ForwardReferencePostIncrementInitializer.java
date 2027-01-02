/*
 * @test
 * @summary JLS 8.3.3: an increment expression reading a field before its
 *          declarator in an instance variable initializer is a compile-time
 *          error (illegal forward reference).
 * @compile/fail/ref=ForwardReferencePostIncrementInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForwardReferencePostIncrementInitializer.java
 */
class ForwardReferencePostIncrementInitializer {
    int h = j++;   // error: illegal forward reference to j
    int j;
}
