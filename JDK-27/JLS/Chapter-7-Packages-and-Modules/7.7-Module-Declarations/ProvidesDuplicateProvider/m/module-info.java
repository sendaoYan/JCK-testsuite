module m {
    exports p;
    uses p.S;
    provides p.S with p.P, p.P;
}
