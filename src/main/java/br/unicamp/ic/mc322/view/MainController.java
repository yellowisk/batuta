package br.unicamp.ic.mc322.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML
    private VBox boxBuyingLists;

    @FXML
    private VBox boxNoteLists;

    @FXML
    private VBox boxRecurringLists;

    @FXML
    private VBox boxTaskLists;

    @FXML
    private VBox boxWelcome;

    @FXML
    private Button btnNewList;

    @FXML
    private Button btnSwitchHouses;

    @FXML
    private Label lblWelcome;

    @FXML
    private StackPane paneCenter;

    @FXML
    private StackPane paneLeft;

    @FXML
    private SplitPane splitPaneMain;

    @FXML
    private TextField txtHouseTitle;

    @FXML
    void onBtnNewListClick(ActionEvent event) {

    }

    @FXML
    void onBtnSwitchHousesClick(ActionEvent event) {

    }

    @FXML
    void onTxtHouseTitleUpdate(ActionEvent event) {

    }

}
