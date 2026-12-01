package br.unicamp.ic.mc322.view;

import br.unicamp.ic.mc322.model.lists.ElementList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ListController extends Controller {

    @FXML
    private VBox boxItems;

    @FXML
    private Button btnClearList;

    @FXML
    private Button btnCloseList;

    @FXML
    private Button btnNewTask;

    @FXML
    private Button btnSort;

    @FXML
    private CheckBox chkListCompleted;

    @FXML
    private Label lblTotalCost;

    @FXML
    private TextArea txtListDescription;

    @FXML
    private TextField txtListTitle;

    private MainController main;
    private ElementList<?> list;

    void setMain(MainController main) {
        this.main = main;
    }

    void setList(ElementList<?> list) {
        this.list = list;
        txtListTitle.setText(list.getTitle());
        txtListDescription.setText(list.getDesc());
    }

    @FXML
    void onBtnClearListClick(ActionEvent event) {

    }

    @FXML
    void onBtnCloseListClick(ActionEvent event) {
        main.closeList();
    }

    @FXML
    void onBtnNewTaskClick(ActionEvent event) {

    }

    @FXML
    void onBtnSortClick(ActionEvent event) {

    }

    @FXML
    void onChkListCompletedAction(ActionEvent event) {

    }

    @FXML
    void onTxtListTitleUpdate(ActionEvent event) {

    }

}
