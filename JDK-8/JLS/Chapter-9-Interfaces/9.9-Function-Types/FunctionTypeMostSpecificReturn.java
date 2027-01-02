/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): for D extends A, B the function type is
 *          (List<String>)->List<String> throws EOFException,
 *          SQLTransientException; for E extends A, B, C it is
 *          (List)->List throws EOFException, SQLTransientException.
 * @run main FunctionTypeMostSpecificReturn
 */

import java.io.EOFException;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLTransientException;
import java.util.Collections;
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
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        D d = (List<String> arg) -> { throw new SQLTransientException(); };
        try {
            d.foo(Collections.singletonList("x"));
            throw new AssertionError("expected SQLTransientException");
        } catch (SQLTransientException expected) {
            // SQLTransientException is covered by both A and B throws clauses
        }
        D d2 = (List<String> arg) -> arg;
        check(d2.foo(Collections.singletonList("y")).size() == 1,
              "D function type parameter and most specific return type List<String>");
        E e = (List arg) -> arg;
        check(e.foo(Collections.singletonList("z")).size() == 1,
              "E function type parameter List and return List");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
