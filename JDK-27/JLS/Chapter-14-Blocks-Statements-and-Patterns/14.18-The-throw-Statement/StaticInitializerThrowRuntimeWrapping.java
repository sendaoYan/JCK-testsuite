/*
 * @test
 * @summary JLS 14.18: if a throw statement in a static initializer is not
 *          caught at run time, an Error is rethrown as is, while any other
 *          throwable is wrapped in an ExceptionInInitializerError.
 * @run main StaticInitializerThrowRuntimeWrapping
 */

public class StaticInitializerThrowRuntimeWrapping {
    static class CheckedInit {
        static {
            sneaky(new Exception("checked"));
        }

        @SuppressWarnings("unchecked")
        static <T extends Throwable> void sneaky(Throwable t) throws T {
            throw (T) t;
        }
    }

    static class ErrorInit {
        static {
            if (true) throw new AssertionError("err");
        }
    }

    public static void main(String[] args) {
        try {
            new CheckedInit();
            throw new AssertionError("CheckedInit should fail to initialize");
        } catch (ExceptionInInitializerError e) {
            if (!(e.getCause() instanceof Exception))
                throw new AssertionError("cause: " + e.getCause());
            if (!"checked".equals(e.getCause().getMessage()))
                throw new AssertionError("cause message: " + e.getCause().getMessage());
        }
        try {
            new ErrorInit();
            throw new AssertionError("ErrorInit should fail to initialize");
        } catch (AssertionError e) {
            if (!"err".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
