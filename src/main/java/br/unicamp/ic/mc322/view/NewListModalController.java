package br.unicamp.ic.mc322.view;

import java.util.Optional;

import br.unicamp.ic.mc322.model.Note;
import br.unicamp.ic.mc322.model.Task;
import br.unicamp.ic.mc322.model.lists.CleaningRoutineList;
import br.unicamp.ic.mc322.model.lists.ElementList;
import br.unicamp.ic.mc322.model.lists.NoteList;
import br.unicamp.ic.mc322.model.lists.ShoppingList;
import br.unicamp.ic.mc322.model.lists.TodoList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;

public class NewListModalController extends Controller {

    @FXML
    private Button btnCreate;

    @FXML
    private Label lblMessage;

    @FXML
    private RadioButton rbBuying;

    @FXML
    private RadioButton rbNote;

    @FXML
    private RadioButton rbRecurring;

    @FXML
    private RadioButton rbTask;

    @FXML
    private ToggleGroup tgListType;

    @FXML
    private TextArea txtListDescription;

    @FXML
    private TextField txtListName;

    private ElementList<?> created;

    @FXML
    private void initialize() {
        txtListName.textProperty().addListener((obs, old, text) -> hideMessage(lblMessage));
    }

    Optional<ElementList<?>> getCreated() {
        return Optional.ofNullable(created);
    }

    @FXML
    void onBtnCreateClick(ActionEvent event) {
        ElementList<?> list;
        try {
            list = newList(txtListName.getText().strip(), txtListDescription.getText().strip());
        } catch (IllegalArgumentException e) {
            showMessage(lblMessage, e.getMessage());
            txtListName.requestFocus();
            return;
        }
        window.getHouse().addList(list);
        created = list;
        close();
    }

    private ElementList<?> newList(String title, String desc) {
        Toggle type = tgListType.getSelectedToggle();
        if (type == rbRecurring)
            return new CleaningRoutineList(title, desc);
        else if (type == rbBuying)
            return new ShoppingList(title, desc);
        else if (type == rbNote)
            return new NoteList<Note>(title, desc);

        return new TodoList<Task>(title, desc);
    }

}
