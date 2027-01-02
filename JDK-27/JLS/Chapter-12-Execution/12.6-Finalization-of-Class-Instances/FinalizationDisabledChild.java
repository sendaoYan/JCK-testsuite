public class FinalizationDisabledChild {
    static volatile boolean finalized;

    static class F {
        @SuppressWarnings("removal")
        protected void finalize() throws Throwable {
            finalized = true;
        }
    }

    static void drop() {
        new F();
    }

    @SuppressWarnings("removal")
    public static void main(String[] args) throws Exception {
        drop();
        for (int i = 0; i < 100 && !finalized; i++) {
            System.gc();
            System.runFinalization();
            Thread.sleep(10);
        }
        System.out.println("finalized=" + finalized);
    }
}
