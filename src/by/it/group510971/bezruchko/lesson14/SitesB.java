package by.it.group510971.bezruchko.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    // DSU с двумя эвристиками:
    // 1) объединение по рангу (rank)
    // 2) сжатие путей при поиске (path compression)
    private static class DSU {
        int[] parent;
        int[] rank;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // path compression
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) {
                return;
            }

            // union by rank
            if (rank[a] < rank[b]) {
                int tmp = a;
                a = b;
                b = tmp;
            }
            parent[b] = a;
            if (rank[a] == rank[b]) {
                rank[a]++;
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> indexMap = new HashMap<>();
        List<int[]> pairs = new ArrayList<>();

        // Чтение пар "сайт1+сайт2" до строки "end"
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\+");
            if (parts.length != 2) {
                continue;
            }

            String first = parts[0].trim();
            String second = parts[1].trim();

            Integer ia = indexMap.get(first);
            if (ia == null) {
                ia = indexMap.size();
                indexMap.put(first, ia);
            }

            Integer ib = indexMap.get(second);
            if (ib == null) {
                ib = indexMap.size();
                indexMap.put(second, ib);
            }

            pairs.add(new int[]{ia, ib});
        }

        int n = indexMap.size();
        DSU dsu = new DSU(n);

        for (int[] pair : pairs) {
            dsu.union(pair[0], pair[1]);
        }

        // Подсчитываем размер каждого кластера
        int[] size = new int[n];
        for (int i = 0; i < n; i++) {
            size[dsu.find(i)]++;
        }

        // Собираем размеры кластеров (только корни)
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(size[i]);
            }
        }

        // Сортируем по убыванию — как ожидает автотест (20 5 3 3 3 3 2 2 2 2)
        Collections.sort(clusterSizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes.get(i));
        }

        System.out.println(sb.toString());
    }

}