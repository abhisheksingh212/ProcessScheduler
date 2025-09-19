# Process Scheduler  

This project implements **6 CPU Scheduling Algorithms** in Java:  

- First Come First Serve (FCFS)  
- Shortest Job First (SJF)  
- Shortest Remaining Time First (SRTF)  
- Priority Scheduling  
- Round Robin (RR)  
- Multilevel Queue Scheduling  

---

## 🚀 How to Run
```bash
javac CompleteScheduler.java
java CompleteScheduler
```

Scheduling Formulas

For each process i:

Completion Time (CT)

CT[i] = Time when process i finishes


Turnaround Time (TAT)

TAT[i] = CT[i] - AT[i]


(AT = Arrival Time)

Waiting Time (WT)

WT[i] = TAT[i] - BT[i]


(BT = Burst Time)

Response Time (RT) (for preemptive algorithms like SRTF, RR, Priority)

RT[i] = First time CPU is allocated to process i - AT[i]


Average Turnaround Time (Avg TAT)

Avg TAT = (Σ TAT[i]) / n


Average Waiting Time (Avg WT)

Avg WT = (Σ WT[i]) / n

⚡ Performance Metrics

CPU Utilization = (Busy Time / Total Time) × 100

(Busy Time = total time CPU was executing processes)

Throughput = (Number of processes completed) / (Total Time)

Average Response Time (ART)

ART = (Σ RT[i]) / n

⚙️ Algorithms Overview

FCFS – Non-preemptive, processes are scheduled in the order they arrive.

SJF – Non-preemptive, process with the smallest burst time is scheduled first.

SRTF – Preemptive version of SJF, selects the process with the shortest remaining burst time.

Priority Scheduling – Preemptive, process with the highest priority (smallest priority number) is selected.

Round Robin (RR) – Preemptive, each process gets CPU for a fixed time slice (quantum).

Multilevel Queue (MLQ) – Processes are divided into queues; high-priority runs FCFS, low-priority runs RR.

📌 Example (Formulas in Action)

If:

AT = {0, 1, 2}

BT = {5, 3, 8}

Then after FCFS scheduling:

P1 → CT = 5, TAT = 5, WT = 0

P2 → CT = 8, TAT = 7, WT = 4

P3 → CT = 16, TAT = 14, WT = 6

Average Metrics:

Avg TAT = (5 + 7 + 14) / 3 = 8.67

Avg WT = (0 + 4 + 6) / 3 = 3.33

CPU Utilization ≈ 100% (no idle time)

Throughput = 3 / 16 = 0.1875 processes/unit time
