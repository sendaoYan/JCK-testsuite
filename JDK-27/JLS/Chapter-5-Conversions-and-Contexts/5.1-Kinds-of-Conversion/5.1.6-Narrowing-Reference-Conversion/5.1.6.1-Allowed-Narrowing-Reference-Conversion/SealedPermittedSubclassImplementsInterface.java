/*
 * @test
 * @summary JLS 5.1.6.1: a sealed class S is not disjoint from an interface I
 *          when one of its permitted direct subclasses implements I, so the
 *          narrowing reference conversion from S to I is allowed.
 * @run main SealedPermittedSubclassImplementsInterface
 */

interface I {}
sealed class S permits B, C {}
final class B extends S {}
final class C extends S implements I {}

public class SealedPermittedSubclassImplementsInterface {
    public static void main(String[] args) {
        S s = new C();
        I i = (I) s;   // allowed: permitted subclass C implements I
        if (!(i instanceof C)) throw new AssertionError("S -> I conversion");
        System.out.println("PASS");
    }
}
