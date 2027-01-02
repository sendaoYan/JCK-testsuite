/*
 * @test
 * @summary JLS 4.2.4 (Java SE 8): there are no casts between floating-point
 *          types and the type boolean; casting double to boolean or boolean
 *          to double is a compile-time error.
 * @compile/fail/ref=FloatingBooleanCastIllegal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FloatingBooleanCastIllegal.java
 */

class FloatingBooleanCastIllegal {
    boolean a() {
        return (boolean) 1.0;
    }

    double b() {
        return (double) true;
    }
}
