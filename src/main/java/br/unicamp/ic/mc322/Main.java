package br.unicamp.ic.mc322;

import br.unicamp.ic.mc322.view.MainWindow;
import javafx.application.Application;

public class Main {
    private Main() {
    }

    /* Se a classe do main estender Application, o Java exige o
    JavaFX no module path e falha ao rodar pela IDE ou pelo .jar */
    public static void main(String[] args) {
        Application.launch(MainWindow.class, args);
    }
}
