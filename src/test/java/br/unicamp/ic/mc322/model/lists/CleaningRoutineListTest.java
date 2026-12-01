package br.unicamp.ic.mc322.model.lists;

import br.unicamp.ic.mc322.model.RecurringTask;
import br.unicamp.ic.mc322.strategy.recurring.IntervalRecurringStrategy;
import br.unicamp.ic.mc322.strategy.recurring.MonthlyRecurringStrategy;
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

@DisplayName("Testes CleaningRoutineList")
public class CleaningRoutineListTest {

    private CleaningRoutineList routine;
    private RecurringTask sweep;
    private RecurringTask trash;
    private RecurringTask fridge;

    @BeforeEach
    void setUp() {
        routine = new CleaningRoutineList("Limpeza semanal", "Rodízio entre os moradores");

        sweep = new RecurringTask("Varrer a sala", null, LocalDate.of(2026, 12, 2), new WeeklyRecurringStrategy());
        trash = new RecurringTask("Tirar o lixo", null, LocalDate.of(2026, 12, 3), new IntervalRecurringStrategy(2));
        fridge = new RecurringTask("Limpar a geladeira", null, LocalDate.of(2026, 12, 15),
                new MonthlyRecurringStrategy());
    }

    @Nested
    @DisplayName("Rotina e Ordenação por Prazo")
    class RoutineTests {

        @Test
        @DisplayName("Deve ordenar as tarefas recorrentes pelo prazo da próxima ocorrência")
        void mustSortByNextOccurrence() {
            routine.addElement(fridge);
            routine.addElement(trash);
            routine.addElement(sweep);
            routine.setCurrSortingStrategy(new DeadlineSortingStrategy());

            assertEquals(List.of(sweep, trash, fridge), routine.getSortedElements());
        }

        @Test
        @DisplayName("Ao avançar uma tarefa para a próxima ocorrência, a ordem por prazo deve se atualizar")
        void mustReorderAfterAdvancingTask() {
            routine.addElement(sweep);
            routine.addElement(trash);
            routine.addElement(fridge);
            routine.setCurrSortingStrategy(new DeadlineSortingStrategy());

            sweep.setCompleted(true);
            sweep.advanceToNextOccurrence();

            assertEquals(List.of(trash, sweep, fridge), routine.getSortedElements());
            assertFalse(sweep.isCompleted());
        }

        @Test
        @DisplayName("Concluir a rotina não deve alterar as tarefas, e limpar deve manter título e descrição")
        void mustKeepTasksWhenCompletingAndKeepTitleWhenClearing() {
            trash.setCompleted(true);
            routine.addElement(sweep);
            routine.addElement(trash);

            routine.setCompleted(true);
            assertTrue(routine.isCompleted());
            assertFalse(sweep.isCompleted());
            assertTrue(trash.isCompleted());
            assertFalse(routine.canBeDeleted());

            routine.clearList();
            assertTrue(routine.canBeDeleted());
            assertEquals("Limpeza semanal", routine.getTitle());
            assertEquals("Rodízio entre os moradores", routine.getDesc());
        }
    }
}
