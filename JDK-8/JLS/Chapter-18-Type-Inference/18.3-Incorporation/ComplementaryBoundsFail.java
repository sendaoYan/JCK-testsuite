/*
 * @test
 * @summary JLS 18.3 / 18.3.1 (Java SE 8): incorporation of complementary bounds
 *          S <: alpha and alpha <: T implies <S <: T>; for a method
 *          <T extends Number> T f(T x) invoked with a String, the bound set
 *          contains String <: T and T <: Number, so String <: Number is
 *          reduced to false and the invocation is not applicable.
 * @compile/fail/ref=ComplementaryBoundsFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ComplementaryBoundsFail.java
 */

class ComplementaryBoundsFail {
    static <T extends Number> T f(T x) { return x; }

    void m() {
        f("s");   // error: incompatible upper/lower bounds (String <: Number is false)
    }
}
