/*
 * @test
 * @summary JLS 15.9.1: in a qualified class instance creation expression
 *          o.new Inner(), the identifier must denote an inner class that is a
 *          member of the compile-time type of the Primary; Object has no
 *          member class Inner, so a compile-time error occurs.
 * @compile/fail/ref=QualifiedNewNotInnerOfPrimaryType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedNewNotInnerOfPrimaryType.java
 */

class QualifiedNewNotInnerOfPrimaryType {
    class Inner { }
    void m(Object o) {
        o.new Inner();
    }
}
