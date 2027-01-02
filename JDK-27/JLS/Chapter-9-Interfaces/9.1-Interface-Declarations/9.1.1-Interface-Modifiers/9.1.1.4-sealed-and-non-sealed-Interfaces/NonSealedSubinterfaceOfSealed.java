/*
 * @test
 * @summary JLS 9.1.1.4: an interface with a sealed direct superinterface is
 *          freely extensible if and only if it is declared non-sealed; such a
 *          declaration is accepted and reports itself as non-sealed at run time.
 * @run main NonSealedSubinterfaceOfSealed
 */

sealed interface S permits X {}

non-sealed interface X extends S {}

public class NonSealedSubinterfaceOfSealed {
    public static void main(String[] args) {
        if (X.class.isSealed())
            throw new AssertionError("non-sealed interface reported as sealed");
        if (!S.class.isSealed())
            throw new AssertionError("sealed interface not reported as sealed");
        if (S.class.getPermittedSubclasses() == null
                || S.class.getPermittedSubclasses().length != 1
                || S.class.getPermittedSubclasses()[0] != X.class)
            throw new AssertionError("permitted subclasses");
        System.out.println("PASS");
    }
}
