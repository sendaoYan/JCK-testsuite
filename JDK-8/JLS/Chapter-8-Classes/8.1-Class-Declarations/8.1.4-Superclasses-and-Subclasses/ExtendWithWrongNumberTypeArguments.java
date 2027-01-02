/*
 * @test
 * @summary JLS 8.1.4 (Java SE 8): if the ClassType in an extends clause has type
 *          arguments, it must denote a well-formed parameterized type; here
 *          ArrayList takes one type argument, not two.
 * @compile/fail/ref=ExtendWithWrongNumberTypeArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendWithWrongNumberTypeArguments.java
 */
class ExtendWithWrongNumberTypeArguments extends java.util.ArrayList<String, Integer> { }
