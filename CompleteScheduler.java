import java.util.*;

class Process {
    int pid, arrivalTime, burstTime, priority;
    int remainingTime, completionTime, waitingTime, turnaroundTime;

    Process(int pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrivalTime = arrival;
        this.burstTime = burst;
        this.priority = priority;
        this.remainingTime = burst;
    }
}

public class CompleteScheduler {

    static Scanner sc = new Scanner(System.in);

    // ======================= MAIN =======================
    public static void main(String[] args) {
        // Default test processes
        List<Process> processes = new ArrayList<>();
        processes.add(new Process(1, 0, 5, 1));
        processes.add(new Process(2, 1, 3, 3));
        processes.add(new Process(3, 2, 8, 2));
        processes.add(new Process(4, 3, 6, 4));

        System.out.println("========== Default Processes ==========");
        printProcesses(processes);

        // Optionally add new processes
        System.out.print("Do you want to add new processes? (y/n): ");
        String choice = sc.nextLine().trim();
        if (choice.equalsIgnoreCase("y")) {
            addProcesses(processes);
        }

        // Time slice for RR
        int ts = safeInt("Enter time slice for Round Robin: ", 2);

        // Run all algorithms
        runAllAlgorithms(processes, ts);
    }

    // ======================= Safe Input =======================
    static int safeInt(String msg, int defaultVal) {
        while (true) {
            try {
                System.out.print(msg);
                String line = sc.nextLine().trim();
                if (line.isEmpty()) return defaultVal; // default if empty
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter an integer.");
            }
        }
    }

    static void addProcesses(List<Process> processes) {
        int n = safeInt("Enter number of new processes: ", 0);
        for (int i = 0; i < n; i++) {
            int at = safeInt("Arrival time of P" + (processes.size() + 1) + ": ", 0);
            int bt = safeInt("Burst time of P" + (processes.size() + 1) + ": ", 1);
            int pr = safeInt("Priority of P" + (processes.size() + 1) + ": ", 1);
            processes.add(new Process(processes.size() + 1, at, bt, pr));
        }
    }

    // ======================= Core Runner =======================
    static void runAllAlgorithms(List<Process> processes, int ts) {
        System.out.println("\n========== First Come First Serve ==========");
        List<Process> list1 = cloneProcesses(processes);
        printGantt(fcfs(list1));
        printProcesses(list1);
        printAverages(list1);

        System.out.println("\n========== Shortest Job First ==========");
        List<Process> list2 = cloneProcesses(processes);
        printGantt(sjf(list2));
        printProcesses(list2);
        printAverages(list2);

        System.out.println("\n========== Shortest Remaining Time First ==========");
        List<Process> list3 = cloneProcesses(processes);
        printGantt(srtf(list3));
        printProcesses(list3);
        printAverages(list3);

        System.out.println("\n========== Priority Scheduling ==========");
        List<Process> list4 = cloneProcesses(processes);
        printGantt(priority(list4));
        printProcesses(list4);
        printAverages(list4);

        System.out.println("\n========== Round Robin ==========");
        List<Process> list5 = cloneProcesses(processes);
        printGantt(roundRobin(list5, ts));
        printProcesses(list5);
        printAverages(list5);

        System.out.println("\n========== Multilevel Queue ==========");
        List<Process> list6 = cloneProcesses(processes);
        printGantt(multilevelQueue(list6));
        printProcesses(list6);
        printAverages(list6);
    }

