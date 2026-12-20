package by.it.group510971.m_dunay.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    // Внутренний массив для хранения элементов и счётчик текущего количества элементов
    private Object[] elements = new Object[10];
    private int size = 0;
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        // Если список пуст, возвращаем пустые квадратные скобки
        if (size == 0) {
            return "[]";
        }

        // Собираем строковое представление списка вручную
        String result = "[";
        for (int i = 0; i < size; i++) {
            result = result + elements[i];
            if (i < size - 1) {
                result = result + ", ";
            }
        }
        result = result + "]";

        return result;
    }

    @Override
    public boolean add(E e) {
        // Если массив полностью заполнен, увеличиваем его в 2 раза
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        // Записываем элемент в первую свободную ячейку и увеличиваем размер
        elements[size] = e;
        size++;

        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        // Проверяем корректность индекса
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Запоминаем удаляемый элемент
        E removedElement = (E) elements[index];

        // Сдвигаем все элементы правее index на одну позицию влево
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }

        // Очищаем последнюю ячейку и уменьшаем размер
        elements[size - 1] = null;
        size--;

        return removedElement;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        // Проверяем границы индекса (включая вставку в самый конец index == size)
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // При нехватке места увеличиваем массив в 2 раза
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        // Сдвигаем элементы вправо от конца до позиции index
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }

        // Вставляем новый элемент на позицию index и увеличиваем размер
        elements[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        // Ищем индекс первого вхождения элемента o
        int foundIndex = indexOf(o);

        // Если элемент не найден, список не меняется
        if (foundIndex == -1) {
            return false;
        }

        // Удаляем элемент по найденному индексу
        remove(foundIndex);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        // Проверяем границы индекса
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Сохраняем прежний элемент, записываем новый и возвращаем старый
        E oldElement = (E) elements[index];
        elements[index] = element;
        return oldElement;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        // Зануляем все занятые ячейки массива
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }

        // Сбрасываем размер списка
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        // Ищем элемент слева направо (отдельно обрабатывая null)
        if (o == null) {
            for (int i = 0; i < size; i++) {
                if (elements[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (o.equals(elements[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        // Проверяем границы индекса
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Возвращаем элемент по индексу
        return (E) elements[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        // Ищем элемент справа налево (от конца списка к началу)
        if (o == null) {
            for (int i = size - 1; i >= 0; i--) {
                if (elements[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = size - 1; i >= 0; i--) {
                if (o.equals(elements[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        // Проверяем каждый элемент переданной коллекции: если хотя бы одного нет в списке, возвращаем false
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        // Получаем массив элементов добавляемой коллекции
        Object[] incoming = c.toArray();
        if (incoming.length == 0) {
            return false;
        }

        // Если текущей ёмкости массива не хватает, расширяем его
        if (size + incoming.length > elements.length) {
            int newCapacity = elements.length * 2;
            if (newCapacity < size + incoming.length) {
                newCapacity = size + incoming.length;
            }
            Object[] newElements = new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        // Копируем все новые элементы в конец списка
        for (int i = 0; i < incoming.length; i++) {
            elements[size] = incoming[i];
            size++;
        }

        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        // Проверяем границы индекса вставки
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Получаем элементы вставляемой коллекции; если она пуста, список не меняется
        Object[] incoming = c.toArray();
        int incomingCount = incoming.length;
        if (incomingCount == 0) {
            return false;
        }

        // Если места в массиве недостаточно, расширяем его
        if (size + incomingCount > elements.length) {
            int newCapacity = elements.length * 2;
            if (newCapacity < size + incomingCount) {
                newCapacity = size + incomingCount;
            }
            Object[] newElements = new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        // Сдвигаем существующие элементы вправо на incomingCount позиций (идя с конца)
        for (int i = size - 1; i >= index; i--) {
            elements[i + incomingCount] = elements[i];
        }

        // Записываем новые элементы в освободившееся окно начиная с index
        for (int i = 0; i < incomingCount; i++) {
            elements[index + i] = incoming[i];
        }

        size = size + incomingCount;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        // Перезаписываем в начало массива только те элементы, которых НЕТ в коллекции c
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            Object currentElement = elements[readIndex];
            if (!c.contains(currentElement)) {
                elements[writeIndex] = currentElement;
                writeIndex++;
            }
        }

        // Если ни один элемент не был удалён, возвращаем false
        if (writeIndex == size) {
            return false;
        }

        // Зануляем освободившийся хвост массива и обновляем size
        for (int i = writeIndex; i < size; i++) {
            elements[i] = null;
        }
        size = writeIndex;

        return true;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        // Перезаписываем в начало массива только те элементы, которые ЕСТЬ в коллекции c
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            Object currentElement = elements[readIndex];
            if (c.contains(currentElement)) {
                elements[writeIndex] = currentElement;
                writeIndex++;
            }
        }
// Если состав списка не изменился, возвращаем false
        if (writeIndex == size) {
            return false;
        }
// Зануляем освободившийся хвост массива и обновляем size
        for (int i = writeIndex; i < size; i++) {
            elements[i] = null;
        }
        size = writeIndex;
        return true;

    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}
