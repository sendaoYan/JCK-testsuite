/*
 * @test
 * @summary JLS 4.8 (Java SE 8): it is not possible to access Inner as a
 *          partially raw "rare" type; because Outer is raw, so are all its
 *          inner classes, so passing type arguments to Inner is a
 *          compile-time error.
 * @compile/fail/ref=RareType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RareType.java
 */

class Outer<T> {
    class Inner<S> {
        S s;
    }
}

class RareType {
    void m() {
        Outer.Inner<Double> x = null;   // error: illegal "rare" type
    }
}
