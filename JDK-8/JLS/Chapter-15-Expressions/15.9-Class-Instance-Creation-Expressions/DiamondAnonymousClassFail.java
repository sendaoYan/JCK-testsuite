/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): in a class instance creation expression that
 *          declares an anonymous class, the class to instantiate may not end
 *          with the diamond form <>; doing so is a compile-time error.
 * @compile/fail/ref=DiamondAnonymousClassFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DiamondAnonymousClassFail.java
 */

import java.util.ArrayList;
import java.util.List;

class DiamondAnonymousClassFail {
    void m() {
        List<String> l = new ArrayList<>() { };   // error: cannot use '<>' with anonymous inner classes
    }
}
