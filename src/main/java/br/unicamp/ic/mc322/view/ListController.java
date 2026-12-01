package br.unicamp.ic.mc322.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ListController {

    @FXML
    private VBox boxItems;

    @FXML
    private Button btnClearList;

    @FXML
    private Button btnCloseList;

    @FXML
    private Button btnNewTask;

    @FXML
    private ChoiceBox<?> cbxSort;

    @FXML
    private CheckBox chkListCompleted;

    @FXML
    private CheckBox chkToggleSortDir;
    // TODO: add custom arrow icon for the checkbox

    @FXML
    private Label lblTotalCost;

    @FXML
    private TextArea txtListDescription;

    @FXML
    private TextField txtListTitle;

    @FXML
    void onBtnClearListClick(ActionEvent event) {

    }

    @FXML
    void onBtnCloseListClick(ActionEvent event) {

    }

    @FXML
    void onBtnNewTaskClick(ActionEvent event) {

    }

    @FXML
    void onChkListCompletedAction(ActionEvent event) {

    }

    @FXML
    void onTxtListTitleUpdate(ActionEvent event) {

    }

}
