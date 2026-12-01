package br.unicamp.ic.mc322.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TaskController {

    @FXML
    private VBox boxAssociatedNote;

    @FXML
    private HBox boxNextOccurrence;

    @FXML
    private HBox boxRecurrence;

    @FXML
    private Button btnCancel;

    @FXML
    private Button btnCloseTask;

    @FXML
    private Button btnDeleteTask;

    @FXML
    private Button btnSave;

    @FXML
    private Button btnSelectNote;

    @FXML
    private ComboBox<?> cbRecurrence;

    @FXML
    private DatePicker dpDeadline;

    @FXML
    private Label lblCreationDate;

    @FXML
    private Label lblNextOccurrence;

    @FXML
    private Label lblNoteDesc;

    @FXML
    private Label lblNoteTitle;

    @FXML
    private TextArea txtTaskDescription;

    @FXML
    private TextField txtTaskTitle;

    @FXML
    void onBtnCancelClick(ActionEvent event) {

    }

    @FXML
    void onBtnCloseTaskClick(ActionEvent event) {

    }

    @FXML
    void onBtnDeleteTaskClick(ActionEvent event) {

    }

    @FXML
    void onBtnSaveClick(ActionEvent event) {

    }

    @FXML
    void onBtnSelectNoteClick(ActionEvent event) {

    }

}
