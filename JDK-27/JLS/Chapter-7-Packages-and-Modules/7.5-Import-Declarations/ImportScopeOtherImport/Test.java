/*
 * @test
 * @summary JLS 7.5: the scope of names introduced by an import declaration
 *          does not include other import declarations in the same compilation
 *          unit; a second import cannot refer to a simple name introduced by
 *          the first import.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Test.java
 */

import java.util.Map;
import Map.Entry;

class Test {}
