/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): the function type selects the most
 *          specific return type and derives the throws clause by intersection;
 *          for D extends A, B the function type is (List<String>)->List<String>
 *          throws EOFException, SQLTransientException, and for E extends A, B, C
 *          it is (List)->List throws EOFException, SQLTransientException.
 * @run main FunctionTypeMostSpecificReturn
 */

import java.io.EOFException;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLTransientException;
import java.util.List;
import java.util.concurrent.TimeoutException;

interface A {
    List<String> foo(List<String> arg) throws IOException, SQLTransientException;
}

interface B {
    List foo(List<String> arg) throws EOFException, SQLException, TimeoutException;
}

interface C {
    List foo(List arg) throws Exception;
}

interface D extends A, B {}

interface E extends A, B, C {}

public class FunctionTypeMostSpecificReturn {
    public static void main(String[] args) throws Exception {
        D d = (List<String> arg) -> { throw new SQLTransientException(); };
        try {
            d.foo(List.of("x"));
            throw new AssertionError("expected SQLTransientException");
        } catch (SQLTransientException expected) {
            // SQLTransientException is covered by both A and B
        }
        E e = (List arg) -> arg;
        if (e.foo(List.of("y")).size() != 1)
            throw new AssertionError("E.foo");
        System.out.println("PASS");
    }
}
