/*
 * @test
 * @summary JLS 8.8.3: if no access modifier is specified for a constructor, it
 *          has package access.
 * @run main ConstructorDefaultPackageAccess
 */
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class ConstructorDefaultPackageAccess {
    static class C {
        C() {}
    }

    public static void main(String[] args) throws Exception {
        Constructor<C> ctor = C.class.getDeclaredConstructor();
        int m = ctor.getModifiers();
        if (Modifier.isPublic(m) || Modifier.isProtected(m) || Modifier.isPrivate(m))
            throw new AssertionError("constructor without access modifier must have package access");
        if (new C() == null) throw new AssertionError("instantiation");
        System.out.println("PASS");
    }
}
