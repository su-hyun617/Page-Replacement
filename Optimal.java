import java.util.*;

public class Optimal {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("참조열 입력: ");
        String input = scanner.nextLine();

        String[] tokens = input.split("[,\\s]+");
        int[] pages = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            pages[i] = Integer.parseInt(tokens[i]);
        }

        System.out.print("프레임 개수: ");
        int capacity = scanner.nextInt();

        optimal(pages, capacity);
        scanner.close();
    }

    public static void optimal(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        int[] frames = new int[capacity];
        Arrays.fill(frames, -1);
        int pageFaults = 0;
        int hits = 0;
        int totalAccess = pages.length;

        System.out.println("\nOptimal");
        System.out.println("------------------------------------------");

        System.out.print("참조열: ");
        for (int p : pages) System.out.print(p + " ");
        System.out.println("\n------------------------------------------");

        System.out.print("| Ref |");
        for (int i = 1; i <= capacity; i++) System.out.printf(" Frame %d |", i);
        System.out.println(" Result |");
        System.out.print("|-----|");
        for (int i = 1; i <= capacity; i++) System.out.print("---------|");
        System.out.println("--------|");

        for (int i = 0; i < totalAccess; i++) {
            int page = pages[i];
            boolean isHit = false;

            for (int f : frames) {
                if (f == page) { isHit = true; hits++; break; }
            }

            if (!isHit) {
                pageFaults++;
                int emptyIdx = -1;
                for (int j = 0; j < capacity; j++) {
                    if (frames[j] == -1) { emptyIdx = j; break; }
                }

                if (emptyIdx != -1) {
                    frames[emptyIdx] = page;
                } else {
                    int farthest = -1, replaceIdx = -1;
                    for (int j = 0; j < capacity; j++) {
                        int j_future = Integer.MAX_VALUE;
                        for (int k = i + 1; k < totalAccess; k++) {
                            if (frames[j] == pages[k]) { j_future = k; break; }
                        }
                        if (j_future > farthest) { farthest = j_future; replaceIdx = j; }
                    }
                    frames[replaceIdx] = page;
                }
            }

            System.out.printf("|  %d  |", page);
            for (int f : frames) {
                if (f == -1) System.out.print("         |");
                else System.out.printf("    %d    |", f);
            }
            System.out.println(isHit ? " Hit    |" : " Fault  |");
        }

        long endTime = System.nanoTime();
        double executionTime = (endTime - startTime) / 1_000_000.0;

        System.out.println("------------------------------------------");
        System.out.println("총 접근 횟수: " + totalAccess);
        System.out.println("실행 시간: " + String.format("%.3f", executionTime) + " ms");
        System.out.printf("히트 수: %d, 폴트 수: %d%n", hits, pageFaults);
        System.out.printf("히트율: %.2f%%, 폴트율: %.2f%%%n",
                (double)hits / totalAccess * 100,
                (double)pageFaults / totalAccess * 100);
    }
}