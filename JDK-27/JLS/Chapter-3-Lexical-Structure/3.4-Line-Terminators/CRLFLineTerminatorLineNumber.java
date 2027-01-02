/*
 * @test
 * @summary JLS 3.4: CR immediately followed by LF is counted as one line
 *          terminator, not two, so diagnostic line numbers count each CRLF
 *          as a single line.
 * @compile/fail/ref=CRLFLineTerminatorLineNumber.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CRLFLineTerminatorLineNumber.java
 */

public class CRLFLineTerminatorLineNumber {
    public static void main(String[] args) {
        int x = 1;
        int y = 2;
        int z = ;
        if (x != 1 || y != 2 || z != 3) throw new AssertionError();
    }
}
