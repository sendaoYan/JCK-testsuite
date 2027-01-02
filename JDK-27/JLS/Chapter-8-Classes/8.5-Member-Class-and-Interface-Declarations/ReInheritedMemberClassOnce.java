/*
 * @test
 * @summary JLS 8.5: when the same member class is inherited through several
 *          paths from interfaces, it is considered to be inherited only once and
 *          may be referred to by its simple name without ambiguity.
 * @run main ReInheritedMemberClassOnce
 */
interface DiamondI {
    class M {
        String who() { return "DiamondI.M"; }
    }
}

interface DiamondK extends DiamondI {}

interface DiamondL extends DiamondI {}

class DiamondE implements DiamondK, DiamondL {
    M m = new M();
}

public class ReInheritedMemberClassOnce {
    public static void main(String[] args) {
        DiamondE e = new DiamondE();
        if (e.m == null) throw new AssertionError("member class inherited");
        if (DiamondE.M.class != DiamondI.M.class) throw new AssertionError("same member class");
        if (!"DiamondI.M".equals(e.m.who())) throw new AssertionError("member class behavior");
        System.out.println("PASS");
    }
}
