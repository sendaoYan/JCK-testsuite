/*
 * @test
 * @summary JLS 15.9.5: if a class instance creation expression with a class
 *          body uses the diamond <>, every non-private method declared in the
 *          class body is treated as if annotated with the Override annotation; a method
 *          that does not override a supertype method is a compile-time error.
 * @compile/fail/ref=AnonymousDiamondMethodNotOverride.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousDiamondMethodNotOverride.java
 */

import java.util.ArrayList;

class AnonymousDiamondMethodNotOverride {
    Object o = new ArrayList<>() {
        void notOverride() { }
    };
}
