package by.it.group510971.krivoshey.lesson02;
/*
Даны
1) объем рюкзака 4
2) число возможных предметов 60
3) сам набор предметов
    100 50
    120 30
    100 50
Все это указано в файле (by/it/group510971/krivoshey/lesson02/greedyKnapsack.txt)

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

        //итогом является максимально возможная стоимость вещей в рюкзаке
        //вещи можно резать на кусочки (непрерывный рюкзак)
        double result = 0;

        quickSort(items, 0, items.length - 1); //самые дорогие за килограмм - первые
        int free = W;                           //сколько места осталось в рюкзаке
        for (int i = 0; i < n && free > 0; i++) {
            //надежный шаг: берем как можно больше самого ценного из оставшегося
            int part = Math.min(free, items[i].weight);
            result += (double) items[i].cost * part / items[i].weight;
            free -= part;
        }

        System.out.printf("Удалось собрать рюкзак на сумму %f\n", result);
        return result;
    }

    //собственная быстрая сортировка (разбиение Хоара)
    private void quickSort(Item[] items, int left, int right) {
        if (left >= right) {
            return;
        }
        Item pivot = items[(left + right) >>> 1];
        int i = left;
        int j = right;
        while (i <= j) {
            while (items[i].compareTo(pivot) < 0) i++;
            while (items[j].compareTo(pivot) > 0) j--;
            if (i <= j) {
                Item temp = items[i];
                items[i++] = items[j];
                items[j--] = temp;
            }
        }
        quickSort(items, left, j);
        quickSort(items, i, right);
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
            //по убыванию цены за килограмм: cost/weight > o.cost/o.weight.
            //сравниваем произведения, чтобы обойтись без деления и ошибок округления
            return Long.compare((long) o.cost * weight, (long) cost * o.weight);
        }
    }
}