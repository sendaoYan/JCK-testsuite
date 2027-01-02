/*
 * @test
 * @summary JLS 5.1.12 (Java SE 8): "Any conversion that is not explicitly
 *          allowed is forbidden." Representative forbidden conversions in
 *          assignment and casting contexts: floating-point to integral
 *          assignment, long to Integer, String/null to int, boolean to String.
 * @compile/fail/ref=ForbiddenConversionsMatrix.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForbiddenConversionsMatrix.java
 */

class ForbiddenConversionsMatrix {
    void m() {
        long l = 3.5f;              // no implicit float -> long narrowing
        int i = 1.5;                // no implicit double -> int narrowing
        Integer boxedLong = 1L;     // boxing exists only for the matching primitive
        int fromString = (int) "x"; // no unboxing conversion from String
        int fromNull = (int) null;  // null type cannot be cast to primitive
        String fromBoolean = (String) true;   // boolean -> Boolean -> Object, not String
    }
}
