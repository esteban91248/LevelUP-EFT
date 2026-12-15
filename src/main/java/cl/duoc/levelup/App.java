package cl.duoc.levelup;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class App extends Application {


    public static final String CSS = App.class.getResource("view/estilos.css").toExternalForm();

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/principal.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(CSS);
        stage.setTitle("LevelUp — Tienda de juegos");
        stage.setScene(scene);
        stage.show();
    }
}
