import java.util.*;

public class LRU {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("참조열: ");
        String input = scanner.nextLine();

        String[] tokens = input.split("[,\\s]+");
        int[] pages = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            pages[i] = Integer.parseInt(tokens[i]);
        }

        System.out.print("프레임 개수: ");
        int capacity = scanner.nextInt();

        lru(pages, capacity);
        scanner.close();
    }

    public static void lru(int[] pages, int capacity) {
        long startTime = System.nanoTime();
        LinkedList<Integer> list = new LinkedList<>();
        int[] frames = new int[capacity];
        Arrays.fill(frames, -1);

        int pageFaults = 0;
        int hits = 0;
        int totalAccess = pages.length;

        System.out.println("\nLRU");
        System.out.println("------------------------------------------");
        System.out.print("| Ref |");
        for (int i = 1; i <= capacity; i++) System.out.printf(" Frame %d |", i);
        System.out.println(" Result |");
        System.out.print("|-----|");
        for (int i = 1; i <= capacity; i++) System.out.print("---------|");
        System.out.println("--------|");

        for (int page : pages) {
            boolean isHit = false;

            if (list.contains(page)) {
                isHit = true;
                hits++;
                list.remove(Integer.valueOf(page));
                list.add(page);
            } else {
                pageFaults++;
                if (list.size() == capacity) {
                    int victim = list.removeFirst();
                    for (int i = 0; i < capacity; i++) {
                        if (frames[i] == victim) {
                            frames[i] = page;
                            break;
                        }
                    }
                } else {
                    for (int i = 0; i < capacity; i++) {
                        if (frames[i] == -1) {
                            frames[i] = page;
                            break;
                        }
                    }
                }
                list.add(page);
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
        System.out.printf("히트율: %.2f%%, 폴트율: %.2f%%%n", (double)hits / totalAccess * 100, (double)pageFaults / totalAccess * 100);
    }
}