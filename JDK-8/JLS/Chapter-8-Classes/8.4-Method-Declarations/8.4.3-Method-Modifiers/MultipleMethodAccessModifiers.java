/*
 * @test
 * @summary javac behavior (derived from the access-modifier applicability in JLS 8.4.3,
 *          which does not state the mutual exclusion explicitly): a method declaration
 *          may not have more than one of the access modifiers public, protected, private.
 * @compile/fail/ref=MultipleMethodAccessModifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultipleMethodAccessModifiers.java
 */
class MultipleMethodAccessModifiers {
    public private void m() { }   // error: illegal combination of modifiers
}
