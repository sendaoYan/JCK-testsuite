/*
 * @test
 * @summary JLS 8.4.3.1 (Example 8.4.3.1-2): an invocation of an abstract method
 *          via super is a compile-time error, because super.toString() refers to
 *          the abstract method toString declared in class Point.
 * @compile/fail/ref=AbstractMethodSuperInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractMethodSuperInvocation.java
 */
abstract class AbstractMethodSuperInvocationPoint {
    int x, y;
    public abstract String toString();
}

class AbstractMethodSuperInvocation extends AbstractMethodSuperInvocationPoint {
    int color;
    public String toString() {
        return super.toString() + ": color " + color;   // error: abstract method cannot be accessed directly
    }
}
