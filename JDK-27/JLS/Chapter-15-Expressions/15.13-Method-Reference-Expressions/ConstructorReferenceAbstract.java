/*
 * @test
 * @summary JLS 15.13.1: a ClassType::new method reference denotes a notional
 *          constructor; instantiating an abstract class is a compile-time
 *          error.
 * @compile/fail/ref=ConstructorReferenceAbstract.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReferenceAbstract.java
 */

import java.util.function.Supplier;

abstract class AbstractTarget { }

class ConstructorReferenceAbstract {
    Supplier<AbstractTarget> s = AbstractTarget::new;
}
