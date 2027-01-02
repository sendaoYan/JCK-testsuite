/*
 * @test
 * @summary JLS 6.5.1 / 6.5.2: to the left of :: in a method reference expression
 *          is an AmbiguousName; a field named String shadows the type String,
 *          so String::length is reclassified as an ExpressionName and denotes
 *          a bound instance method reference on the field.
 * @run main MethodReferenceFieldObscuresType
 */

import java.util.function.IntSupplier;

public class MethodReferenceFieldObscuresType {
    String String = "hello";
    IntSupplier sup = String::length;

    public static void main(String[] args) {
        MethodReferenceFieldObscuresType t = new MethodReferenceFieldObscuresType();
        if (t.sup.getAsInt() != 5) {
            throw new AssertionError("String::length must be bound to the field String");
        }
        System.out.println("PASS");
    }
}
