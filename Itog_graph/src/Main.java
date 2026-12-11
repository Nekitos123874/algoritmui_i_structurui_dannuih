import java.util.*;

    static final int INF = Integer.MAX_VALUE / 4;
    static final char[] V = {'A','B','C','D','E','F'};
    static final int N = V.length;

    static int idx(char c) { return c - 'A'; }

    //Дейкстра
    static void dijkstra(int[][] w, char src) {
        int s = idx(src);
        int[] dist = new int[N];
        int[] prev = new int[N];
        boolean[] used = new boolean[N];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[s] = 0;

        for (int it = 0; it < N; it++) {
            int u = -1, best = INF;
            for (int i = 0; i < N; i++)
                if (!used[i] && dist[i] < best) { best = dist[i]; u = i; }
            if (u == -1) break;
            used[u] = true;
            for (int v = 0; v < N; v++)
                if (w[u][v] != INF && dist[u] + w[u][v] < dist[v]) {
                    dist[v] = dist[u] + w[u][v];
                    prev[v] = u;
                }
        }

        System.out.println("Дейкстра (источник " + src + ")");
        for (int i = 0; i < N; i++)
            System.out.printf("%c: %s%n", V[i], dist[i] >= INF ? "∞" : dist[i]);

        // маршрут A -> F
        int t = idx('F');
        if (dist[t] >= INF) { System.out.println("A -> F недостижим"); return; }
        LinkedList<Character> path = new LinkedList<>();
        for (int cur = t; cur != -1; cur = prev[cur]) path.addFirst(V[cur]);
        System.out.println("Маршрут A -> F: " + path + ", задержка = " + dist[t] + " мс");
    }

    //Беллман–Форд
    static void bellmanFord(List<int[]> edges, char src, char dst) {
        int s = idx(src), t = idx(dst);
        int[] dist = new int[N];
        int[] prev = new int[N];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[s] = 0;

        for (int it = 0; it < N - 1; it++) {
            boolean changed = false;
            for (int[] e : edges) {
                int u = e[0], v = e[1], w = e[2];
                if (dist[u] < INF && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    changed = true;
                }
            }
            if (!changed) break;
        }

        boolean negCycle = false;
        for (int[] e : edges) {
            int u = e[0], v = e[1], w = e[2];
            if (dist[u] < INF && dist[u] + w < dist[v]) { negCycle = true; break; }
        }

        System.out.println("\nБеллман–Форд A -> " + dst);
        if (negCycle) {
            System.out.println("Обнаружен отрицательный цикл: конечной минимальной стоимости нет.");
            return;
        }
        if (dist[t] >= INF) { System.out.println("Недостижим"); return; }
        LinkedList<Character> path = new LinkedList<>();
        for (int cur = t; cur != -1; cur = prev[cur]) path.addFirst(V[cur]);
        System.out.println("Стоимость = " + dist[t] + ", маршрут: " + path);
    }

    //Флойд–Уоршалл
    static int[][] floydWarshall(int[][] w) {
        int[][] d = new int[N][N];
        for (int i = 0; i < N; i++) d[i] = w[i].clone();
        for (int k = 0; k < N; k++)
            for (int i = 0; i < N; i++)
                for (int j = 0; j < N; j++)
                    if (d[i][k] < INF && d[k][j] < INF && d[i][k] + d[k][j] < d[i][j])
                        d[i][j] = d[i][k] + d[k][j];
        return d;
    }

    static void printMatrix(int[][] d, String title) {
        System.out.println("\n=== " + title + " ===");
        System.out.print("    ");
        for (char c : V) System.out.printf("%4c", c);
        System.out.println();
        for (int i = 0; i < N; i++) {
            System.out.printf("%c:  ", V[i]);
            for (int j = 0; j < N; j++)
                System.out.printf("%4s", d[i][j] >= INF ? "∞" : String.valueOf(d[i][j]));
            System.out.println();
        }
    }

    //Прима
    static void prim(int[][] w, char start) {
        int s = idx(start);
        boolean[] inMST = new boolean[N];
        int[] key = new int[N];
        int[] parent = new int[N];
        Arrays.fill(key, INF);
        Arrays.fill(parent, -1);
        key[s] = 0;

        int total = 0;
        List<String> chosen = new ArrayList<>();

        for (int it = 0; it < N; it++) {
            int u = -1, best = INF;
            for (int i = 0; i < N; i++)
                if (!inMST[i] && key[i] < best) { best = key[i]; u = i; }
            if (u == -1) break;
            inMST[u] = true;
            if (parent[u] != -1) {
                total += key[u];
                chosen.add(V[parent[u]] + "—" + V[u] + " (" + key[u] + ")");
            }
            for (int v = 0; v < N; v++)
                if (!inMST[v] && w[u][v] != INF && w[u][v] < key[v]) {
                    key[v] = w[u][v];
                    parent[v] = u;
                }
        }
        System.out.println("\n=== Прим (старт " + start + ") ===");
        System.out.println("Участки: " + chosen);
        System.out.println("Стоимость: " + total + " тыс. руб.");
    }

    //Краскал
    static void kruskal(List<int[]> edges) {
        int[] p = new int[N];
        for (int i = 0; i < N; i++) p[i] = i;
        List<int[]> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparingInt(e -> e[2]));

        int total = 0;
        List<String> chosen = new ArrayList<>();
        for (int[] e : sorted) {
            int ru = find(p, e[0]), rv = find(p, e[1]);
            if (ru != rv) {
                p[ru] = rv;
                total += e[2];
                chosen.add(V[e[0]] + "—" + V[e[1]] + " (" + e[2] + ")");
            }
        }
        System.out.println("\n=== Краскал ===");
        System.out.println("Участки: " + chosen);
        System.out.println("Стоимость: " + total + " тыс. руб.");
    }

    static int find(int[] p, int x) { 
    return p[x] == x ? x : (p[x] = find(p, p[x])); 
    }

    public static void main(String[] args) {
        //Граф задержек
        int[][] w = new int[N][N];
        for (int[] row : w) Arrays.fill(row, INF);
        for (int i = 0; i < N; i++) w[i][i] = 0;
        w[idx('A')][idx('B')] = 4;
        w[idx('A')][idx('C')] = 2;
        w[idx('C')][idx('B')] = 1;
        w[idx('B')][idx('D')] = 5;
        w[idx('C')][idx('D')] = 8;
        w[idx('D')][idx('E')] = 2;
        w[idx('B')][idx('E')] = 10;
        w[idx('E')][idx('F')] = 3;

        dijkstra(w, 'A');

        //Беллман–Форд
        List<int[]> edges1 = new ArrayList<>();
        edges1.add(new int[]{idx('A'), idx('B'), 4});
        edges1.add(new int[]{idx('A'), idx('C'), 2});
        edges1.add(new int[]{idx('C'), idx('B'), 1});
        edges1.add(new int[]{idx('B'), idx('D'), 5});
        edges1.add(new int[]{idx('C'), idx('D'), 8});
        edges1.add(new int[]{idx('D'), idx('E'), -2});   // бонус
        edges1.add(new int[]{idx('B'), idx('E'), 10});
        edges1.add(new int[]{idx('E'), idx('F'), 3});

        bellmanFord(edges1, 'A', 'F');

        //Беллман–Форд с добавленным E->B = -4
        List<int[]> edges2 = new ArrayList<>(edges1);
        edges2.add(new int[]{idx('E'), idx('B'), -4});
        System.out.println("\nДобавлен канал E->B весом -4");
        bellmanFord(edges2, 'A', 'F');

        //Флойд–Уоршалл
        int[][] fw = floydWarshall(w);
        printMatrix(fw, "Флойд–Уоршалл (задержки)");

        dijkstraCheck(w, fw);

        //Граф стоимости ----
        List<int[]> cab = new ArrayList<>();
        cab.add(new int[]{idx('A'), idx('B'), 6});
        cab.add(new int[]{idx('A'), idx('C'), 3});
        cab.add(new int[]{idx('B'), idx('C'), 2});
        cab.add(new int[]{idx('B'), idx('D'), 5});
        cab.add(new int[]{idx('C'), idx('D'), 4});
        cab.add(new int[]{idx('C'), idx('E'), 7});
        cab.add(new int[]{idx('D'), idx('E'), 2});
        cab.add(new int[]{idx('D'), idx('F'), 6});
        cab.add(new int[]{idx('E'), idx('F'), 3});

        int[][] uw = new int[N][N];
        for (int[] row : uw) Arrays.fill(row, INF);
        for (int i = 0; i < N; i++) uw[i][i] = 0;
        for (int[] e : cab) { uw[e[0]][e[1]] = e[2]; uw[e[1]][e[0]] = e[2]; }

        prim(uw, 'A');
        kruskal(cab);

        controlQuestion(uw);
    }

    static void dijkstraCheck(int[][] w, int[][] fw) {
        // повторяем Дейкстру и сравниваем со строкой A Флойда
        int s = idx('A');
        int[] dist = new int[N];
        boolean[] used = new boolean[N];
        Arrays.fill(dist, INF);
        dist[s] = 0;
        for (int it = 0; it < N; it++) {
            int u = -1, best = INF;
            for (int i = 0; i < N; i++)
                if (!used[i] && dist[i] < best) { best = dist[i]; u = i; }
            if (u == -1) break;
            used[u] = true;
            for (int v = 0; v < N; v++)
                if (w[u][v] != INF && dist[u] + w[u][v] < dist[v])
                    dist[v] = dist[u] + w[u][v];
        }
        boolean ok = true;
        for (int j = 0; j < N; j++)
            if (dist[j] != fw[s][j]) { ok = false; break; }
        System.out.println("\nСтрока A Флойда совпадает с Дейкстрой: " + (ok ? "ДА" : "НЕТ"));
    }

    static void controlQuestion(int[][] w) {
        System.out.println("\nКонтрольный вопрос: A->B в дереве Прима vs в полном графе");
        // Кратчайший путь A->B в полном графе
        int s = idx('A'), t = idx('B');
        int[] dist = new int[N];
        boolean[] used = new boolean[N];
        Arrays.fill(dist, INF);
        dist[s] = 0;
        for (int it = 0; it < N; it++) {
            int u = -1, best = INF;
            for (int i = 0; i < N; i++)
                if (!used[i] && dist[i] < best) { best = dist[i]; u = i; }
            if (u == -1) break;
            used[u] = true;
            for (int v = 0; v < N; v++)
                if (w[u][v] != INF && dist[u] + w[u][v] < dist[v])
                    dist[v] = dist[u] + w[u][v];
        }
        System.out.println("Полный граф: A->B = " + dist[t]);

        System.out.println("Дерево Прима: A->C->B = 3 + 2 = " + (3 + 2));
        System.out.println("Вывод: путь в дереве короче (5 < 6), т.к. MST минимизирует");
        System.out.println("суммарный вес всех рёбер, а не расстояния между парами.");
        System.out.println("Может быть и наоборот: MST не гарантирует кратчайшие пути.");
    }
