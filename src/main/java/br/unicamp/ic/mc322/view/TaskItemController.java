package br.unicamp.ic.mc322.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TaskItemController {

    @FXML
    private VBox boxText;

    @FXML
    private CheckBox chkCompleted;

    @FXML
    private CheckBox chkStarTask;

    @FXML
    private Label lblTitle;

    @FXML
    private HBox onCardClick;

    @FXML
    void onChkCompletedCheck(ActionEvent event) {

    }

    @FXML
    void onChkStarTaskCheck(ActionEvent event) {

    }

}
