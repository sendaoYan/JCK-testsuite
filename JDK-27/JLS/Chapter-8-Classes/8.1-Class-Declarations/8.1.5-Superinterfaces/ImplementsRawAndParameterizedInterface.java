/*
 * @test
 * @summary JLS 8.1.5: a class may not have two direct superinterface types
 *          which are a parameterization of a generic interface and a raw type
 *          naming that same generic interface.
 * @compile/fail/ref=ImplementsRawAndParameterizedInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplementsRawAndParameterizedInterface.java
 */
interface RawOrParam<T> {}

class RawOrParamBase implements RawOrParam {}

class ImplementsRawAndParameterizedInterface extends RawOrParamBase implements RawOrParam<String> {
    // error: cannot inherit different arguments for RawOrParam
}
