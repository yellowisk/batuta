package br.unicamp.ic.mc322.view;

import java.util.Locale;

import br.unicamp.ic.mc322.model.Element;
import br.unicamp.ic.mc322.model.lists.ElementList;
import br.unicamp.ic.mc322.model.lists.NoteList;
import br.unicamp.ic.mc322.model.lists.ShoppingList;
import br.unicamp.ic.mc322.model.lists.TodoList;
import br.unicamp.ic.mc322.strategy.sorting.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ListController extends Controller {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    @FXML
    private HBox boxActions;

    @FXML
    private VBox boxItems;

    @FXML
    private Button btnClearList;

    @FXML
    private Button btnCloseList;

    @FXML
    private Button btnDeleteList;

    @FXML
    private Button btnNewTask;

    @FXML
    private ChoiceBox<String> cbxSort;

    @FXML
    private CheckBox chkListCompleted;

    @FXML
    private Label lblMessage;

    @FXML
    private CheckBox chkToggleSortDir;


    @FXML
    private Label lblTotalCost;

    @FXML
    private TextArea txtListDescription;

    @FXML
    private TextField txtListTitle;

    private MainController main;
    private ElementList<?> list;

    private static String sortName(SortingStrategy<?> strategy) {
        if (strategy instanceof TitleSortingStrategy)
            return "Nome";
        if (strategy instanceof DeadlineSortingStrategy)
            return "Prazo";
        return "Data de criação";
    }

    void setMain(MainController main) {
        this.main = main;
    }

    @FXML
    private void initialize() {
        txtListDescription.textProperty().addListener((obs, old, text) -> {
            if (list == null) return;
            try {
                list.setDesc(text == null ? "" : text.strip());
            } catch (IllegalArgumentException e) {
                showMessage(lblMessage, e.getMessage());
            }
        });
        cbxSort.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (list == null || selected == null) return;

            switch (selected) {
                case "Data de criação" -> list.setCurrSortingStrategy(new DateSortingStrategy());
                case "Nome" -> list.setCurrSortingStrategy(new TitleSortingStrategy());
                case "Prazo" -> {
                    if (list instanceof TodoList<?> toDoList) {
                        toDoList.setCurrSortingStrategy(new DeadlineSortingStrategy());
                    }
                }
            }
            refresh();
        });

        chkToggleSortDir.setOnAction(event -> {
            if (list != null) {
                list.toggleSortOrder();
                refresh();
            }
        });
        txtListTitle.textProperty().addListener((obs, old, text) -> hideMessage(lblMessage));
        txtListTitle.focusedProperty().addListener((obs, was, focused) -> {
            if (!focused && list != null)
                renameList();
        });
    }

    void setList(ElementList<?> list) {
        cbxSort.getItems().clear();
        cbxSort.getItems().addAll("Data de criação", "Nome");
        if (list instanceof TodoList<?>) {
            cbxSort.getItems().add("Prazo");
        }
        
        cbxSort.setValue(sortName(list.getCurrSortingStrategy()));
        chkToggleSortDir.setSelected(list.isDescending());
        this.list = list;
        txtListTitle.setText(list.getTitle());
        txtListDescription.setText(list.getDesc());

        if (list instanceof NoteList<?>) {
            btnNewTask.setText("+ Nova nota");
        } else if (list instanceof ShoppingList) {
            btnNewTask.setText("+ Novo item");
        }

       
        if (list instanceof TodoList<?> toDoList) {
            setShown(chkListCompleted, true);
            chkListCompleted.setSelected(toDoList.isCompleted());
        } else {
            setShown(chkListCompleted, false);
        }

        refresh();
    }

    /* Menor largura em que a fileira de botões cabe sem cortar nada */
    double neededWidth() {
        Insets padding = ((VBox) getRoot()).getPadding();
        return boxActions.minWidth(-1) + padding.getLeft() + padding.getRight();
    }

    void refresh() {
        boxItems.getChildren().clear();
        if (list instanceof ShoppingList shoppingList) {
            showMessage(lblTotalCost, String.format(PT_BR, "Total: R$ %.2f", shoppingList.getTotalCost()));
        } else {
            setShown(lblTotalCost,false);
        }
        for (Element e : list.getSortedElements()) {
            TaskItemController item = window.load("task_item.fxml");
            item.setElement(e);
            item.setOnOpen(() -> openTask(e));
            boxItems.getChildren().add(item.getRoot());
        }
        if (boxItems.getChildren().isEmpty()) {
            Label empty = new Label("Nenhum item ainda");
            empty.getStyleClass().add("font-caption");
            boxItems.getChildren().add(empty);
        }
        main.refresh();
    }

    @FXML
    void onBtnDeleteListClick(ActionEvent event) {
        int n = list.getElements().size();
        if (!list.canBeDeleted() && !window.confirm("Excluir a lista \"" + list.getTitle() + "\"?",
                (n == 1 ? "O item dela também será excluído." : "Os " + n + " itens dela também serão excluídos."),
                "Excluir", "Cancelar"))
            return;

        unlinkNotes(list.getElements());
        window.getHouse().removeList(list);
        main.closeList();
    }

    @FXML
    void onBtnClearListClick(ActionEvent event) {
        if( !window.confirm("Limpar a lista \"" + list.getTitle() + "\"?",
            null,
            "Limpar", "Cancelar")){
                return; 
            }
        unlinkNotes(list.getElements());
        list.clearList();
        refresh();
    }

    @FXML
    void onBtnCloseListClick(ActionEvent event) {
        main.closeList();
    }

    @FXML
    void onBtnNewTaskClick(ActionEvent event) {
        openTask(null);
    }

    void openTask(Element e) {
        TaskController panel = window.load("task_panel.fxml");
        panel.setOwner(this);
        panel.edit(e, list);
        main.showTaskPanel(panel.getRoot());
    }

    void closeTask() {
        main.closeTaskPanel();
    }

    @FXML
    void onChkListCompletedAction(ActionEvent event) {
        if(list instanceof TodoList<?> toDoList){
            toDoList.setCompleted(chkListCompleted.isSelected());
            refresh();
        }

    }

    @FXML
    void onTxtListTitleUpdate(ActionEvent event) {
        renameList();
        boxItems.requestFocus();
    }

    private void renameList() {
        String title = txtListTitle.getText().strip();
        if (title.equals(list.getTitle())) {
            txtListTitle.setText(title);
            return;
        }
        try {
            list.setTitle(title);
            txtListTitle.setText(title);
            main.refresh();
        } catch (IllegalArgumentException e) {
            txtListTitle.setText(list.getTitle());
            showMessage(lblMessage, e.getMessage());
        }
    }

}
