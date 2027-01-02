/*
 * @test
 * @summary javac behavior (derived from the access-modifier applicability in JLS 8.3.1,
 *          which does not state the mutual exclusion explicitly): a field declaration
 *          may not have more than one of the access modifiers public, protected, private.
 * @compile/fail/ref=MultipleFieldAccessModifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultipleFieldAccessModifiers.java
 */
class MultipleFieldAccessModifiers {
    public private int f;   // error: illegal combination of modifiers
}
