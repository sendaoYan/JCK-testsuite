/*
 * @test
 * @summary JLS 15.21.3 (Java SE 8): it is a compile-time error if it is
 *          impossible to convert the type of either reference operand of == or
 *          != to the type of the other by casting conversion.  String and
 *          Integer are unrelated reference types.
 * @compile/fail/ref=ReferenceEqualityIncomparable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReferenceEqualityIncomparable.java
 */

class ReferenceEqualityIncomparable {
    boolean m() { return "s" == Integer.valueOf(1); }
}
