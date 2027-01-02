/*
 * @test
 * @summary JLS 4.11 (Java SE 8): exception types are non-generic; a type that is
 *          a parameterized reference type may not be used in a throws clause.
 * @compile/fail/ref=ParameterizedTypeInThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ParameterizedTypeInThrows.java
 */

import java.util.List;

class ParameterizedTypeInThrows {
    // List<RuntimeException> is a parameterized reference type, not a subtype
    // of Throwable; it may not be used in a throws clause.
    void m() throws List<RuntimeException> {   // error: throws clause only accepts class types (ExceptionType has no type arguments)
        throw new RuntimeException();
    }
}
