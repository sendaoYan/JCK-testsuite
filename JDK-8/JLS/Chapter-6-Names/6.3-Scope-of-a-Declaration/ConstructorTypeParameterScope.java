/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a constructor's type parameter
 *          is the entire declaration of the constructor, including the type
 *          parameter section and the constructor body.
 * @run main ConstructorTypeParameterScope
 */

public class ConstructorTypeParameterScope {
    Object saved;

    <U> ConstructorTypeParameterScope(U u) {
        U copy = u;
        saved = copy;
    }

    public static void main(String[] args) {
        ConstructorTypeParameterScope c = new ConstructorTypeParameterScope("hi");
        if (!"hi".equals(c.saved)) throw new AssertionError("saved=" + c.saved);
        System.out.println("PASS");
    }
}
