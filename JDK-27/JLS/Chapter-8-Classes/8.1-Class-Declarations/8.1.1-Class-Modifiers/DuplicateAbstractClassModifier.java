/*
 * @test
 * @summary JLS 8.1.1: it is a compile-time error if the same keyword appears
 *          more than once as a modifier for a class declaration.
 * @compile/fail/ref=DuplicateAbstractClassModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateAbstractClassModifier.java
 */
abstract abstract class DuplicateAbstractClassModifier {}   // error: repeated modifier
