/*
 * @test
 * @summary JLS 9.8 (Example 9.8-1): an interface that declares nothing but
 *          boolean equals(Object obj) is not functional because equals is a
 *          public method of Object; FunctionalInterface on it is an error.
 * @compile/fail/ref=FunctionalInterfaceOnlyObjectMethodNotFunctional.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceOnlyObjectMethodNotFunctional.java
 */

import java.lang.FunctionalInterface;

@FunctionalInterface
interface NonFunc {
    boolean equals(Object obj);
}
