/*
 * @test
 * @summary JLS 6.5.6.2: when Q is an expression name and the type of Q has no
 *          accessible field named Id, Q.Id is a compile-time error.
 * @compile/fail/ref=NoSuchField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoSuchField.java
 */

class Point { int x; }

class NoSuchField {
    void m() {
        Point p = new Point();
        int y = p.nosuch;   // error: cannot find symbol variable nosuch
    }
}
