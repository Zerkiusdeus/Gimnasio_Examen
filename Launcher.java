package cl.duoc.gimnasiogriego;

import javafx.application.Application;

// Clase de arranque separada de App para evitar errores de módulos de JavaFX en Java 21
public class Launcher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
