/*
 * @test
 * @summary JLS 8.8.9 (Java SE 8): it is a compile-time error if a default
 *          constructor is implicitly declared but the superclass's no-arg
 *          constructor is not accessible.
 * @compile/fail/ref=DefaultConstructorSuperclassPrivateConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultConstructorSuperclassPrivateConstructor.java
 */

class DcBase {
    private DcBase() {}   // no accessible no-arg constructor
}

class DefaultConstructorSuperclassPrivateConstructor extends DcBase {
    // error: DcBase() has private access in DcBase
}
