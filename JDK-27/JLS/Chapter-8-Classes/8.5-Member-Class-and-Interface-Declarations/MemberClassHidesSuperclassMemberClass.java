/*
 * @test
 * @summary JLS 8.5: if a class declares a member class with a certain name, the
 *          declaration hides accessible declarations of member classes with the
 *          same name in superclasses; a subclass that does not declare it
 *          inherits the member class.
 * @run main MemberClassHidesSuperclassMemberClass
 */
class MemberBase {
    class M {
        String who() { return "MemberBase.M"; }
    }
}

class MemberSub extends MemberBase {
    class M {
        String who() { return "MemberSub.M"; }
    }
    M own() { return new M(); }   // simple name resolves to the hiding MemberSub.M
}

class MemberInherits extends MemberBase {}

public class MemberClassHidesSuperclassMemberClass {
    public static void main(String[] args) {
        Object base = new MemberBase().new M();
        Object sub = new MemberSub().new M();
        if (!(base instanceof MemberBase.M)) throw new AssertionError("base member class");
        if (!(sub instanceof MemberSub.M)) throw new AssertionError("hiding member class");
        if (!"MemberBase.M".equals(((MemberBase.M) base).who())) throw new AssertionError("base who");
        if (!"MemberSub.M".equals(((MemberSub.M) sub).who())) throw new AssertionError("sub who");
        MemberSub s = new MemberSub();
        if (!(s.own() instanceof MemberSub.M)) throw new AssertionError("simple name M is hidden in MemberSub");
        MemberInherits inh = new MemberInherits();
        if (!(inh.new M() instanceof MemberBase.M)) throw new AssertionError("member class inherited");
        if (!"MemberBase.M".equals(inh.new M().who())) throw new AssertionError("inherited member class behavior");
        MemberBase mb = new MemberSub();
        if (!(mb.new M() instanceof MemberBase.M)) throw new AssertionError("qualified creation uses static type");
        System.out.println("PASS");
    }
}
