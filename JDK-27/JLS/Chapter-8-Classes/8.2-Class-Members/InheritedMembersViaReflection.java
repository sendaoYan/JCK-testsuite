/*
 * @test
 * @summary JLS 8.2: the members of a class include members inherited from its
 *          direct superclass type; public and protected members are inherited
 *          by subclasses in other packages.
 * @run main InheritedMembersViaReflection
 */
import java.lang.reflect.Field;
import java.lang.reflect.Method;

class Point {
    public int x, y;
    protected int useCount;
    public void move(int dx, int dy) { x += dx; y += dy; useCount++; }
}

class Point3d extends Point {
    int z;
}

public class InheritedMembersViaReflection {
    public static void main(String[] args) throws Exception {
        // Inherited public field x and public method move appear via reflection,
        // but are declared by the superclass, not by Point3d.
        Field f = Point3d.class.getField("x");
        if (f.getDeclaringClass() != Point.class)
            throw new AssertionError("x declared in " + f.getDeclaringClass());
        Method m = Point3d.class.getMethod("move", int.class, int.class);
        if (m.getDeclaringClass() != Point.class)
            throw new AssertionError("move declared in " + m.getDeclaringClass());
        // Point3d itself does not declare x.
        try {
            Point3d.class.getDeclaredField("x");
            throw new AssertionError("Point3d must not declare x");
        } catch (NoSuchFieldException expected) { }
        System.out.println("PASS");
    }
}
