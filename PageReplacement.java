import java.util.*;

public class PageReplacement {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("1. FIFO");
        System.out.println("2. Optimal");
        System.out.println("3. LRU");
        System.out.print("사용할 정책의 번호를 선택하세요: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        System.out.print("참조열 입력: ");
        int[] pages = Arrays.stream(scanner.nextLine().split("[,\\s]+")).mapToInt(Integer::parseInt).toArray();
        System.out.print("프레임 개수: ");
        int capacity = scanner.nextInt();

        switch (choice) {
            case 1: fifo(pages, capacity); break;
            case 2: optimal(pages, capacity); break;
            case 3: lru(pages, capacity); break;
            default: System.out.println("잘못된 선택입니다.");
        }
        scanner.close();
    }

    public static void fifo(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        int[] frames = new int[capacity];
        Arrays.fill(frames, -1);
        int faults = 0, hits = 0;
        int pointer = 0;

        for (int page : pages) {
            boolean isHit = false;
            for (int f : frames) if (f == page) { isHit = true; break; }

            if (isHit) {
                hits++;
            } else {
                faults++;
                frames[pointer] = page;
                pointer = (pointer + 1) % capacity;
            }
            printFrame(page, frames, isHit);
        }
        long endTime = System.nanoTime();
        result(hits, faults, pages.length, startTime, endTime);
    }

    public static void optimal(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        int[] frames = new int[capacity];
        Arrays.fill(frames, -1);
        int faults = 0, hits = 0;

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            boolean isHit = false;
            for (int f : frames) if (f == page) { isHit = true; break; }

            if (isHit) {
                hits++;
            } else {
                faults++;
                int emptyIdx = -1;
                for (int j = 0; j < capacity; j++) if (frames[j] == -1) { emptyIdx = j; break; }

                if (emptyIdx != -1) {
                    frames[emptyIdx] = page;
                } else {
                    int farthest = -1, replaceIdx = -1;
                    for (int j = 0; j < capacity; j++) {
                        int k;
                        for (k = i + 1; k < pages.length; k++) if (frames[j] == pages[k]) break;
                        if (k > farthest) { farthest = k; replaceIdx = j; }
                    }
                    frames[replaceIdx] = page;
                }
            }
            printFrame(page, frames, isHit);
        }
        long endTime = System.nanoTime();
        result(hits, faults, pages.length, startTime, endTime);
    }

    public static void lru(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        int[] frames = new int[capacity];
        int[] lastUsed = new int[capacity];
        Arrays.fill(frames, -1);
        int faults = 0, hits = 0;

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            boolean isHit = false;
            for (int j = 0; j < capacity; j++) {
                if (frames[j] == page) {
                    isHit = true;
                    lastUsed[j] = i;
                    break;
                }
            }

            if (isHit) {
                hits++;
            } else {
                faults++;
                int emptyIdx = -1;
                for (int j = 0; j < capacity; j++) if (frames[j] == -1) { emptyIdx = j; break; }

                if (emptyIdx != -1) {
                    frames[emptyIdx] = page;
                    lastUsed[emptyIdx] = i;
                } else {
                    int lruIdx = 0;
                    for (int j = 1; j < capacity; j++) {
                        if (lastUsed[j] < lastUsed[lruIdx]) lruIdx = j;
                    }
                    frames[lruIdx] = page;
                    lastUsed[lruIdx] = i;
                }
            }
            printFrame(page, frames, isHit);
        }
        long endTime = System.nanoTime();
        result(hits, faults, pages.length, startTime, endTime);
    }

    private static void printFrame(int page, int[] frames, boolean isHit) {
        System.out.printf("|  %d  |", page);
        for (int f : frames) System.out.printf(f == -1 ? "         |" : "    %d    |", f);
        System.out.println(isHit ? " Hit    |" : " Fault  |");
    }

    private static void result(int hits, int faults, int total, long startTime, long endTime) {
        double executionTime = (endTime - startTime) / 1_000_000.0;
        System.out.println("------------------------------------------");
        System.out.println("총 접근 횟수: " + total);
        System.out.println("실행 시간: " + String.format("%.3f", executionTime) + " ms");
        System.out.printf("히트 수: %d, 폴트 수: %d%n", hits, faults);
        System.out.printf("히트율: %.2f%%, 폴트율: %.2f%%%n", (double)hits / total * 100, (double)faults / total * 100);
    }
}