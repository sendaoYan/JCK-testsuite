/*
 * @test
 * @summary JLS 4.10.1: int >1 char and int >1 short, but not the reverse; a
 *          char is not a subtype of short and an int is not a subtype of char,
 *          so assigning without a cast is a compile-time error.
 * @compile/fail/ref=PrimitiveNarrowingAssignmentFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrimitiveNarrowingAssignmentFail.java
 */

class PrimitiveNarrowingAssignmentFail {
    void m(char c, int i) {
        short s = c;
        char c2 = i;
    }
}
