/*
 * @test
 * @summary JLS 15.9.5.1 (Java SE 8): the actual arguments of an anonymous
 *          class creation determine a constructor of the direct superclass;
 *          if the superclass has no applicable no-arg constructor, the
 *          anonymous class creation is a compile-time error.
 * @compile/fail/ref=AnonymousConstructorNoMatchingSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousConstructorNoMatchingSuper.java
 */

class S {
    S(int x) { }
}

class AnonymousConstructorNoMatchingSuper {
    Object o = new S() { };   // error: no S() constructor exists
}
