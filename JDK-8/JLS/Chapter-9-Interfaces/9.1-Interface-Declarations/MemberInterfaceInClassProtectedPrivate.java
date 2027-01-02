/*
 * @test
 * @summary JLS 9.1.1 (Java SE 8): protected and private access modifiers are
 *          permitted on member interfaces directly enclosed by a class
 *          declaration; such member interfaces are implicitly static.
 * @run main MemberInterfaceInClassProtectedPrivate
 */

import java.lang.reflect.Modifier;

public class MemberInterfaceInClassProtectedPrivate {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    protected interface ProtectedMember {}
    private interface PrivateMember {}
    interface PackageMember {}

    public static void main(String[] args) {
        check(Modifier.isProtected(ProtectedMember.class.getModifiers()),
              "protected member interface directly in class");
        check(Modifier.isPrivate(PrivateMember.class.getModifiers()),
              "private member interface directly in class");
        check(Modifier.isStatic(ProtectedMember.class.getModifiers()),
              "member interface implicitly static");
        check(Modifier.isStatic(PackageMember.class.getModifiers()),
              "package-access member interface in class is static");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
