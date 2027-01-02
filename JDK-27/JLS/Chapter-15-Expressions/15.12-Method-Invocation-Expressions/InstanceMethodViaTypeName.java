/*
 * @test
 * @summary JLS 15.12.3: for a method invocation of the form
 *          TypeName.Identifier, the compile-time declaration must be static,
 *          or a compile-time error occurs.
 * @compile/fail/ref=InstanceMethodViaTypeName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceMethodViaTypeName.java
 */

class InstanceMethodViaTypeName {
    void instanceMethod() {}
    static void test() {
        InstanceMethodViaTypeName.instanceMethod();  // error: non-static method cannot be referenced from a static context
    }
}
