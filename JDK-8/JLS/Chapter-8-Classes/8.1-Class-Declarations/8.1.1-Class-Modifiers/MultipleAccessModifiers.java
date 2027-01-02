/*
 * @test
 * @summary javac behavior (derived from the access-modifier applicability in JLS 8.1.1,
 *          which does not state the mutual exclusion explicitly): a class declaration
 *          may not have more than one of the access modifiers public, protected, private.
 * @compile/fail/ref=MultipleAccessModifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultipleAccessModifiers.java
 */
class MultipleAccessModifiers {
    public private class Inner { }   // error: illegal combination of modifiers
}
