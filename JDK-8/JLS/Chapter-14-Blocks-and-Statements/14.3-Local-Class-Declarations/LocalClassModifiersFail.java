/*
 * @test
 * @summary JLS 14.3 (Java SE 8): it is a compile-time error if a local class
 *          declaration contains any of the access modifiers public, protected,
 *          or private, or the modifier static.
 * @compile/fail/ref=LocalClassModifiersFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassModifiersFail.java
 */

class LocalClassModifiersFail {
    void publicLocal() {
        public class Local { }
    }

    void protectedLocal() {
        protected class Local { }
    }

    void privateLocal() {
        private class Local { }
    }

    void staticLocal() {
        static class Local { }
    }
}
