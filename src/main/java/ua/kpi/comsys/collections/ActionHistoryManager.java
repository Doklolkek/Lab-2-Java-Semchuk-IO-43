package ua.kpi.comsys.collections;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * Менеджер історії дій з обмеженням ємності.
 * Використовує двонаправлену чергу (Deque) для реалізації LIFO-поведінки
 * з автоматичним видаленням найстаріших дій при перевищенні maxCapacity.
 */
public class ActionHistoryManager {

    private final int maxCapacity;
    private final Deque<String> history;

    /**
     * Створює менеджер історії з заданою максимальною ємністю.
     *
     * @param maxCapacity максимальна кількість дій, що зберігаються
     * @throws IllegalArgumentException якщо maxCapacity <= 0
     */
    public ActionHistoryManager(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("maxCapacity must be greater than 0");
        }
        this.maxCapacity = maxCapacity;
        this.history = new LinkedList<>();
    }

    /**
     * Додає нову дію на початок історії (найновіша позиція).
     * Якщо ємність перевищена — автоматично видаляється найстаріша дія.
     *
     * @param action опис дії
     * @throws IllegalArgumentException якщо action == null або action.isBlank()
     */
    public void performAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action cannot be null or blank");
        }
        history.addFirst(action);
        if (history.size() > maxCapacity) {
            history.removeLast();
        }
    }

    /**
     * Видаляє та повертає найновішу дію (LIFO).
     *
     * @return найновіша дія або null, якщо історія порожня
     */
    public String undo() {
        return history.pollFirst();
    }

    /**
     * Повертає найновішу дію без видалення.
     *
     * @return найновіша дія або null, якщо історія порожня
     */
    public String peekRecentAction() {
        return history.peekFirst();
    }

    /**
     * Повертає незалежний знімок історії від найновішої до найстарішої.
     * Модифікація повернутого списку не впливає на внутрішній стан.
     *
     * @return список дій (індекс 0 — найновіша)
     */
    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Поточна кількість збережених дій.
     */
    public int getHistorySize() {
        return history.size();
    }

    /**
     * Повністю очищає історію дій.
     */
    public void clear() {
        history.clear();
    }
}
