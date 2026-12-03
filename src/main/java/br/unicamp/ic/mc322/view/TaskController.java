package br.unicamp.ic.mc322.view;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.unicamp.ic.mc322.model.BuyingTask;
import br.unicamp.ic.mc322.model.Element;
import br.unicamp.ic.mc322.model.Note;
import br.unicamp.ic.mc322.model.RecurringTask;
import br.unicamp.ic.mc322.model.Task;
import br.unicamp.ic.mc322.model.lists.CleaningRoutineList;
import br.unicamp.ic.mc322.model.lists.ElementList;
import br.unicamp.ic.mc322.model.lists.NoteList;
import br.unicamp.ic.mc322.model.lists.ShoppingList;
import br.unicamp.ic.mc322.strategy.recurring.IntervalRecurringStrategy;
import br.unicamp.ic.mc322.strategy.recurring.MonthlyRecurringStrategy;
import br.unicamp.ic.mc322.strategy.recurring.RecurringStrategy;
import br.unicamp.ic.mc322.strategy.recurring.WeeklyRecurringStrategy;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.util.converter.LocalDateStringConverter;

public class TaskController extends Controller {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DecimalFormat QUANTITY_FORMAT = new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(PT_BR));
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter WEEKDAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE dd/MM/yyyy", PT_BR);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final String WEEKLY = "Semanal";
    private static final String MONTHLY = "Mensal";
    private static final String INTERVAL = "A cada N dias";
    private static final int NEXT_OCCURRENCES = 5;

    @FXML
    private HBox boxAssociatedNote;

    @FXML
    private HBox boxCreationDate;

    @FXML
    private HBox boxDeadline;

    @FXML
    private HBox boxInterval;

    @FXML
    private VBox boxNextOccurrence;

    @FXML
    private VBox boxReminder;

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
    private ComboBox<String> cbRecurrence;

    @FXML
    private DatePicker dpDeadline;

    @FXML
    private Label lblCreationDate;

    @FXML
    private Label lblHeader;

    @FXML
    private Label lblMessage;

    @FXML
    private FlowPane paneNextOccurrences;

    @FXML
    private TextField txtInterval;

    @FXML
    private Label lblNoteDesc;

    @FXML
    private Label lblNoteTitle;

    @FXML
    private TextArea txtTaskDescription;

    @FXML
    private TextField txtTaskTitle;

    @FXML
    private VBox boxBuying;

    @FXML
    private TextField txtCost;

    @FXML
    private TextField txtQuantity;

    @FXML
    private TextField txtUnit;

    @FXML
    private Label lblTotalCost;

    private ListController owner;
    private ElementList<?> list;
    private Element element;
    private Note selectedNote;

    @FXML
    private void initialize() {
        dpDeadline.setEditable(false);

        dpDeadline.setConverter(new LocalDateStringConverter(DATE_FORMAT, DATE_FORMAT));
        cbRecurrence.getItems().setAll(WEEKLY, MONTHLY, INTERVAL);
        cbRecurrence.setValue(WEEKLY);

        txtTaskTitle.textProperty().addListener((obs, old, text) -> hideMessage(lblMessage));
        txtInterval.textProperty().addListener((obs, old, text) -> {
            hideMessage(lblMessage);
            updateNextOccurrences();
        });
        dpDeadline.valueProperty().addListener((obs, old, date) -> updateNextOccurrences());
        cbRecurrence.valueProperty().addListener((obs, old, type) -> {
            setShown(boxInterval, INTERVAL.equals(type));
            updateNextOccurrences();
        });

        txtCost.textProperty().addListener((obs, old, text) -> {
            hideMessage(lblMessage);
            updateTotalCost();
        });
        txtQuantity.textProperty().addListener((obs, old, text) -> {
            hideMessage(lblMessage);
            updateTotalCost();
        });
        txtUnit.textProperty().addListener((obs, old, text) -> hideMessage(lblMessage));
    }

    void setOwner(ListController owner) {
        this.owner = owner;
    }

    void edit(Element element, ElementList<?> list) {
        this.element = element;
        this.list = list;

        boolean isTask = !(list instanceof NoteList<?>);
        boolean isRecurring = list instanceof CleaningRoutineList;
        boolean isBuying = list instanceof ShoppingList;
        lblHeader.setText(header());
        txtTaskTitle.setPromptText(isTask ? "Título da tarefa" : "Título da nota");
        txtTaskDescription.setPromptText(isTask ? "Descrição da tarefa..." : "Descrição da nota...");
        setShown(boxDeadline, isTask);
        setShown(boxRecurrence, isRecurring);
        setShown(boxNextOccurrence, isRecurring);
        setShown(boxBuying, isBuying);
        setShown(boxCreationDate, element != null);
        setShown(btnDeleteTask, element != null);
        setShown(boxReminder, isTask);

        if (element == null) {
            dpDeadline.setValue(LocalDate.now());
            selectedNote = null;
            if (isBuying) {
                txtCost.setText("0,00");
                txtQuantity.setText("1");
                txtUnit.setText("un");
            }
        } else {
            txtTaskTitle.setText(element.getTitle());
            txtTaskDescription.setText(element.getDesc() == null ? "" : element.getDesc());
            lblCreationDate.setText(element.getCreationDate().format(DATE_TIME_FORMAT));
            if (element instanceof Task task) {
                dpDeadline.setValue(task.getDeadline());
                selectedNote = task.getNote();
            }
            if (element instanceof RecurringTask task)
                showStrategy(task.getCurrRecurringStrategy());
            if (element instanceof BuyingTask buying) {
                txtCost.setText(String.format(PT_BR, "%.2f", buying.getCost()));
                txtQuantity.setText(QUANTITY_FORMAT.format(buying.getQuantity()));
                txtUnit.setText(buying.getUnit());
            }
        }
        updateAssociatedNote();
        updateTotalCost();
        updateNextOccurrences();
    }

    @FXML
    void onBtnCancelClick(ActionEvent event) {
        owner.closeTask();
    }

    @FXML
    void onBtnCloseTaskClick(ActionEvent event) {
        owner.closeTask();
    }

    @FXML
    void onBtnDeleteTaskClick(ActionEvent event) {
        if (!window.confirm("Excluir \"" + element.getTitle() + "\"?", "Isso não pode ser desfeito.",
                "Excluir", "Cancelar"))
            return;

        if (element instanceof Note note)
            unlinkNotes(List.of(note));
        list.removeElement(list.getSortedElements().indexOf(element));
        owner.refresh();
        owner.closeTask();
    }

    @FXML
    void onBtnSaveClick(ActionEvent event) {
        Element draft;
        try {
            draft = newElement(txtTaskTitle.getText().strip(), txtTaskDescription.getText().strip());
        } catch (IllegalArgumentException e) {
            showMessage(lblMessage, e.getMessage());
            return;
        }

        if (element == null)
            add(draft);
        else
            copy(draft, element);
        owner.refresh();
        owner.closeTask();
    }

    static void offerNextOccurrence(MainWindow window, RecurringTask task) {
        LocalDate next = task.getCurrRecurringStrategy().getNextOccurrence(task.getDeadline());
        if (window.confirm("Avançar para a próxima ocorrência?",
                "\"" + task.getTitle() + "\" volta a ficar pendente, com prazo em " + next.format(DATE_FORMAT) + ".",
                "Avançar", "Agora não"))
            task.advanceToNextOccurrence();
    }

    private String header() {
        if (list instanceof NoteList<?>)
            return element == null ? "Nova nota" : "Nota";
        if (list instanceof CleaningRoutineList)
            return element == null ? "Nova tarefa recorrente" : "Tarefa recorrente";
        if (list instanceof ShoppingList)
            return element == null ? "Novo item de compra" : "Item de compra";
        return element == null ? "Nova tarefa" : "Tarefa";
    }

    private Element newElement(String title, String desc) {
        if (list instanceof NoteList<?>)
            return new Note(title, desc);

        LocalDate deadline = dpDeadline.getValue();
        Task task = new Task(title, desc, deadline);
        if (list instanceof CleaningRoutineList)
            task = new RecurringTask(title, desc, deadline, strategy());
        if (list instanceof ShoppingList) {
            float cost = parseFloat(txtCost.getText(), "O custo unitário deve ser um número válido.");
            float quantity = parseFloat(txtQuantity.getText(), "A quantidade deve ser um número válido.");
            String unit = txtUnit.getText() == null ? "" : txtUnit.getText().strip();
            task = new BuyingTask(title, desc, deadline, cost, quantity, unit);
        }

        if (selectedNote != null)
            task.addNote(selectedNote);
        return task;
    }

    @SuppressWarnings("unchecked")
    private void add(Element draft) {
        ((ElementList<Element>) list).addElement(draft);
    }

    private void copy(Element draft, Element target) {
        target.setTitle(draft.getTitle());
        target.setDesc(draft.getDesc());
        if (target instanceof Task task && draft instanceof Task d) {
            task.setDeadline(d.getDeadline());
            if (d.getNote() != null)
                task.addNote(d.getNote());
            else
                task.removeNote();
        }
        if (target instanceof RecurringTask task && draft instanceof RecurringTask d)
            task.setCurrRecurringStrategy(d.getCurrRecurringStrategy());
        if (target instanceof BuyingTask task && draft instanceof BuyingTask d) {
            task.setCost(d.getCost());
            task.setQuantity(d.getQuantity());
            task.setUnit(d.getUnit());
        }
    }

    private RecurringStrategy strategy() {
        String type = cbRecurrence.getValue();
        if (MONTHLY.equals(type))
            return new MonthlyRecurringStrategy();
        if (INTERVAL.equals(type)) {
            int days;
            try {
                days = Integer.parseInt(txtInterval.getText().strip());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("O número de dias deve ser um número inteiro.");
            }
            return new IntervalRecurringStrategy(days);
        }
        return new WeeklyRecurringStrategy();
    }

    private void showStrategy(RecurringStrategy strategy) {
        if (strategy instanceof MonthlyRecurringStrategy) {
            cbRecurrence.setValue(MONTHLY);
        } else if (strategy instanceof IntervalRecurringStrategy interval) {
            cbRecurrence.setValue(INTERVAL);
            txtInterval.setText(String.valueOf(interval.getIntervalDays()));
        } else {
            cbRecurrence.setValue(WEEKLY);
        }
    }

    private void updateNextOccurrences() {
        if (!(list instanceof CleaningRoutineList))
            return;
        paneNextOccurrences.getChildren().clear();

        List<LocalDate> dates;
        try {
            dates = strategy().getNextOccurrences(dpDeadline.getValue(), NEXT_OCCURRENCES);
        } catch (IllegalArgumentException e) {
            Label hint = new Label("Preencha a recorrência para ver as datas");
            hint.getStyleClass().add("font-caption");
            paneNextOccurrences.getChildren().add(hint);
            return;
        }
        for (LocalDate date : dates) {
            Label chip = new Label(date.format(WEEKDAY_FORMAT));
            chip.getStyleClass().add(paneNextOccurrences.getChildren().isEmpty() ? "date-chip-next" : "date-chip");
            paneNextOccurrences.getChildren().add(chip);
        }
    }

    private void updateTotalCost() {
        if (!(list instanceof ShoppingList))
            return;
        try {
            float cost = parseFloat(txtCost.getText(), "O custo deve ser um número válido.");
            float quantity = parseFloat(txtQuantity.getText(), "A quantidade deve ser um número válido.");
            if (cost < 0 || quantity <= 0) {
                lblTotalCost.setText("R$ --");
                return;
            }
            lblTotalCost.setText(String.format(PT_BR, "R$ %.2f", cost * quantity));
        } catch (IllegalArgumentException e) {
            lblTotalCost.setText("R$ --");
        }
    }

    private float parseFloat(String raw, String errorMessage) {
        if (raw == null || raw.isBlank())
            throw new IllegalArgumentException(errorMessage);
        try {
            return Float.parseFloat(raw.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    @FXML
    void onBtnSelectNoteClick(ActionEvent event) {
        hideMessage(lblMessage);
        List<Note> notes = availableNotes();
        if (notes.isEmpty()) {
            showMessage(lblMessage, "Não há notas cadastradas para associar.");
            return;
        }

        Note initial = (selectedNote != null && notes.contains(selectedNote)) ? selectedNote : notes.get(0);
        ChoiceDialog<Note> dialog = new ChoiceDialog<>(initial, notes);
        dialog.initOwner(getRoot().getScene().getWindow());
        dialog.setTitle("Batuta");
        dialog.setHeaderText("Selecionar nota associada");
        dialog.setContentText("Nota:");

        @SuppressWarnings("unchecked")
        ComboBox<Note> combo = (ComboBox<Note>) dialog.getDialogPane().lookup(".combo-box");
        if (combo != null) {
            combo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Note n) {
                    return n == null ? "" : n.getTitle();
                }

                @Override
                public Note fromString(String s) {
                    return null;
                }
            });
        }

        dialog.showAndWait().ifPresent(note -> {
            selectedNote = note;
            updateAssociatedNote();
        });
    }

    @FXML
    void onBtnRemoveNoteClick(ActionEvent event) {
        selectedNote = null;
        updateAssociatedNote();
    }

    private List<Note> availableNotes() {
        List<Note> notes = new ArrayList<>();
        for (ElementList<?> elementList : window.getHouse().getLists()) {
            if (elementList instanceof NoteList<?> noteList) {
                notes.addAll(noteList.getElements());
            }
        }
        return notes;
    }

    private void updateAssociatedNote() {
        boolean hasNote = (selectedNote != null);
        setShown(boxAssociatedNote, hasNote);
        btnSelectNote.setText(hasNote ? "Trocar" : "Selecionar");
        if (hasNote) {
            lblNoteTitle.setText(selectedNote.getTitle());
            String desc = selectedNote.getDesc();
            boolean hasDesc = desc != null && !desc.isBlank();
            setShown(lblNoteDesc, hasDesc);
            if (hasDesc)
                lblNoteDesc.setText(desc);
        }
    }
}
