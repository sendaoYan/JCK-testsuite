/*
 * @test
 * @summary JLS 4.10.4 (Java SE 8): lub(String, Integer) is an intersection
 *          type (Serializable & Comparable<...>), which is not assignable to
 *          Number; the conditional expression with a String and an Integer
 *          operand cannot be assigned to Number.
 * @compile/fail/ref=LeastUpperBoundBadAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LeastUpperBoundBadAssignment.java
 */

public class LeastUpperBoundBadAssignment {
    void m(boolean c) {
        Number n = c ? "a" : 1;
    }
}
