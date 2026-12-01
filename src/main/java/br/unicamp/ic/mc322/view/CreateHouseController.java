package br.unicamp.ic.mc322.view;

import br.unicamp.ic.mc322.exception.SaveWriteException;
import br.unicamp.ic.mc322.model.House;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class CreateHouseController extends Controller {

    @FXML
    private Button btnBack;

    @FXML
    private Button btnConfirmCreateHouse;

    @FXML
    private TextField txtHouseName;

    @FXML
    private Label lblMessage;

    @FXML
    private Label lblOverwrite;

    @FXML
    private void initialize() {
        /* Some com o aviso assim que a pessoa volta a digitar */
        txtHouseName.textProperty().addListener((obs, old, text) -> hideMessage(lblMessage));
    }

    @Override
    protected void setup() {
        if (window.getPersistence().saveExists()) {
            showMessage(lblOverwrite, "Já existe uma casa salva. Criar uma nova vai substituí-la.");
        }
    }

    @FXML
    void onBtnBackClick(ActionEvent event) {
        window.showStart();
    }

    @FXML
    void onBtnConfirmCreateHouseClick(ActionEvent event) {
        House house;
        try {
            house = new House(txtHouseName.getText().strip());
        } catch (IllegalArgumentException e) {
            showMessage(lblMessage, e.getMessage());
            txtHouseName.requestFocus();
            return;
        }
        try {
            window.createHouse(house);
        } catch (SaveWriteException e) {
            showMessage(lblMessage, e.getMessage());
        }
    }

}
