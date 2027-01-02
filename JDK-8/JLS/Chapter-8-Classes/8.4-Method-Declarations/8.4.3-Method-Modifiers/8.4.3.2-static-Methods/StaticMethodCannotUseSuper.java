/*
 * @test
 * @summary JLS 8.4.3.2 (Java SE 8): a class method is invoked without reference
 *          to a particular object; it is a compile-time error to attempt to
 *          reference the current object using the keyword super.
 * @compile/fail/ref=StaticMethodCannotUseSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotUseSuper.java
 */
class StaticMethodCannotUseSuper {
    static void n() {
        super.hashCode();   // error: super cannot be used in a static context
    }
}
