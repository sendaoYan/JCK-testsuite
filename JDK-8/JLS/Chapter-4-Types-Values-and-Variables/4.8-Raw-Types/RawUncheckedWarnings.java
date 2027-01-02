/*
 * @test
 * @summary JLS 4.8 (Java SE 8): compile-time unchecked warnings on members of
 *          a raw type occur at an assignment to a field when erasure changes
 *          the field's type, and at an invocation when erasure changes a
 *          formal parameter type; no warning occurs for reading a field,
 *          creating an instance of a raw type with an unchanged constructor
 *          signature, accessing a static member, or calling a member inherited
 *          from a non-generic supertype.
 * @compile/fail/ref=RawUncheckedWarnings.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror RawUncheckedWarnings.java
 */

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

class Cell<E> {
    E value;
    Cell(E v) { value = v; }
    E get() { return value; }
    void set(E v) { value = v; }
}

class SimpleRaw<T> {
    SimpleRaw() {}
}

class NonGeneric {
    Collection<Number> myNumbers() { return null; }
}

abstract class RawMembers<T> extends NonGeneric implements Collection<String> {
    static Collection<NonGeneric> cng = new ArrayList<NonGeneric>();

    void test() {
        Cell x = new Cell<String>("abc");
        x.set("def");                     // unchecked call to raw set(E)
        x.value = "ghi";                  // unchecked assignment to raw field
        Object v = x.value;               // no warning: reading a field
        SimpleRaw sr = new SimpleRaw();   // no warning: raw creation, ctor unchanged
        RawMembers rw = null;
        Collection<Number> cn = rw.myNumbers();   // no warning: non-generic supertype
        Iterator<String> is = rw.iterator();      // warning: erased superinterface
        Collection<NonGeneric> cnn = rw.cng;      // no warning: static member keeps type
    }
}
