/*
 * @test
 * @summary JLS 10.7: an array type inherits all members of class Object
 *          except clone; Object.clone is protected, whereas an array's clone
 *          is public. Invoking clone through a reference of type Object is a
 *          compile-time error because clone is not accessible there.
 * @compile/fail/ref=ObjectCloneNotInheritedByArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ObjectCloneNotInheritedByArray.java
 */
class ObjectCloneNotInheritedByArray {
    void m() {
        Object o = new int[1];
        Object copy = o.clone();   // error: clone() has protected access in Object
    }
}
