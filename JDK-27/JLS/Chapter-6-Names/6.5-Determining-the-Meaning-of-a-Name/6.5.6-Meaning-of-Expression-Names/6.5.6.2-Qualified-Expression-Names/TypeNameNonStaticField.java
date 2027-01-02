/*
 * @test
 * @summary JLS 6.5.6.2: when Q is a type name that names a class type and the
 *          single accessible field named Id is not a class variable (not
 *          declared static), Q.Id is a compile-time error.
 * @compile/fail/ref=TypeNameNonStaticField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameNonStaticField.java
 */

class Point { int x; }

class TypeNameNonStaticField {
    void m() {
        Point.x = 1;   // error: non-static variable x cannot be referenced from a static context
    }
}
