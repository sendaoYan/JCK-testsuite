/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): an anonymous class creation "must denote
 *          a class that is accessible, non-final, and not an enum type"; an
 *          enum type cannot be instantiated or extended by an anonymous
 *          class.
 * @compile/fail/ref=AnonymousEnumClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousEnumClass.java
 */

enum AnonymousEnumBase {
    X { void m() { } };
    void m() { }
}

class AnonymousEnumClass {
    Object o = new AnonymousEnumBase() { };   // error: enum types cannot be instantiated
}
