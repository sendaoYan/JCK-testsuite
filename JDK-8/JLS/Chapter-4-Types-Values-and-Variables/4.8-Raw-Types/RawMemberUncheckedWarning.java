/*
 * @test
 * @summary JLS 4.8 (Java SE 8): "At an invocation of a method or constructor:
 *          if the type of the class or interface to search is a raw type, then
 *          a compile-time unchecked warning occurs if erasure changes any of
 *          the formal parameter types of the method or constructor."
 * @compile/fail/ref=RawMemberUncheckedWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror RawMemberUncheckedWarning.java
 */

class RawBox<E> {
    E value;
    RawBox(E v) { value = v; }
    E get() { return value; }
    void set(E v) { value = v; }
}

class RawMemberUncheckedWarning {
    void m() {
        RawBox raw = null;
        raw.set("def");   // unchecked warning: set(E) erases to set(Object)
    }
}
