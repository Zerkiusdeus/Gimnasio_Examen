package cl.duoc.gimnasiogriego;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Carga la interfaz visual (FXML) y abre la ventana principal del sistema
public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/gimnasiogriego/view/main-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Gimnasio Griego — Registro de socios");
        stage.show();
    }
}
