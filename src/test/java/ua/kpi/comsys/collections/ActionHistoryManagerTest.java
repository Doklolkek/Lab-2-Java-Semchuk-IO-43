package ua.kpi.comsys.collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ActionHistoryManager")
class ActionHistoryManagerTest {

    private ActionHistoryManager manager;

    @Nested
    @DisplayName("Конструктор")
    class ConstructorTests {

        @Test
        @DisplayName("успішне створення з позитивною ємністю")
        void createsWithValidCapacity() {
            ActionHistoryManager m = new ActionHistoryManager(5);
            assertEquals(0, m.getHistorySize());
            assertTrue(m.getHistory().isEmpty());
            assertNull(m.peekRecentAction());
            assertNull(m.undo());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100})
        @DisplayName("кидає IllegalArgumentException при maxCapacity <= 0")
        void throwsOnNonPositiveCapacity(int capacity) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new ActionHistoryManager(capacity)
            );
            assertEquals("maxCapacity must be greater than 0", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("performAction")
    class PerformActionTests {

        @BeforeEach
        void setUp() {
            manager = new ActionHistoryManager(3);
        }

        @Test
        @DisplayName("додає дію на початок історії")
        void addsActionToFront() {
            manager.performAction("open");
            assertEquals(1, manager.getHistorySize());
            assertEquals("open", manager.peekRecentAction());
            assertEquals(List.of("open"), manager.getHistory());
        }

        @Test
        @DisplayName("зберігає порядок LIFO для кількох дій")
        void maintainsLIFOOrder() {
            manager.performAction("first");
            manager.performAction("second");
            manager.performAction("third");

            assertEquals(List.of("third", "second", "first"), manager.getHistory());
            assertEquals("third", manager.peekRecentAction());
        }

        @Test
        @DisplayName("автоматично видаляє найстарішу дію при перевищенні ємності")
        void removesOldestWhenCapacityExceeded() {
            manager.performAction("a");
            manager.performAction("b");
            manager.performAction("c");
            assertEquals(3, manager.getHistorySize());

            manager.performAction("d");
            assertEquals(3, manager.getHistorySize());
            assertEquals(List.of("d", "c", "b"), manager.getHistory());
            assertFalse(manager.getHistory().contains("a"));
        }

        @Test
        @DisplayName("кидає IllegalArgumentException при null")
        void throwsOnNullAction() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.performAction(null)
            );
            assertEquals("Action cannot be null or blank", ex.getMessage());
            assertEquals(0, manager.getHistorySize());
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   ", "\t", "\n"})
        @DisplayName("кидає IllegalArgumentException при порожньому рядку")
        void throwsOnBlankAction(String blank) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.performAction(blank)
            );
            assertEquals("Action cannot be null or blank", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("undo")
    class UndoTests {

        @BeforeEach
        void setUp() {
            manager = new ActionHistoryManager(5);
            manager.performAction("a");
            manager.performAction("b");
            manager.performAction("c");
        }

        @Test
        @DisplayName("видаляє та повертає найновішу дію")
        void removesAndReturnsMostRecent() {
            assertEquals("c", manager.undo());
            assertEquals(2, manager.getHistorySize());
            assertEquals(List.of("b", "a"), manager.getHistory());
        }

        @Test
        @DisplayName("повертає null, якщо історія порожня")
        void returnsNullWhenEmpty() {
            manager.clear();
            assertNull(manager.undo());
            assertEquals(0, manager.getHistorySize());
        }

        @Test
        @DisplayName("послідовні undo працюють коректно")
        void successiveUndos() {
            assertEquals("c", manager.undo());
            assertEquals("b", manager.undo());
            assertEquals("a", manager.undo());
            assertNull(manager.undo());
        }
    }

    @Nested
    @DisplayName("peekRecentAction")
    class PeekTests {

        @BeforeEach
        void setUp() {
            manager = new ActionHistoryManager(3);
        }

        @Test
        @DisplayName("повертає найновішу дію без видалення")
        void returnsWithoutRemoving() {
            manager.performAction("x");
            manager.performAction("y");

            assertEquals("y", manager.peekRecentAction());
            assertEquals(2, manager.getHistorySize());
            assertEquals(List.of("y", "x"), manager.getHistory());
        }

        @Test
        @DisplayName("повертає null, якщо історія порожня")
        void returnsNullWhenEmpty() {
            assertNull(manager.peekRecentAction());
        }
    }

    @Nested
    @DisplayName("getHistory")
    class GetHistoryTests {

        @BeforeEach
        void setUp() {
            manager = new ActionHistoryManager(4);
        }

        @Test
        @DisplayName("повертає список від найновішої до найстарішої")
        void returnsNewestToOldest() {
            manager.performAction("1");
            manager.performAction("2");
            manager.performAction("3");

            assertEquals(List.of("3", "2", "1"), manager.getHistory());
        }

        @Test
        @DisplayName("повертає порожній список, якщо історія порожня")
        void returnsEmptyListWhenEmpty() {
            List<String> history = manager.getHistory();
            assertNotNull(history);
            assertTrue(history.isEmpty());
        }

        @Test
        @DisplayName("модифікація повернутого списку не змінює внутрішній стан")
        void returnedListIsIndependent() {
            manager.performAction("a");
            manager.performAction("b");

            List<String> snapshot = manager.getHistory();
            snapshot.add("hack");
            snapshot.clear();

            assertEquals(2, manager.getHistorySize());
            assertEquals(List.of("b", "a"), manager.getHistory());
        }
    }

    @Nested
    @DisplayName("getHistorySize та clear")
    class SizeAndClearTests {

        @BeforeEach
        void setUp() {
            manager = new ActionHistoryManager(10);
        }

        @Test
        @DisplayName("getHistorySize повертає коректну кількість")
        void sizeReflectsState() {
            assertEquals(0, manager.getHistorySize());
            manager.performAction("one");
            assertEquals(1, manager.getHistorySize());
            manager.performAction("two");
            assertEquals(2, manager.getHistorySize());
            manager.undo();
            assertEquals(1, manager.getHistorySize());
        }

        @Test
        @DisplayName("clear повністю очищає історію")
        void clearEmptiesHistory() {
            manager.performAction("a");
            manager.performAction("b");
            manager.performAction("c");

            manager.clear();

            assertEquals(0, manager.getHistorySize());
            assertTrue(manager.getHistory().isEmpty());
            assertNull(manager.peekRecentAction());
            assertNull(manager.undo());
        }
    }

    @Nested
    @DisplayName("Інтеграційні сценарії")
    class IntegrationScenarios {

        @Test
        @DisplayName("повний цикл: додавання, undo, peek, clear з обмеженою ємністю")
        void fullLifecycle() {
            ActionHistoryManager m = new ActionHistoryManager(2);

            m.performAction("login");
            m.performAction("edit");
            m.performAction("save"); // "login" має зникнути

            assertEquals(List.of("save", "edit"), m.getHistory());
            assertEquals("save", m.peekRecentAction());

            assertEquals("save", m.undo());
            assertEquals("edit", m.peekRecentAction());
            assertEquals(1, m.getHistorySize());

            m.performAction("logout");
            assertEquals(List.of("logout", "edit"), m.getHistory());

            m.clear();
            assertEquals(0, m.getHistorySize());
            assertTrue(m.getHistory().isEmpty());
        }

        @Test
        @DisplayName("ємність = 1 працює коректно")
        void capacityOne() {
            ActionHistoryManager m = new ActionHistoryManager(1);
            m.performAction("only");
            assertEquals("only", m.peekRecentAction());

            m.performAction("new");
            assertEquals(1, m.getHistorySize());
            assertEquals("new", m.peekRecentAction());
            assertEquals(List.of("new"), m.getHistory());
        }
    }
}
