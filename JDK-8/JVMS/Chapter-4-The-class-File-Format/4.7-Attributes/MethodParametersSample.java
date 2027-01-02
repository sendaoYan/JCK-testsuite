// Compiled with -parameters by MethodParametersAttributeTest.java.
class MethodParametersSample {
    enum E { A }

    class Inner {
        Inner(final int x, String y) { }
    }

    <T> void gen(final T t, java.util.List<T> l) { }

    void m(final int a, String b) { }

    static Object makeLocal(final int captured) {
        class Local { int v() { return captured; } }
        return new Local();
    }

    static Object makeAnon(final int captured) {
        return new Object() { int v() { return captured; } };
    }
}
