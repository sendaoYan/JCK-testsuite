/*
 * @test
 * @summary JLS 8.4.3.1 (Example 8.4.3.1-2) (Java SE 8): an abstract class can
 *          override a non-abstract method (Object.toString) by an abstract
 *          declaration; invoking that method via super from a subclass is a
 *          compile-time error because the invocation refers to the abstract
 *          declaration.
 * @compile/fail/ref=InvokeAbstractMethodViaSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InvokeAbstractMethodViaSuper.java
 */
abstract class Point {
    public abstract String toString();
}
class ColoredPoint extends Point {
    public String toString() {
        return super.toString() + ": color";   // error: Point.toString is abstract
    }
}
