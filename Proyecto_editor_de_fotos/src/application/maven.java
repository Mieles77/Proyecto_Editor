package application;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

public class maven extends Application {


    
    @Override
    public void start(Stage primaryStage) {

        //CREAR LA ESCENA
        try {
            //CONECTAR EL FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("interface.fxml"));

            //CARGAR LA ESCENA
            Scene scene = new Scene(loader.load());

            //CARGAR CSS
            scene.getStylesheets().add(getClass().getResource("estilo.css").toExternalForm());

            //CARGAR LA VENTANA
            primaryStage.setScene(scene);
            primaryStage.setTitle("Maven JavaFX Application");
            primaryStage.show();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
