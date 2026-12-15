module LevelUP.EFT {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports cl.duoc.levelup to javafx.graphics;
    opens cl.duoc.levelup.controller to javafx.fxml;
}