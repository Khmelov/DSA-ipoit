package by.it.group510971.petuk.lesson14;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        void union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return;
            if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
            parent[rb] = ra;
            size[ra] += size[rb];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> id = new HashMap<>();
        DSU dsu = new DSU(1000);
        int nextId = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;
            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;
            String a = parts[0].trim();
            String b = parts[1].trim();

            if (!id.containsKey(a)) id.put(a, nextId++);
            if (!id.containsKey(b)) id.put(b, nextId++);
            dsu.union(id.get(a), id.get(b));
        }

        int n = nextId;
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                sizes[count++] = dsu.size[i];
            }
        }

        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(sizes[i]);
            if (i < count - 1) sb.append(" ");
        }
        System.out.println(sb);
    }
}