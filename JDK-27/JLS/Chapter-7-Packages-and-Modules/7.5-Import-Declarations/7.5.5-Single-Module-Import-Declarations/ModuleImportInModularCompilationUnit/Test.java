/*
 * @test
 * @summary JLS 7.5.5 Example 7.5.5-2: import declarations may appear before a
 *          module declaration in a modular compilation unit, making simple
 *          names of imported types available in uses and provides directives;
 *          a module may import itself so its own exported types are available
 *          by simple name in its module declaration.
 * @compile m/module-info.java m/p/C.java m/p/MyDriver.java
 */
