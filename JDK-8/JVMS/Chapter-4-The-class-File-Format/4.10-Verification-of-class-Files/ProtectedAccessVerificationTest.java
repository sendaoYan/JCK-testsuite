/*
 * @test
 * @summary JVMS 4.10.1.8: getfield/putfield/invokevirtual on a protected member
 *          of a superclass in another run-time package require the receiver
 *          type to be assignable to the current class.  Access through a
 *          receiver of the superclass type itself is rejected with VerifyError,
 *          while a receiver of the current class type is accepted.
 * @compile p/A.java q/ProtectedBadPut.jasm q/ProtectedBadGet.jasm q/ProtectedBadCall.jasm q/ProtectedGoodPut.jasm q/ProtectedGoodCall.jasm
 * @run main ProtectedAccessVerificationTest
 */

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ProtectedAccessVerificationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String name, String msgPart) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
            if (e.getMessage() != null) {
                check(e.getMessage().contains(msgPart),
                        name + " message contains '" + msgPart + "', got: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("q.ProtectedBadPut", "Bad access to protected data");
        expectVerify("q.ProtectedBadGet", "Bad access to protected data");
        expectVerify("q.ProtectedBadCall", "Bad access to protected data");

        Class<?> goodPut = Class.forName("q.ProtectedGoodPut");
        Object putInst = goodPut.getDeclaredConstructor().newInstance();
        Method goodPutM = goodPut.getMethod("good", goodPut);
        goodPutM.invoke(null, putInst);
        Class<?> a = Class.forName("p.A");
        Field f = a.getDeclaredField("f");
        f.setAccessible(true);
        check(f.getInt(putInst) == 1,
                "protected putfield with receiver assignable to current class succeeded");

        Class<?> goodCall = Class.forName("q.ProtectedGoodCall");
        Object callInst = goodCall.getDeclaredConstructor().newInstance();
        Method goodCallM = goodCall.getMethod("good", goodCall);
        goodCallM.invoke(null, callInst);
        passed++;

        System.out.println("PASS (" + passed + " assertions)");
    }
}
