/*
 * @test
 * @summary JLS 6.5.6.1 Example 6.5.6.1-3: a local variable or formal parameter
 *          may not be referenced from a static context of a nested class
 *          declared in its scope: here from a static method of a local class
 *          and from an anonymous class declared inside that static method.
 * @compile/fail/ref=Example6561StaticContextLocalVar.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example6561StaticContextLocalVar.java
 */

class Example6561StaticContextLocalVar {
    public static void main(String[] args) {
        String first = args.length > 0 ? args[0] : "";
        class Checker {
            static void checkFlag(int x) {
                String arg = args[x];   // error: args from static context
                if (!arg.startsWith("-")) {
                    throw new IllegalArgumentException();
                }
            }
            static void checkFirst() {
                Runnable r = new Runnable() {
                    public void run() {
                        if (first == null) {   // error: first from static context
                            throw new IllegalArgumentException();
                        }
                    }
                };
                r.run();
            }
        }
        new Checker();
    }
}
