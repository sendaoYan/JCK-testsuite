/*
 * @test
 * @summary JLS 15.21 (Java SE 8): a == b == c parses as (a == b) == c; the
 *          result type of a == b is boolean, so c must be boolean/Boolean or a
 *          compile-time error occurs.  Here c is int.
 * @compile/fail/ref=EqualityChainNonBoolean.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EqualityChainNonBoolean.java
 */

class EqualityChainNonBoolean {
    boolean m() { return 1 == 1 == 1; }
}
