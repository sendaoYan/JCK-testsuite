/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8): it is a compile-time error if the keyword
 *          super occurs in the initializer of an interface field, unless the
 *          occurrence is within the body of an anonymous class.
 * @compile/fail/ref=InterfaceFieldInitializerSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldInitializerSuper.java
 */

interface InterfaceFieldInitializerSuper {
    int h = super.hashCode();   // error: cannot find symbol super
}
