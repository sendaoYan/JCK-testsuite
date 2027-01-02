/*
 * @test
 * @summary JLS 8.8.9 (Java SE 8): it is a compile-time error if a default
 *          constructor is implicitly declared but the superclass has no
 *          accessible constructor that takes no arguments.
 * @compile/fail/ref=DefaultConstructorSuperclassNoNoArgConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultConstructorSuperclassNoNoArgConstructor.java
 */

class BaseNoNoArg {
    BaseNoNoArg(int x) {}   // no no-arg constructor
}

class DefaultConstructorSuperclassNoNoArgConstructor extends BaseNoNoArg {
    // error: implicit super() cannot apply constructor BaseNoNoArg(int)
}
