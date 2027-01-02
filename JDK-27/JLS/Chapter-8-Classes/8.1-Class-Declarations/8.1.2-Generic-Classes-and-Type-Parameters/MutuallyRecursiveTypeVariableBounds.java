/*
 * @test
 * @summary JLS 8.1.2 (Example 8.1.2-1): mutually recursive type variable bounds
 *          that do not make a type variable depend on itself are legal.
 * @run main MutuallyRecursiveTypeVariableBounds
 */

interface ConvertibleTo<T> {
    T convert();
}
class ReprChange<T extends ConvertibleTo<S>,
                 S extends ConvertibleTo<T>> {
    T t;
    void set(S s) { t = s.convert(); }
    S get() { return t.convert(); }
}
class Left implements ConvertibleTo<Right> {
    public Right convert() { return new Right(); }
}
class Right implements ConvertibleTo<Left> {
    public Left convert() { return new Left(); }
}

public class MutuallyRecursiveTypeVariableBounds {
    public static void main(String[] args) {
        ReprChange<Left, Right> r = new ReprChange<>();
        r.set(new Right());
        if (r.t == null) throw new AssertionError("set did not convert");
        if (r.get() == null) throw new AssertionError("get did not convert");
        System.out.println("PASS");
    }
}
