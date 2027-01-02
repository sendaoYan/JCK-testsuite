/*
 * @test
 * @summary JLS 8.1.8: the class implicitly declared by a compact compilation
 *          unit is a top level class, is not abstract, is final, is a member of
 *          an unnamed package with package access, has Object as its direct
 *          superclass and no direct superinterfaces, and has an implicitly
 *          declared default constructor.
 * @run main ImplicitlyDeclaredClassProperties
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

void main() {
    Class<?> c = this.getClass();
    if (!Modifier.isFinal(c.getModifiers()))
        throw new AssertionError("implicit class must be final");
    if (Modifier.isAbstract(c.getModifiers()))
        throw new AssertionError("implicit class must not be abstract");
    if (!c.getPackageName().isEmpty())
        throw new AssertionError("must be in unnamed package: " + c.getPackageName());
    int mods = c.getModifiers();
    if (Modifier.isPublic(mods) || Modifier.isProtected(mods) || Modifier.isPrivate(mods))
        throw new AssertionError("must have package access: " + Modifier.toString(mods));
    if (c.getSuperclass() != Object.class)
        throw new AssertionError("direct superclass must be Object");
    if (c.getInterfaces().length != 0)
        throw new AssertionError("must have no direct superinterfaces");
    Constructor<?>[] ctors = c.getDeclaredConstructors();
    if (ctors.length != 1 || ctors[0].getParameterCount() != 0)
        throw new AssertionError("expected exactly one implicit default constructor");
    if (c.getDeclaredFields().length != 0)
        throw new AssertionError("no fields declared");
    System.out.println("PASS");
}
