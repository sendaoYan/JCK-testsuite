module mone {
    exports p1;
    exports p2 to mzero;
    exports p3 to mthree;
    requires transitive mfour;
    requires mfive;
}
