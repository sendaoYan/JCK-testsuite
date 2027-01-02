/*
 * @test
 * @summary JLS 6.5.6.1 (Java SE 27): a local variable that is neither final nor
 *          effectively final cannot be referenced from an inner (anonymous)
 *          class declared within its scope.
 * @compile/fail/ref=NotEffectivelyFinalInInnerClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotEffectivelyFinalInInnerClass.java
 */

class NotEffectivelyFinalInInnerClass {
    void m() {
        int x = 1;
        Runnable r = new Runnable() {
            public void run() {
                int y = x;   // captures x
            }
        };
        x = 2;   // error: local variables referenced from an inner class must be final or effectively final
    }
}
