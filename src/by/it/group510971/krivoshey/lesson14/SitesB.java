package by.it.group510971.krivoshey.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;

//кластеризация связанных сайтов с помощью DSU
public class SitesB {

    //DSU с двумя эвристиками: по размеру поддерева и по сокращению пути.
    //вместе они дают сложность не выше N*log*(N)
    private static class Dsu {
        final List<Integer> parent = new ArrayList<>();
        final List<Integer> size = new ArrayList<>();

        //создает новое множество из одного элемента и возвращает его номер
        int add() {
            parent.add(parent.size());
            size.add(1);
            return parent.size() - 1;
        }

        int find(int i) {
            int root = i;
            while (parent.get(root) != root) {
                root = parent.get(root);
            }
            //сокращение пути: все пройденные узлы подвешиваем прямо к корню
            while (i != root) {
                i = parent.set(i, root);
            }
            return root;
        }

        void union(int i, int j) {
            int a = find(i);
            int b = find(j);
            if (a == b) {
                return;
            }
            if (size.get(a) < size.get(b)) {
                int temp = a;
                a = b;
                b = temp;
            }
            parent.set(b, a);
            size.set(a, size.get(a) + size.get(b));
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Dsu dsu = new Dsu();
        Map<String, Integer> numbers = new HashMap<>();     //сайт -> его номер в DSU
        String line = scanner.next();
        while (!line.equals("end")) {
            String[] sites = line.split("\\+");
            int first = numbers.computeIfAbsent(sites[0], site -> dsu.add());
            int second = numbers.computeIfAbsent(sites[1], site -> dsu.add());
            dsu.union(first, second);
            line = scanner.next();
        }
        //пример в задании и тест требуют порядок по убыванию
        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < dsu.parent.size(); i++) {
            if (dsu.parent.get(i) == i) {
                sizes.add(dsu.size.get(i));
            }
        }
        sizes.sort(Collections.reverseOrder());
        StringJoiner out = new StringJoiner(" ");
        for (Integer size : sizes) {
            out.add(size.toString());
        }
        System.out.println(out);
    }
}
