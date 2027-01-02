/*
 * @test
 * @summary JLS 8.1.5: it is a compile-time error if an InterfaceType names an
 *          interface that is sealed and the class being declared is not a
 *          permitted direct subclass of the named interface.
 * @compile/fail/ref=ImplementsSealedInterfaceNotPermitted.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplementsSealedInterfaceNotPermitted.java
 */
sealed interface PermittedI permits PermittedA {}

final class PermittedA implements PermittedI {}

class ImplementsSealedInterfaceNotPermitted implements PermittedI {
    // error: class is not allowed to implement sealed interface PermittedI
}
