package by.it.group510971.kolyadich.lesson02;
/*
Даны
1) объем рюкзака 4
2) число возможных предметов 60
3) сам набор предметов
    100 50
    120 30
    100 50
Все это указано в файле (by/it/a_khmelev/lesson02/greedyKnapsack.txt)

Необходимо собрать наиболее дорогой вариант рюкзака для этого объема
Предметы можно резать на кусочки (т.е. алгоритм будет жадным)
 */

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

public class C_GreedyKnapsack {
    public static void main(String[] args) throws FileNotFoundException {
        long startTime = System.currentTimeMillis();
        InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
        double costFinal = new C_GreedyKnapsack().calc(inputStream);
        long finishTime = System.currentTimeMillis();
        System.out.printf("Общая стоимость %f (время %d)", costFinal, finishTime - startTime);
    }

    double calc(InputStream inputStream) throws FileNotFoundException {
        Scanner input = new Scanner(inputStream);
        int n = input.nextInt();      //сколько предметов в файле
        int W = input.nextInt();      //какой вес у рюкзака
        Item[] items = new Item[n];   //получим список предметов
        for (int i = 0; i < n; i++) { //создавая каждый конструктором
            items[i] = new Item(input.nextInt(), input.nextInt());
        }
        //покажем предметы
        for (Item item : items) {
            System.out.println(item);
        }
        System.out.printf("Всего предметов: %d. Рюкзак вмещает %d кг.\n", n, W);

        //тут необходимо реализовать решение задачи
        //итогом является максимально воможная стоимость вещей в рюкзаке
        //вещи можно резать на кусочки (непрерывный рюкзак)
        double result = 0;
        //тут реализуйте алгоритм сбора рюкзака
        //будет особенно хорошо, если с собственной сортировкой
        //кроме того, можете описать свой компаратор в классе Item

        //ваше решение.

        //сортировка предметов по убыванию удельной стоимости (cost/weight)
        //порядок задает компаратор в классе Item, сортировка - собственная
        sort(items);

        //жадный шаг: берем предмет с максимальной удельной стоимостью,
        //а если он не помещается целиком - режем его и берем кусок
        int freeWeight = W;               //сколько килограмм еще свободно в рюкзаке
        for (Item item : items) {
            if (freeWeight <= 0) {
                break;                    //рюкзак уже полон
            }
            if (item.weight <= freeWeight) {
                //предмет помещается целиком
                result += item.cost;
                freeWeight -= item.weight;
            } else {
                //помещается только часть предмета
                result += item.cost * ((double) freeWeight / item.weight);
                freeWeight = 0;
            }
        }

        System.out.printf("Удалось собрать рюкзак на сумму %f\n", result);
        return result;
    }

    //собственная быстрая сортировка массива предметов
    private static void sort(Item[] items) {
        quickSort(items, 0, items.length - 1);
    }

    private static void quickSort(Item[] items, int low, int high) {
        if (low >= high) {
            return;
        }
        int i = low;
        int j = high;
        Item pivot = items[low + (high - low) / 2];
        while (i <= j) {
            while (items[i].compareTo(pivot) < 0) {
                i++;
            }
            while (items[j].compareTo(pivot) > 0) {
                j--;
            }
            if (i <= j) {
                Item tmp = items[i];
                items[i] = items[j];
                items[j] = tmp;
                i++;
                j--;
            }
        }
        if (low < j) {
            quickSort(items, low, j);
        }
        if (i < high) {
            quickSort(items, i, high);
        }
    }

    private static class Item implements Comparable<Item> {
        int cost;
        int weight;

        Item(int cost, int weight) {
            this.cost = cost;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "Item{" +
                   "cost=" + cost +
                   ", weight=" + weight +
                   '}';
        }

        @Override
        public int compareTo(Item o) {
            //тут может быть ваш компаратор

            //сравнение по убыванию удельной стоимости предмета cost/weight,
            //деление в double исключает переполнение int при перемножении
            return Double.compare((double) o.cost / o.weight,
                                  (double) this.cost / this.weight);
        }
    }
}