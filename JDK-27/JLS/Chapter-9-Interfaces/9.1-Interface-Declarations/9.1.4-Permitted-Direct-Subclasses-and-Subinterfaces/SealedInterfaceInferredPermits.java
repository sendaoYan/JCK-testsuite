/*
 * @test
 * @summary JLS 9.1.4: if the declaration of a sealed interface lacks a permits
 *          clause, the permitted direct subclasses and subinterfaces are those
 *          declared in the same compilation unit whose direct superinterfaces
 *          include it.
 * @run main SealedInterfaceInferredPermits
 */

sealed interface Inferred {}

non-sealed interface InferredSub extends Inferred {}

final class InferredImpl implements Inferred {}

public class SealedInterfaceInferredPermits {
    public static void main(String[] args) {
        Class<?>[] permitted = Inferred.class.getPermittedSubclasses();
        if (permitted == null || permitted.length != 2)
            throw new AssertionError("permitted: "
                    + (permitted == null ? "null" : permitted.length));
        boolean sawSub = false, sawImpl = false;
        for (Class<?> c : permitted) {
            if (c == InferredSub.class) sawSub = true;
            if (c == InferredImpl.class) sawImpl = true;
        }
        if (!sawSub || !sawImpl)
            throw new AssertionError("inferred permitted subclasses missing");
        System.out.println("PASS");
    }
}
