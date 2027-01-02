/*
 * @test
 * @summary JLS 8.5: if a class inherits more than one member class with the
 *          same name from its superinterfaces, an attempt to refer to the member
 *          class by its simple name in the body of the class is a compile-time
 *          error because the reference is ambiguous.
 * @compile/fail/ref=AmbiguousInheritedMemberClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousInheritedMemberClass.java
 */
interface MemberI {
    class M {}
}

interface MemberJ {
    class M {}
}

class AmbiguousInheritedMemberClass implements MemberI, MemberJ {
    M m;   // error: reference to M is ambiguous
}
