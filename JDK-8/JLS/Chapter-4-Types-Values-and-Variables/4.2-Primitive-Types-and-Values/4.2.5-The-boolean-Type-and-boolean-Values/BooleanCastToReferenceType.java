/*
 * @test
 * @summary JLS 4.2.5 (Java SE 8): a boolean value may be cast to type
 *          boolean, Boolean, or Object only; casting boolean to Integer or
 *          String is a compile-time error.
 * @compile/fail/ref=BooleanCastToReferenceType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanCastToReferenceType.java
 */

class BooleanCastToReferenceType {
    Object m(boolean b) {
        Object a = (Integer) b;
        Object c = (String) b;
        return a;
    }
}
