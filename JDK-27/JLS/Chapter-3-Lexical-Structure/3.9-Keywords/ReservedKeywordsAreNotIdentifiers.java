/*
 * @test
 * @summary JLS 3.9: the 50 reserved keywords (excluding the underscore, which
 *          is tested separately) cannot be used as identifiers.
 * @compile/fail/ref=ReservedKeywordsAreNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReservedKeywordsAreNotIdentifiers.java
 */

public class ReservedKeywordsAreNotIdentifiers {
    int abstract;
    int assert;
    int boolean;
    int break;
    int byte;
    int case;
    int catch;
    int char;
    int class;
    int const;
    int continue;
    int default;
    int do;
    int double;
    int else;
    int enum;
    int extends;
    int final;
    int finally;
    int float;
    int for;
    int goto;
    int if;
    int implements;
    int import;
    int instanceof;
    int int;
    int interface;
    int long;
    int native;
    int new;
    int package;
    int private;
    int protected;
    int public;
    int return;
    int short;
    int static;
    int strictfp;
    int super;
    int switch;
    int synchronized;
    int this;
    int throw;
    int throws;
    int transient;
    int try;
    int void;
    int volatile;
    int while;
}
