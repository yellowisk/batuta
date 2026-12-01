package br.unicamp.ic.mc322.view;

import javafx.scene.control.Label;

public abstract class Controller {
    protected MainWindow window;

    void setWindow(MainWindow window) {
        this.window = window;
        setup();
    }

    protected void setup() {
    }

    protected void showMessage(Label label, String text) {
        label.setText(text);
        label.setVisible(true);
        label.setManaged(true);
    }

    protected void hideMessage(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }
}
