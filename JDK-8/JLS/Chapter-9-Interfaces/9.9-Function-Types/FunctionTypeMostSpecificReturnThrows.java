/*
 * @test
 * @summary JLS 9.9 (Example 9.9-1): IOException is declared by A but not
 *          covered by B's throws clause, so the function type of D does not
 *          include IOException and a lambda body throwing it is a compile-time
 *          error.
 * @compile/fail/ref=FunctionTypeMostSpecificReturnThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeMostSpecificReturnThrows.java
 */

import java.io.EOFException;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLTransientException;
import java.util.List;
import java.util.concurrent.TimeoutException;

interface A2 {
    List<String> foo(List<String> arg) throws IOException, SQLTransientException;
}

interface B2 {
    List foo(List<String> arg) throws EOFException, SQLException, TimeoutException;
}

interface D2 extends A2, B2 {}

class FunctionTypeMostSpecificReturnThrows {
    D2 d = (List<String> arg) -> { throw new IOException(); };   // error: unreported IOException
}