    // ======================= Algorithms =======================
    static List<Integer> fcfs(List<Process> processes) {
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));
        List<Integer> gantt = new ArrayList<>();
        int time = 0;
        for (Process p : processes) {
            if (time < p.arrivalTime) {
                while (time < p.arrivalTime) {
                    gantt.add(-1); time++;
                }
            }
            for (int i = 0; i < p.burstTime; i++) { gantt.add(p.pid); time++; }
            p.completionTime = time;
        }
        computeMetrics(processes);
        return gantt;
    }

    static List<Integer> sjf(List<Process> processes) {
        List<Integer> gantt = new ArrayList<>();
        int time = 0, completed = 0;
        while (completed < processes.size()) {
            Process shortest = null;
            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0) {
                    if (shortest == null || p.burstTime < shortest.burstTime)
                        shortest = p;
                }
            }
            if (shortest == null) { gantt.add(-1); time++; continue; }
            for (int i = 0; i < shortest.burstTime; i++) { gantt.add(shortest.pid); time++; }
            shortest.remainingTime = 0;
            shortest.completionTime = time;
            completed++;
        }
        computeMetrics(processes);
        return gantt;
    }

    static List<Integer> srtf(List<Process> processes) {
        List<Integer> gantt = new ArrayList<>();
        int time = 0, completed = 0;
        while (completed < processes.size()) {
            Process shortest = null;
            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0) {
                    if (shortest == null || p.remainingTime < shortest.remainingTime)
                        shortest = p;
                }
            }
            if (shortest == null) { gantt.add(-1); time++; continue; }
            gantt.add(shortest.pid);
            time++; shortest.remainingTime--;
            if (shortest.remainingTime == 0) { shortest.completionTime = time; completed++; }
        }
        computeMetrics(processes);
        return gantt;
    }

    static List<Integer> priority(List<Process> processes) {
        List<Integer> gantt = new ArrayList<>();
        int time = 0, completed = 0;
        while (completed < processes.size()) {
            Process high = null;
            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0) {
                    if (high == null || p.priority < high.priority)
                        high = p;
                }
            }
            if (high == null) { gantt.add(-1); time++; continue; }
            gantt.add(high.pid);
            time++; high.remainingTime--;
            if (high.remainingTime == 0) { high.completionTime = time; completed++; }
        }
        computeMetrics(processes);
        return gantt;
    }

    static List<Integer> roundRobin(List<Process> processes, int ts) {
        List<Integer> gantt = new ArrayList<>();
        Queue<Process> queue = new LinkedList<>();
        int time = 0, completed = 0;
        boolean[] inQueue = new boolean[processes.size() + 5];

        while (completed < processes.size()) {
            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0 && !inQueue[p.pid]) {
                    queue.add(p); inQueue[p.pid] = true;
                }
            }
            if (queue.isEmpty()) { gantt.add(-1); time++; continue; }
            Process current = queue.poll(); inQueue[current.pid] = false;

            int execTime = Math.min(ts, current.remainingTime);
            for (int i = 0; i < execTime; i++) {
                gantt.add(current.pid); time++; current.remainingTime--;
                for (Process p : processes) {
                    if (p.arrivalTime == time && p.remainingTime > 0 && !inQueue[p.pid]) {
                        queue.add(p); inQueue[p.pid] = true;
                    }
                }
            }
            if (current.remainingTime > 0) { queue.add(current); inQueue[current.pid] = true; }
            else { current.completionTime = time; completed++; }
        }
        computeMetrics(processes);
        return gantt;
    }

    static List<Integer> multilevelQueue(List<Process> processes) {
        List<Process> high = new ArrayList<>();
        List<Process> low = new ArrayList<>();
        for (Process p : processes) {
            if (p.priority <= 2) high.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
            else low.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }
        List<Integer> gantt = new ArrayList<>();
        gantt.addAll(fcfs(high));
        gantt.addAll(roundRobin(low, 2));
        computeMetrics(processes);
        return gantt;
    }

    // ======================= Utils =======================
    static void computeMetrics(List<Process> processes) {
        for (Process p : processes) {
            p.turnaroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.burstTime;
        }
    }

    static void printProcesses(List<Process> processes) {
        System.out.printf("%-5s %-8s %-6s %-8s %-12s %-12s %-12s\n",
                "PID", "Arrival", "Burst", "Priority", "Completion", "Waiting", "Turnaround");
        for (Process p : processes) {
            System.out.printf("%-5d %-8d %-6d %-8d %-12d %-12d %-12d\n",
                    p.pid, p.arrivalTime, p.burstTime, p.priority,
                    p.completionTime, p.waitingTime, p.turnaroundTime);
        }
    }

    static void printGantt(List<Integer> gantt) {
        System.out.print("Gantt: ");
        for (int pid : gantt) {
            if (pid == -1) System.out.print("|Idle");
            else System.out.print("|P" + pid);
        }
        System.out.println("|");
    }

    static void printAverages(List<Process> processes) {
        double avgWT = processes.stream().mapToInt(p -> p.waitingTime).average().orElse(0);
        double avgTAT = processes.stream().mapToInt(p -> p.turnaroundTime).average().orElse(0);
        System.out.printf("➡ Average WT: %.2f | Average TAT: %.2f\n", avgWT, avgTAT);
    }

    static List<Process> cloneProcesses(List<Process> processes) {
        List<Process> clone = new ArrayList<>();
        for (Process p : processes)
            clone.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        return clone;
    }
}
