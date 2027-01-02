/*
 * @test
 * @summary JLS 15.9.1: a non-anonymous class instance creation must denote a
 *          non-abstract class; instantiating an interface with new (without a
 *          class body) is a compile-time error.
 * @compile/fail/ref=NewInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NewInterface.java
 */

class NewInterface {
    Object o = new Runnable();
}
