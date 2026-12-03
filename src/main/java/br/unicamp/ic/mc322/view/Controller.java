package br.unicamp.ic.mc322.view;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import br.unicamp.ic.mc322.model.Element;
import br.unicamp.ic.mc322.model.Task;
import br.unicamp.ic.mc322.model.lists.ElementList;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;

public abstract class Controller {
    protected MainWindow window;
    private Parent root;

    void init(MainWindow window, Parent root) {
        this.window = window;
        this.root = root;
        setup();
    }

    protected void setup() {
    }

    Parent getRoot() {
        return root;
    }

    protected void close() {
        root.getScene().getWindow().hide();
    }

    protected void showMessage(Label label, String text) {
        label.setText(text);
        label.setVisible(true);
        label.setManaged(true);
    }

    protected void hideMessage(Label label) {
        setShown(label, false);
    }

    protected static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    protected void unlinkNotes(Collection<? extends Element> removed) {
        List<Task> linked = new ArrayList<>();
        for (ElementList<?> list : window.getHouse().getLists()) {
            for (Element e : list.getElements()) {
                if (e instanceof Task task && task.getNote() != null && removed.contains(task.getNote()))
                    linked.add(task);
            }
        }
        linked.forEach(Task::removeNote);
    }
}
