/*
 * @test
 * @summary JLS 11.2.2: precise rethrow - a final or effectively final catch
 *          parameter can throw only exception classes that the try block can
 *          throw, are assignment compatible with the catch parameter's type, and
 *          are not assignment compatible with any catchable type of a catch
 *          clause to the left. Here the left catch (IOException) excludes
 *          FileNotFoundException, leaving only CloneNotSupportedException.
 * @compile ThrowStatementExactType.java
 */

import java.io.FileNotFoundException;
import java.io.IOException;

public class ThrowStatementExactType {
    void m() throws CloneNotSupportedException {
        try {
            if (System.nanoTime() < 0) throw new FileNotFoundException();
            if (System.nanoTime() > 0) throw new CloneNotSupportedException();
        } catch (IOException e) {
            // catches FileNotFoundException (excluded from the precise rethrow)
        } catch (Exception e) {
            throw e;   // can throw only CloneNotSupportedException
        }
    }
}
