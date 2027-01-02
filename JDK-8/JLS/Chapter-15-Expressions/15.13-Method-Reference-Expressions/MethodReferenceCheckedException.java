/*
 * @test
 * @summary JLS 15.13.2 (Java SE 8): "For each checked exception type X
 *          listed in the throws clause of the invocation type of the
 *          compile-time declaration, X or a superclass of X must be
 *          mentioned in the throws clause of the function type of U, or a
 *          compile-time error occurs."
 * @compile/fail/ref=MethodReferenceCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceCheckedException.java
 */

interface MrefThrowsF {
    int f();
}

class MrefThrowsTarget {
    static int m() throws java.io.IOException { return 1; }
}

class MethodReferenceCheckedException {
    MrefThrowsF f = MrefThrowsTarget::m;   // error: incompatible thrown types java.io.IOException in method reference
}
