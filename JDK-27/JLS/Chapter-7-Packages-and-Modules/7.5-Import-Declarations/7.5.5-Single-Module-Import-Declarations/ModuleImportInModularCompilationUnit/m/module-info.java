import module java.sql;
import module m;

module m {
    requires java.sql;
    exports p;
    uses C;
    provides Driver with MyDriver;
}
