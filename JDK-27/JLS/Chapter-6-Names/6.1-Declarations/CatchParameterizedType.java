/*
 * @test
 * @summary JLS 6.1: an exception parameter declaration is a non-generic
 *          context, so a reference to a generic class denotes the class itself;
 *          a parameterized type such as Box<String> cannot be used as an
 *          exception parameter type.
 * @compile/fail/ref=CatchParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchParameterizedType.java
 */

class Box<T> {}

class CatchParameterizedType {
    void n() {
        try {
        } catch (Box<String> e) {   // error: Box<String> is not a Throwable
        }
    }
}
