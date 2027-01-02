/*
 * @test
 * @summary JLS 15.13.1: for a super::Identifier method reference, it is a
 *          compile-time error if the compile-time declaration is abstract.
 * @compile/fail/ref=SuperReferenceAbstractMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperReferenceAbstractMethod.java
 */

import java.util.function.Supplier;

abstract class AbstractParent {
    abstract String m();
}

class SuperReferenceAbstractMethod extends AbstractParent {
    String m() { return ""; }
    void test() {
        Supplier<String> s = super::m;
    }
}
