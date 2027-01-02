/*
 * @test
 * @summary JLS 9.4.1.3: when the same method declaration is inherited through
 *          several paths from an interface, the fact causes no difficulty and
 *          never of itself results in a compile-time error.
 * @run main InterfaceInheritSameDeclarationMultiplePaths
 */

interface A {
    int m();
}

interface B extends A {}

interface C extends A {}

interface D extends B, C {}

public class InterfaceInheritSameDeclarationMultiplePaths {
    static class Impl implements D {
        public int m() { return 5; }
    }

    public static void main(String[] args) {
        if (new Impl().m() != 5)
            throw new AssertionError("m()");
        System.out.println("PASS");
    }
}
