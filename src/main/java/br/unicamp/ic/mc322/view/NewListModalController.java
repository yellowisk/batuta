package br.unicamp.ic.mc322.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class NewListModalController {

    @FXML
    private Button btnCreate;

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

    @FXML
    void onBtnCreateClick(ActionEvent event) {

    }

}
