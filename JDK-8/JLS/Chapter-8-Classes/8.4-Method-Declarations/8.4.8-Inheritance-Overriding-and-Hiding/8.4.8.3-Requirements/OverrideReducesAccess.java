/*
 * @test
 * @summary JLS 8.4.8.3 (Java SE 8): an overriding method may not restrict the access of the
 *          method it overrides.
 * @compile/fail/ref=OverrideReducesAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideReducesAccess.java
 */

class Point {
    public void move(int dx, int dy) {}
}

class CheckedPoint extends Point {
    protected void move(int dx, int dy) {}   // error: weaker access
}
