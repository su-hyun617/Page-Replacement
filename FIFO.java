import java.util.*;

public class FIFO {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("참조열 입력: ");
        int[] pages = Arrays.stream(scanner.nextLine().split("[,\\s]+")).mapToInt(Integer::parseInt).toArray();
        System.out.print("프레임 개수: ");
        int capacity = scanner.nextInt();

        fifo(pages, capacity);
        scanner.close();
    }

    public static void fifo(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        Queue<Integer> queue = new LinkedList<>();
        int[] frames = new int[capacity];
        Arrays.fill(frames, -1);

        int faults = 0;
        int hits = 0;
        int totalAccess = pages.length;

        System.out.println("\nFIFO 페이지 교체 결과");
        System.out.println("------------------------------------------");

        for (int page : pages) {
            boolean isHit = false;
            for (int f : frames) if (f == page) isHit = true;

            if (isHit) {
                hits++;
            } else {
                faults++;
                if (queue.size() == capacity) {
                    int evicted = queue.poll();
                    for (int i = 0; i < capacity; i++) {
                        if (frames[i] == evicted) { frames[i] = page; break; }
                    }
                } else {
                    for (int i = 0; i < capacity; i++) {
                        if (frames[i] == -1) { frames[i] = page; break; }
                    }
                }
                queue.add(page);
            }

            System.out.printf("|  %d  |", page);
            for (int f : frames) System.out.printf(f == -1 ? "         |" : "    %d    |", f);
            System.out.println(isHit ? " Hit    |" : " Fault  |");
        }

        long endTime = System.nanoTime();
        double executionTime = (endTime - startTime) / 1_000_000.0;

        System.out.println("------------------------------------------");
        System.out.println("총 접근 횟수: " + totalAccess);
        System.out.println("실행 시간: " + String.format("%.3f", executionTime) + " ms");
        System.out.printf("히트 수: %d, 폴트 수: %d%n", hits, faults);
        System.out.printf("히트율: %.2f%%, 폴트율: %.2f%%%n", (double)hits / totalAccess * 100, (double)faults / totalAccess * 100);
    }
}