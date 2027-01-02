/*
 * @test
 * @summary JLS 8.10: a record class is implicitly final, its direct superclass
 *          is Record, and it is permitted to redundantly specify final on a
 *          record or static on a member record class.
 * @run main RecordImplicitlyFinalReflection
 */
import java.lang.reflect.Modifier;

public class RecordImplicitlyFinalReflection {
    record ImplicitFinal(int x) {}
    final record RedundantFinal(int x) {}
    static record RedundantStatic(int x) {}
    record Member(int x) {}

    public static void main(String[] args) {
        if (!Modifier.isFinal(ImplicitFinal.class.getModifiers()))
            throw new AssertionError("record is implicitly final");
        if (ImplicitFinal.class.getSuperclass() != Record.class)
            throw new AssertionError("direct superclass is Record");
        if (!Modifier.isFinal(RedundantFinal.class.getModifiers()))
            throw new AssertionError("redundant final permitted");
        if (!Modifier.isStatic(RedundantStatic.class.getModifiers())
                || !Modifier.isStatic(Member.class.getModifiers()))
            throw new AssertionError("member record is implicitly static; redundant static permitted");
        if (new ImplicitFinal(1).x() != 1) throw new AssertionError("component");
        System.out.println("PASS");
    }
}
