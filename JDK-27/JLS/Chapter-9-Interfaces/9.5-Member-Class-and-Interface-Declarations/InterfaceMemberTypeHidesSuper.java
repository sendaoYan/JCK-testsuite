/*
 * @test
 * @summary JLS 9.5: if an interface declares a member class or interface with a
 *          certain name, the declaration hides accessible declarations of
 *          member classes and interfaces with the same name in superinterfaces.
 * @run main InterfaceMemberTypeHidesSuper
 */

interface A {
    class X {
        static String id() { return "A"; }
    }
}

interface B extends A {
    class X {
        static String id() { return "B"; }
    }
}

public class InterfaceMemberTypeHidesSuper {
    public static void main(String[] args) {
        if (!"A".equals(A.X.id()))
            throw new AssertionError("A.X.id(): " + A.X.id());
        if (!"B".equals(B.X.id()))
            throw new AssertionError("B.X.id(): " + B.X.id());
        System.out.println("PASS");
    }
}
