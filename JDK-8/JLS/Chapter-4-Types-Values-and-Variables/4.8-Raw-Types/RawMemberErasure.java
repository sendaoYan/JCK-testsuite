/*
 * @test
 * @summary JLS 4.8 (Java SE 8): the type of an instance method of a raw type
 *          is the erasure of its type in the generic declaration; raw get()
 *          therefore has return type Object, so assigning it to String is a
 *          compile-time error.
 * @compile/fail/ref=RawMemberErasure.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RawMemberErasure.java
 */

class RawCell<E> {
    E value;
    RawCell(E v) { value = v; }
    E get() { return value; }
    void set(E v) { value = v; }
}

class RawMemberErasure {
    void m() {
        RawCell raw = null;
        String s = raw.get();   // error: Object cannot be converted to String
    }
}
