/*
 * @test
 * @summary JLS 16.7: a blank final field V of a class C is definitely assigned
 *          before the declaration of any member class or interface of C, so a
 *          member class may read V.
 * @run main MemberClassBlankFinalDA
 */

public class MemberClassBlankFinalDA {
    final int f;
    MemberClassBlankFinalDA() { f = 1; }

    class D {
        int g = f;   // f is definitely assigned before member class D
    }

    interface I { }

    public static void main(String[] args) {
        MemberClassBlankFinalDA c = new MemberClassBlankFinalDA();
        if (c.new D().g != 1) throw new AssertionError("g = " + c.new D().g);
        System.out.println("PASS");
    }
}
