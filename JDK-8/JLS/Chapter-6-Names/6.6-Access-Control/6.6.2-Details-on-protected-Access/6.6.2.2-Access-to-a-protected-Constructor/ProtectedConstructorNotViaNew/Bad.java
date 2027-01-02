/*
 * @test
 * @summary JLS 6.6.2.2 (Java SE 8): even within a subclass, a protected
 *          constructor is not accessible via a class instance creation
 *          expression new Base() (only via super() or an anonymous class).
 * @compile Base.java
 * @compile/fail/ref=Bad.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Bad.java
 */
package pcn2;

import pcn1.Base;

class Bad extends Base {
    void m() {
        Base b = new Base();   // error: Base() has protected access in Base
    }
}
