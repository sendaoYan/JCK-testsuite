/*
 * @test
 * @summary JLS 8.8.3: it is a compile-time error if a constructor declaration
 *          has more than one of the access modifiers public, protected, and
 *          private.
 * @compile/fail/ref=ConstructorMultipleAccessModifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorMultipleAccessModifiers.java
 */
class ConstructorMultipleAccessModifiers {
    public private ConstructorMultipleAccessModifiers() {}   // error: illegal combination of modifiers
}
