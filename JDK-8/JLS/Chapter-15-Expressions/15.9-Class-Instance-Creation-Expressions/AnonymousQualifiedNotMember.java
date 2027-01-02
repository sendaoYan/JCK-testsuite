/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): for a qualified anonymous class creation,
 *          "The ClassOrInterfaceTypeToInstantiate must unambiguously denote
 *          an inner class ... and a member of the compile-time type of the
 *          Primary expression."  AnonymousOther is not a member of
 *          AnonymousHost.
 * @compile/fail/ref=AnonymousQualifiedNotMember.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousQualifiedNotMember.java
 */

class AnonymousHost {
    class Inner { }
}

class AnonymousOther { }

class AnonymousQualifiedNotMember {
    Object o = new AnonymousHost().new AnonymousOther() { };   // error: cannot find symbol: class AnonymousOther location class AnonymousHost
}
