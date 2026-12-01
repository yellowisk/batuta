package br.unicamp.ic.mc322.view;

import java.time.format.DateTimeFormatter;

import br.unicamp.ic.mc322.model.Element;
import br.unicamp.ic.mc322.model.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TaskItemController extends Controller {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private VBox boxText;

    @FXML
    private CheckBox chkCompleted;

    @FXML
    private CheckBox chkStarTask;

    @FXML
    private Label lblDetail;

    @FXML
    private Label lblTitle;

    @FXML
    private HBox onCardClick;

    private Element element;

    void setElement(Element element) {
        this.element = element;
        lblTitle.setText(element.getTitle());

        if (element instanceof Task task) {
            chkCompleted.setSelected(task.isCompleted());
            chkStarTask.setSelected(task.isStarred());
            showMessage(lblDetail, "Prazo: " + task.getDeadline().format(DATE_FORMAT));
        } else {
            // Nota não tem prazo, nem pode ser concluída ou ganhar estrela
            hide(chkCompleted);
            hide(chkStarTask);
            if (element.getDesc() != null)
                showMessage(lblDetail, element.getDesc().replace("\n", " "));
        }
    }

    @FXML
    void onChkCompletedCheck(ActionEvent event) {

    }

    @FXML
    void onChkStarTaskCheck(ActionEvent event) {

    }

    void setOnOpen(Runnable open) {
        onCardClick.setOnMouseClicked(e -> {
            if (!chkCompleted.isHover() && !chkStarTask.isHover())
                open.run();
        });
    }

    private static void hide(CheckBox box) {
        box.setVisible(false);
        box.setManaged(false);
    }

}
