/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the throws clause of a function type is
 *          derived from the intersection of the throws clauses of the abstract
 *          methods; XY throws EOFException while XYZ throws nothing.
 * @run main FunctionTypeThrowsIntersection
 */

import java.io.EOFException;
import java.io.IOException;

interface X {
    void m() throws IOException;
}

interface Y {
    void m() throws EOFException;
}

interface Z {
    void m() throws ClassNotFoundException;
}

interface XY extends X, Y {}

interface XYZ extends X, Y, Z {}

public class FunctionTypeThrowsIntersection {
    public static void main(String[] args) {
        XY a = () -> { throw new EOFException(); };
        try {
            a.m();
            throw new AssertionError("expected EOFException");
        } catch (EOFException expected) {
            // function type throws EOFException
        }
        XYZ c = () -> {};
        c.m();   // function type throws nothing: no catch needed
        System.out.println("PASS");
    }
}
