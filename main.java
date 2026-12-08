import java.util.Scanner;

class main {

    static final int SIZE = 10;


    
    static int[] table = new int[SIZE];

    
    static int[] queue = new int[SIZE];
    static int front = 0;
    static int rear = 0;
    static int queueCount = 0;

    
    static int hash1(int key) {
        return key % SIZE;
    }

    // Second hash function
    static int hash2(int key) {
        return 7 - (key % 7);
    }

    
    static void allocateSlot(int studentId) {

        int index = hash1(studentId);
        int step = hash2(studentId);

        for (int i = 0; i < SIZE; i++) {

            int newIndex = (index + i * step) % SIZE;

            
            if (table[newIndex] == studentId) {
                System.out.println("\nStudent already has an exam slot.");
                return;
            }

            
            if (table[newIndex] == 0 || table[newIndex] == -1) {

                table[newIndex] = studentId;

                
                queue[rear] = studentId;
                rear = (rear + 1) % SIZE;
                queueCount++;

                System.out.println("\nExam Slot Allocated Successfully!");
                System.out.println("Student ID : " + studentId);
                System.out.println("Slot Number: " + (newIndex + 1));

                return;
            }
        }

        System.out.println("\nNo exam slots available!");
    }

    
    static void searchStudent(int studentId) {

        int index = hash1(studentId);
        int step = hash2(studentId);

        for (int i = 0; i < SIZE; i++) {

            int newIndex = (index + i * step) % SIZE;

            if (table[newIndex] == studentId) {

                System.out.println("\nStudent Found!");
                System.out.println("Student ID : " + studentId);
                System.out.println("Slot Number: " + (newIndex + 1));

                return;
            }
        }

        System.out.println("\nStudent not found.");
    }

    
    static void cancelSlot(int studentId) {

        int index = hash1(studentId);
        int step = hash2(studentId);

        for (int i = 0; i < SIZE; i++) {

            int newIndex = (index + i * step) % SIZE;

            if (table[newIndex] == studentId) {

                // -1 means deleted slot
                table[newIndex] = -1;

                System.out.println("\nExam Slot Cancelled Successfully!");
                System.out.println("Student ID: " + studentId);

                return;
            }
        }

        System.out.println("\nStudent not found.");
    }

    
    static void displaySlots() {

        System.out.println("\n===== ALL EXAM SLOTS =====");

        for (int i = 0; i < SIZE; i++) {

            if (table[i] == 0 || table[i] == -1) {
                System.out.println("Slot " + (i + 1) + " : Empty");
            } else {
                System.out.println("Slot " + (i + 1)
                        + " : Student ID " + table[i]);
            }
        }
    }

    
    static void displayQueue() {

        System.out.println("\n===== EXAM SCHEDULING QUEUE =====");

        if (queueCount == 0) {
            System.out.println("Queue is empty.");
            return;
        }

        int position = front;

        for (int i = 0; i < queueCount; i++) {

            System.out.println((i + 1) + ". Student ID: " + queue[position]);

            position = (position + 1) % SIZE;
        }
    }

    
    static void serveNextStudent() {

        if (queueCount == 0) {
            System.out.println("\nNo students are waiting.");
            return;
        }

        while (queueCount > 0) {

            int studentId = queue[front];

            front = (front + 1) % SIZE;
            queueCount--;

            
            if (isStudentPresent(studentId)) {

                System.out.println("\n===== NEXT STUDENT =====");
                System.out.println("Student ID: " + studentId);
                System.out.println("Student is ready for the exam.");

                return;
            }
        }

        System.out.println("\nNo active students are waiting.");
    }

    
    static boolean isStudentPresent(int studentId) {

        int index = hash1(studentId);
        int step = hash2(studentId);

        for (int i = 0; i < SIZE; i++) {

            int newIndex = (index + i * step) % SIZE;

            if (table[newIndex] == studentId) {
                return true;
            }
        }

        return false;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n======================================");
            System.out.println("      ONLINE EXAM SLOT ALLOCATOR");
            System.out.println("======================================");
            System.out.println("1. Allocate Exam Slot");
            System.out.println("2. Search Student");
            System.out.println("3. Cancel Slot");
            System.out.println("4. Display All Slots");
            System.out.println("5. Display Exam Queue");
            System.out.println("6. Serve Next Student");
            System.out.println("7. Exit");

            System.out.print("\nEnter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Student ID: ");
                    int id1 = sc.nextInt();
                    allocateSlot(id1);
                    break;

                case 2:
                    System.out.print("Enter Student ID to search: ");
                    int id2 = sc.nextInt();
                    searchStudent(id2);
                    break;

                case 3:
                    System.out.print("Enter Student ID to cancel: ");
                    int id3 = sc.nextInt();
                    cancelSlot(id3);
                    break;

                case 4:
                    displaySlots();
                    break;

                case 5:
                    displayQueue();
                    break;

                case 6:
                    serveNextStudent();
                    break;

                case 7:
                    System.out.println("\nThank you for using Online Exam Slot Allocator!");
                    sc.close();
                    return;

                default:
                    System.out.println("\nInvalid choice! Please try again.");
            }
        }
    }
}