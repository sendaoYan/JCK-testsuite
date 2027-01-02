/*
 * @test
 * @summary JLS 9.4.1.1: an overridden default method can be accessed by using a
 *          method invocation expression that contains the keyword super
 *          qualified by a superinterface name.
 * @run main InterfaceSuperDefaultMethodCall
 */

interface Top {
    default String name() { return "top"; }
}

interface Sub extends Top {
    @Override
    default String name() { return Top.super.name() + "!"; }
}

public class InterfaceSuperDefaultMethodCall {
    static class Impl implements Sub {}

    public static void main(String[] args) {
        String actual = new Impl().name();
        if (!"top!".equals(actual))
            throw new AssertionError("name(): " + actual);
        System.out.println("PASS");
    }
}
