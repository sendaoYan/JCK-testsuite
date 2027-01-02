/*
 * @test
 * @summary JLS 8.9: a member enum class may redundantly specify the static
 *          modifier, and a local enum class declared in a static method is
 *          implicitly static (so no static keyword is needed or allowed).
 * @run main MemberEnumRedundantStatic
 */
import java.lang.reflect.Modifier;

public class MemberEnumRedundantStatic {
    static enum Member { A, B }

    static Object localInStatic() {
        enum Local { X, Y }
        return Local.values();
    }

    public static void main(String[] args) {
        if (Member.values().length != 2) throw new AssertionError("member enum");
        if (!Modifier.isStatic(Member.class.getModifiers()))
            throw new AssertionError("nested enum is implicitly static");
        Object local = localInStatic();
        if (!(local instanceof Object[])) throw new AssertionError("local enum values");
        Object[] values = (Object[]) local;
        if (values.length != 2) throw new AssertionError("local enum length");
        if (!Modifier.isStatic(values[0].getClass().getModifiers()))
            throw new AssertionError("local enum is implicitly static");
        System.out.println("PASS");
    }
}
