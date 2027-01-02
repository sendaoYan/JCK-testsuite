/*
 * @test
 * @summary JLS 15.9.3/15.9.5.1: the throws clause of the anonymous class's
 *          constructor includes the exceptions thrown by the superclass
 *          constructor chosen; if that checked exception is not caught or
 *          declared by the enclosing method, a compile-time error occurs.
 * @compile/fail/ref=AnonymousConstructorCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousConstructorCheckedException.java
 */

import java.io.IOException;

class F { F() throws IOException { } }

class AnonymousConstructorCheckedException {
    F f = new F() { };
    public static void main(String[] args) { }
}
