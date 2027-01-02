/*
 * @test
 * @summary JLS 15.13.1: for a super::Identifier method reference, it is a
 *          compile-time error if the immediately enclosing type declaration
 *          is the class Object or an interface.
 * @compile/fail/ref=SuperReferenceInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperReferenceInInterface.java
 */

import java.util.function.Supplier;

interface SuperIface {
    default void m() {
        Supplier<String> s = super::toString;
    }
}
