/*
 * @test
 * @summary JLS 8.4.1 / 9.6.4.7: a variable arity method with a non-reifiable
 *          element type annotated with the SafeVarargs annotation produces no unchecked
 *          warning for its declaration.
 * @compile -Xlint:unchecked -Werror SafeVarargsNoWarning.java
 */

class SafeVarargsNoWarning {
    @SafeVarargs
    static <T> void f(T... xs) { }
}
