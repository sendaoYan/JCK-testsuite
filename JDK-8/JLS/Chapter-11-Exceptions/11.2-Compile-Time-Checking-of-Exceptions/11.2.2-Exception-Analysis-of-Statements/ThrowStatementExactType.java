/*
 * @test
 * @summary JLS 11.2.2 (Java SE 8): exception analysis of statements. A throw
 *          statement whose thrown expression is not a final or effectively final
 *          exception parameter can throw only its static type E (not a supertype
 *          or subtype), so a catch of a supertype after a catch of E is legal;
 *          a throw of an effectively final catch parameter applies precise
 *          rethrow; and a try statement whose finally block cannot complete
 *          normally can throw only the exceptions of the finally block.
 * @compile ThrowStatementExactType.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

public class ThrowStatementExactType {
    // throw new FileNotFoundException() can throw FileNotFoundException only,
    // so catching IOException afterwards is not statically unreachable.
    void exactStaticType() {
        try {
            throw new FileNotFoundException();
        } catch (FileNotFoundException e) {
            // most specific catch
        } catch (IOException e) {
            // legal: the try block cannot throw IOException itself
        }
    }

    // Precise rethrow: a final or effectively final catch parameter can throw
    // only exception classes the try block can throw, assignment compatible
    // with the catch parameter's type, and not caught by a catch clause to its
    // left. Here the left catch (IOException) excludes FileNotFoundException,
    // leaving only CloneNotSupportedException.
    void preciseRethrow() throws CloneNotSupportedException {
        try {
            if (System.nanoTime() < 0) throw new FileNotFoundException();
            if (System.nanoTime() > 0) throw new CloneNotSupportedException();
        } catch (IOException e) {
            // catches FileNotFoundException, excluded from the precise rethrow
        } catch (Exception e) {
            throw e;   // can throw only CloneNotSupportedException
        }
    }

    // Simple precise rethrow: try can throw FileNotFoundException only, which
    // is the exception declared by the method.
    void preciseRethrowSimple() throws FileNotFoundException {
        try {
            throw new FileNotFoundException();
        } catch (Exception e) {
            throw e;   // can throw only FileNotFoundException
        }
    }

    // A try statement can throw E from its try block only if the finally block
    // can complete normally. Here the finally block always throws
    // RuntimeException, so the try statement can throw only that unchecked
    // exception: no throws clause is needed for the IOException in the try.
    void finallyCannotCompleteNormally() {
        try {
            throw new IOException();
        } finally {
            throw new RuntimeException();
        }
    }
}
