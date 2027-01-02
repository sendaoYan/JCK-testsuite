/*
 * @test
 * @summary JLS 9.2: an interface with no direct superinterfaces implicitly
 *          declares public abstract member methods corresponding to the public
 *          instance methods of Object; those methods are usable on an interface
 *          type, and a redeclaration with the Override annotation is legal.
 * @compile InterfaceImplicitObjectMethods.java
 */

public class InterfaceImplicitObjectMethods {
    interface I {}   // implicitly declares equals, hashCode, toString, getClass, notify, ...

    // Legal: Object's public instance method hashCode() is implicitly declared
    // in interface J, so @Override is applicable.
    interface J {
        @Override
        int hashCode();
    }

    // Compile-time check: public instance methods of Object are members of I.
    void useImplicitObjectMethods(I i) {
        i.equals(i);
        i.hashCode();
        i.toString();
        i.getClass();
        i.notify();
    }
}
