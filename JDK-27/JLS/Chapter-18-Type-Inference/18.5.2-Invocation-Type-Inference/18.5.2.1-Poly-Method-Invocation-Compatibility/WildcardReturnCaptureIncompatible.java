/*
 * @test
 * @summary JLS 18.5.2.1: a return type List<? extends T> is not compatible
 *          with a target List<String>, because no instantiation of T makes
 *          List<? extends T> a subtype of List<String>.
 * @compile/fail/ref=WildcardReturnCaptureIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardReturnCaptureIncompatible.java
 */

import java.util.List;

class WildcardReturnCaptureIncompatible {
    static <T> List<? extends T> wildcard() { return null; }

    List<String> ls = wildcard();
}
