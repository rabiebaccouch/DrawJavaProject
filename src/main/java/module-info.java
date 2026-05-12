module drawfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens app        to javafx.graphics;
    opens controller to javafx.fxml;
    opens model      to javafx.base;
    opens factory    to javafx.fxml;
    opens command    to javafx.fxml;
    opens strategy   to javafx.fxml;
    opens singleton  to javafx.fxml;
    opens dao        to javafx.fxml;
    opens util       to javafx.fxml;
}
