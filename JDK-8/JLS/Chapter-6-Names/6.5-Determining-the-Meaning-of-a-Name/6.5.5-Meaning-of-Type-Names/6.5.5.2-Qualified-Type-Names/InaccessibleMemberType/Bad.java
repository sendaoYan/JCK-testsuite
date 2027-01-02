/*
 * @test
 * @summary JLS 6.5.5.2 (Java SE 8): if the member type named Id within Q is
 *          not accessible, a compile-time error occurs.
 * @compile Outer.java
 * @compile/fail/ref=Bad.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Bad.java
 */

package pb;

class Bad {
    pa.Outer.PrivateInner x;
}
