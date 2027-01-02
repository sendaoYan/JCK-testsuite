/*
 * @test
 * @summary JLS 6.6.2.2 (Java SE 8): a protected constructor is not accessible
 *          outside its package via a method reference expression C::new, even
 *          within a subclass of C.
 * @compile Outer.java Base.java SubInner.java
 * @compile/fail/ref=ConstructorRefNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorRefNegative.java
 */

package pcr2;

import java.util.function.Supplier;
import pcr1.Base;

class ConstructorRefNegative extends Base {
    static Supplier<Base> m() {
        return Base::new;   // not permitted outside package
    }
}
