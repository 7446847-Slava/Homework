import java.util.Scanner;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        System.out.println("======================================================");
        System.out.println("    ЗАВДАННЯ ПЕРШОГО РIВНЯ: LUP-розкладання (Варiант 4)");
        System.out.println("======================================================\n");
        solveSLAE();

        System.out.println("\n======================================================");
        System.out.println("    ЗАВДАННЯ ДРУГОГО РIВНЯ: Обробка графiв (DFS)");
        System.out.println("======================================================\n");
        processGraph();
    }

    public static void solveSLAE() {
        double[][] A = {
            { 2, -9, -3, -6 },
            { 3, -5,  4,  1 },
            { 0,  1,  4, -3 },
            { 6, -3,  9,  6 }
        };

        double[] b = { -22, 6, 62, 30 };
        int n = 4;

        System.out.println("Початкова матриця A:");
        printMatrix(A);

        System.out.println("Вектор b:");
        printVector(b);

        double[][] L = new double[n][n];
        double[][] U = new double[n][n];
        int[] P = new int[n];

        for (int i = 0; i < n; i++) {
            P[i] = i;
            L[i][i] = 1.0;
            for (int j = 0; j < n; j++) {
                U[i][j] = A[i][j];
            }
        }

        for (int k = 0; k < n; k++) {
            double maxVal = 0;
            int pivot = k;
            for (int i = k; i < n; i++) {
                if (Math.abs(U[i][k]) > maxVal) {
                    maxVal = Math.abs(U[i][k]);
                    pivot = i;
                }
            }

            if (maxVal == 0) {
                System.out.println("Помилка: матриця вироджена.");
                return;
            }

            int tempP = P[k];
            P[k] = P[pivot];
            P[pivot] = tempP;

            for (int j = 0; j < n; j++) {
                double temp = U[k][j];
                U[k][j] = U[pivot][j];
                U[pivot][j] = temp;
            }

            for (int j = 0; j < k; j++) {
                double temp = L[k][j];
                L[k][j] = L[pivot][j];
                L[pivot][j] = temp;
            }

            for (int i = k + 1; i < n; i++) {
                L[i][k] = U[i][k] / U[k][k];
                for (int j = k; j < n; j++) {
                    U[i][j] -= L[i][k] * U[k][j];
                }
            }
        }

        System.out.println("Нижньо-трикутна матриця L:");
        printMatrix(L);

        System.out.println("Верхньо-трикутна матриця U:");
        printMatrix(U);

        System.out.println("Матриця перестановок P:");
        double[][] P_mat = new double[n][n];
        for (int i = 0; i < n; i++) P_mat[i][P[i]] = 1.0;
        printMatrix(P_mat);

        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < i; j++) {
                sum += L[i][j] * y[j];
            }
            y[i] = b[P[i]] - sum;
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = 0;
            for (int j = i + 1; j < n; j++) {
                sum += U[i][j] * x[j];
            }
            x[i] = (y[i] - sum) / U[i][i];
        }

        System.out.println("Вектор результатiв x (коренi системи):");
        printVector(x);
    }

    public static void printMatrix(double[][] mat) {
        for (int i = 0; i < mat.length; i++) {
            for (int j = 0; j < mat[i].length; j++) {
                System.out.printf("%8.2f ", mat[i][j]);
            }
            System.out.println();
        }
        System.out.println();
    }

    public static void printVector(double[] vec) {
        for (int i = 0; i < vec.length; i++) {
            System.out.printf("x%d = %.4f\n", i + 1, vec[i]);
        }
        System.out.println();
    }

    public static void processGraph() {
        int vCount = 9;
        int[][] adjMatrix = new int[vCount][vCount];
        Random rnd = new Random(42);

        int[] radiationLevels = new int[vCount];
        for (int i = 0; i < vCount; i++) {
            radiationLevels[i] = rnd.nextInt(90) + 10;
        }

        addEdge(adjMatrix, radiationLevels, 0, 1);
        addEdge(adjMatrix, radiationLevels, 0, 3);
        addEdge(adjMatrix, radiationLevels, 1, 2);
        addEdge(adjMatrix, radiationLevels, 1, 4);
        addEdge(adjMatrix, radiationLevels, 2, 5);
        addEdge(adjMatrix, radiationLevels, 3, 4);
        addEdge(adjMatrix, radiationLevels, 3, 6);
        addEdge(adjMatrix, radiationLevels, 4, 5);
        addEdge(adjMatrix, radiationLevels, 4, 7);
        addEdge(adjMatrix, radiationLevels, 5, 8);
        addEdge(adjMatrix, radiationLevels, 6, 7);
        addEdge(adjMatrix, radiationLevels, 7, 8);

        System.out.println("Матриця сумiжностi графа зараженої мiсцевостi (0-8):");
        for (int i = 0; i < vCount; i++) {
            for (int j = 0; j < vCount; j++) {
                System.out.printf("%3d ", adjMatrix[i][j]);
            }
            System.out.println();
        }
        System.out.println();

        Scanner scanner = new Scanner(System.in);
        System.out.print("Введiть початкову вершину для обходу (вiд 0 до 8): ");
        int startNode = 0;
        try {
            startNode = Integer.parseInt(scanner.nextLine());
            if (startNode < 0 || startNode >= vCount) {
                startNode = 0;
                System.out.println("Некоректний ввiд. Починаємо з вершини 0.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Некоректний ввiд. Починаємо з вершини 0.");
        }

        System.out.println("\nРезультат обходу в глибину (DFS) починаючи з " + startNode + ":");
        boolean[] visited = new boolean[vCount];
        dfs(startNode, adjMatrix, visited);
        System.out.println();
    }

    public static void addEdge(int[][] adjMatrix, int[] radiationLevels, int u, int v) {
        adjMatrix[u][v] = radiationLevels[v];
        adjMatrix[v][u] = radiationLevels[u];
    }

    public static void dfs(int v, int[][] adjMatrix, boolean[] visited) {
        visited[v] = true;
        System.out.print(v + " -> ");

        for (int i = 0; i < adjMatrix.length; i++) {
            if (adjMatrix[v][i] > 0 && !visited[i]) {
                dfs(i, adjMatrix, visited);
            }
        }
    }
}