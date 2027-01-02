/*
 * @test
 * @summary JLS 15.9.3: a constructor is chosen using the overload resolution
 *          process; if no constructor is applicable, a compile-time error
 *          occurs.
 * @compile/fail/ref=NoApplicableConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoApplicableConstructor.java
 */

class Point { Point(int x) { } }

class NoApplicableConstructor {
    Object o = new Point("s");
}
