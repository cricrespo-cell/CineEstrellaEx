module tobal.cl.cineestrellaex {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports tobal.cl.cineestrellaex to javafx.graphics;
    opens tobal.cl.cineestrellaex to javafx.fxml;
    exports tobal.cl.cineestrellaex.Controller to javafx.graphics;
    opens tobal.cl.cineestrellaex.Controller to javafx.fxml;
}