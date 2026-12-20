package by.it.group510971.m_dunay.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListB<E> implements List<E> {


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

        // Собираем строку вручную без использования StringBuilder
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
        // Если массив полностью заполнен, создаём новый в 2 раза больше и переносим элементы
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        //Записываем элемент в конец и увеличиваем размер
        elements[size] = e;
        size++;

        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        //  Проверяем границы индекса
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Запоминаем удаляемый элемент для возврата
        E removedElement = (E) elements[index];

        //  Сдвигаем все элементы справа от index на одну позицию влево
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
        // Проверяем границы индекса (допускается вставка в конец, т.е. index == size)
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // При нехватке места увеличиваем внутренний массив в 2 раза
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }

        //  Сдвигаем элементы вправо начиная с конца до позиции index, чтобы освободить ячейку
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }

        // Вставляем новый элемент на освободившееся место и увеличиваем размер
        elements[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        //Находим индекс первого вхождения объекта o в списке
        int foundIndex = indexOf(o);

        // . Если элемент не найден, возвращаем false
        if (foundIndex == -1) {
            return false;
        }

        // Удаляем найденный элемент по индексу и возвращаем true
        remove(foundIndex);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        //  Проверяем границы индекса
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Сохраняем старое значение, записываем новое и возвращаем старое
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
        // Зануляем все занятые ячейки массива для освобождения памяти
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }

        // Сбрасываем счётчик элементов в 0
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        // Ищем первое совпадение слева направо (отдельно обрабатывая случай, когда o == null)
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
        // Элемент содержится в списке, если его индекс не равен -1
        return indexOf(o) != -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        // Ищем последнее совпадение справа налево (от size - 1 до 0)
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


    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////


    @Override
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }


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
