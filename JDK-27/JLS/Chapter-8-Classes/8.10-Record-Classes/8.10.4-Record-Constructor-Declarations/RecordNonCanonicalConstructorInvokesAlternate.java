/*
 * @test
 * @summary JLS 8.10.4: a non-canonical constructor in a record declaration is
 *          legal when its body contains an alternate constructor invocation.
 * @run main RecordNonCanonicalConstructorInvokesAlternate
 */

public record RecordNonCanonicalConstructorInvokesAlternate(int x) {
    public RecordNonCanonicalConstructorInvokesAlternate() { this(0); }
    public RecordNonCanonicalConstructorInvokesAlternate(String s) { this(Integer.parseInt(s)); }

    public static void main(String[] args) {
        if (new RecordNonCanonicalConstructorInvokesAlternate().x() != 0)
            throw new AssertionError("no-arg constructor");
        if (new RecordNonCanonicalConstructorInvokesAlternate("7").x() != 7)
            throw new AssertionError("String constructor");
        System.out.println("PASS");
    }
}
