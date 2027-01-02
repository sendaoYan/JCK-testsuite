/*
 * @test
 * @summary JLS 9.1.3: each InterfaceType in the extends clause must name an
 *          accessible interface; a private member interface is not accessible.
 * @compile/fail/ref=InterfaceExtendsInaccessible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceExtendsInaccessible.java
 */

package p;

class Holder {
    private interface Hidden {}
}

interface InterfaceExtendsInaccessible extends Holder.Hidden {}   // error: private access
