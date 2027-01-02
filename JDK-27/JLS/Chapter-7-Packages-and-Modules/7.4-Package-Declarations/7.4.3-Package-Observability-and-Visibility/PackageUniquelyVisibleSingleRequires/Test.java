/*
 * @test
 * @summary JLS 7.4.3: a package declared in a module read by the current
 *          module is uniquely visible when only one module exports it, so a
 *          type-import-on-demand declaration naming that package is legal
 *          (JLS 7.5.2).
 * @build m1/* m3/*
 * @run main m3/q.C
 */
