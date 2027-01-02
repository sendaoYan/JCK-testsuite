/*
 * @test
 * @summary JLS 11.2.3: an instance variable initializer or instance initializer
 *          of a named class may throw a checked exception class when the class
 *          has at least one explicitly declared constructor and every
 *          explicitly declared constructor declares that exception class or one
 *          of its superclasses.
 * @compile InstanceInitializerAllConstructorsDeclared.java
 */

class InstanceInitializerAllConstructorsDeclared {
    {
        if (System.nanoTime() < 0) throw new Exception();
    }

    InstanceInitializerAllConstructorsDeclared() throws Exception {}

    InstanceInitializerAllConstructorsDeclared(int x) throws Exception {
        this();
    }
}
