package br.unicamp.ic.mc322.model.lists;

import br.unicamp.ic.mc322.model.BuyingTask;
import br.unicamp.ic.mc322.model.RecurringTask;
import br.unicamp.ic.mc322.model.Task;
import br.unicamp.ic.mc322.strategy.recurring.WeeklyRecurringStrategy;
import br.unicamp.ic.mc322.strategy.sorting.DeadlineSortingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes TodoList")
public class TodoListTest {

    private TodoList<Task> list;
    private Task payRent;
    private Task payInternet;
    private Task payPower;

    @BeforeEach
    void setUp() {
        list = new TodoList<>("Contas", "Água, luz e aluguel");

        payRent = new Task("Pagar aluguel", LocalDate.of(2026, 12, 5));
        payInternet = new Task("Pagar internet", LocalDate.of(2026, 12, 20));
        payPower = new Task("Pagar luz", LocalDate.of(2026, 12, 10));
    }

    @Nested
    @DisplayName("Conclusão da Lista")
    class CompletionTests {

        @Test
        @DisplayName("Deve começar aberta e poder ser concluída e reaberta")
        void mustStartOpenAndToggleCompletion() {
            assertFalse(list.isCompleted());

            list.setCompleted(true);
            assertTrue(list.isCompleted());

            list.setCompleted(false);
            assertFalse(list.isCompleted());
        }

        @Test
        @DisplayName("Concluir ou reabrir a lista não deve alterar o estado das tarefas")
        void mustNotChangeTasksWhenCompletingList() {
            payRent.setCompleted(true);
            list.addElement(payRent);
            list.addElement(payPower);

            list.setCompleted(true);
            assertTrue(payRent.isCompleted());
            assertFalse(payPower.isCompleted());

            list.setCompleted(false);
            assertTrue(payRent.isCompleted());
            assertFalse(payPower.isCompleted());
        }

        @Test
        @DisplayName("Deve permitir exclusão apenas quando a lista estiver vazia, mesmo concluída")
        void mustAllowDeletionOnlyWhenEmpty() {
            assertTrue(list.canBeDeleted());

            list.addElement(payRent);
            list.setCompleted(true);
            assertFalse(list.canBeDeleted());

            list.clearList();
            assertTrue(list.canBeDeleted());
            assertEquals("Contas", list.getTitle());
        }
    }

    @Nested
    @DisplayName("Ordenação por Prazo")
    class DeadlineSortingTests {

        @Test
        @DisplayName("Deve ordenar do prazo mais próximo ao mais distante, e o contrário ao inverter")
        void mustSortByDeadline() {
            list.addElement(payInternet);
            list.addElement(payRent);
            list.addElement(payPower);
            list.setCurrSortingStrategy(new DeadlineSortingStrategy());

            assertEquals(List.of(payRent, payPower, payInternet), list.getSortedElements());

            list.toggleSortOrder();
            assertEquals(List.of(payInternet, payPower, payRent), list.getSortedElements());
        }

        @Test
        @DisplayName("Deve ordenar por prazo tarefas de tipos diferentes juntas")
        void mustSortTaskSubclassesTogether() {
            Task buyGas = new BuyingTask("Comprar gás", null, LocalDate.of(2026, 12, 7), 120f, 1f, "botijão");
            Task cleanBathroom = new RecurringTask("Limpar o banheiro", null, LocalDate.of(2026, 12, 3),
                    new WeeklyRecurringStrategy());
            list.addElement(payPower);
            list.addElement(buyGas);
            list.addElement(cleanBathroom);
            list.setCurrSortingStrategy(new DeadlineSortingStrategy());

            assertEquals(List.of(cleanBathroom, buyGas, payPower), list.getSortedElements());
        }
    }
}
