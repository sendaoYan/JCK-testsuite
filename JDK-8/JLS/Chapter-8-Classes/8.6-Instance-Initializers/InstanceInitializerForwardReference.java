/*
 * @test
 * @summary JLS 8.6 (Java SE 8): use of an instance variable declared textually
 *          later in an instance initializer is subject to the forward reference
 *          rules of JLS 8.3.3 and is a compile-time error.
 * @compile/fail/ref=InstanceInitializerForwardReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceInitializerForwardReference.java
 */

class InstanceInitializerForwardReference {
    {
        int k = j;   // error: illegal forward reference to j
    }
    int j;
}
