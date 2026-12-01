package br.unicamp.ic.mc322.view;

import java.time.format.DateTimeFormatter;

import br.unicamp.ic.mc322.exception.SaveReadException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class StartController extends Controller {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    @FXML
    private Button btnCreateNewHouse;

    @FXML
    private Button btnExit;

    @FXML
    private Button btnLoadHouseFromFile;

    @FXML
    private Label lblLastSave;

    @FXML
    private Label lblMessage;

    @Override
    protected void setup() {
        window.getPersistence().lastSaveDate().ifPresentOrElse(
                date -> lblLastSave.setText("Último save: " + date.format(DATE_FORMAT)),
                () -> lblLastSave.setText("Nenhuma casa salva ainda"));
    }

    @FXML
    void onBtnCreateNewHouse(ActionEvent event) {
        window.showCreateHouse();
    }

    @FXML
    void onBtnExitClick(ActionEvent event) {
        window.exit();
    }

    @FXML
    void onBtnLoadHouseFromFile(ActionEvent event) {
        if (!window.getPersistence().saveExists()) {
            showMessage(lblMessage, "Não tem nada salvo! Crie uma casa primeiro.");
            return;
        }
        try {
            window.loadHouse();
        } catch (SaveReadException e) {
            showMessage(lblMessage, e.getMessage());
        }
    }

}
