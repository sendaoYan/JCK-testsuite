/*
 * @test
 * @summary JLS 15.9.1: a class instance creation expression of the form
 *          "Primary.new Identifier" must not qualify a static member class.
 * @compile/fail/ref=QualifiedNewOfStaticClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedNewOfStaticClass.java
 */

class QualifiedNewOfStaticClass {
    static class B { }
    B m(QualifiedNewOfStaticClass o) {
        return o.new B();   // error: qualified new of static class
    }
}
