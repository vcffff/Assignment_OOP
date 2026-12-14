import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LockerRoom room = null;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String cmd = parts[0];

            if (cmd.equals("init")) {
                if (parts.length != 2 || !isInt(parts[1])) {
                    System.out.println("Error: invalid init command");
                    continue;
                }
                int capacity = Integer.parseInt(parts[1]);

                // Always consume the sizes line, even if the capacity is rejected.
                String sizesLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

                try {
                    room = new LockerRoom(capacity);
                } catch (RuntimeException e) {
                    System.out.println(e.getMessage());
                    room = null;
                    continue;
                }

                String[] sizeTokens = sizesLine.isEmpty() ? new String[0] : sizesLine.split("\\s+");
                if (sizeTokens.length != capacity) {
                    System.out.println("Error: expected " + capacity + " locker sizes");
                    room = null;
                    continue;
                }

                boolean allValid = true;
                for (String token : sizeTokens) {
                    if (!isInt(token)) {
                        System.out.println("Error: a locker size must be 1-100");
                        allValid = false;
                        break;
                    }
                    try {
                        room.addLocker(Integer.parseInt(token));
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        allValid = false;
                        break;
                    }
                }

                if (allValid) {
                    System.out.println(room.getStatusText());
                } else {
                    room = null;
                }
            } else if (cmd.equals("put")) {
                if (room == null) {
                    System.out.println("Error: locker room is not initialized");
                    continue;
                }
                if (parts.length != 3 || !isInt(parts[2])) {
                    System.out.println("Error: invalid put command");
                    continue;
                }
                String name = parts[1];
                int bagSize = Integer.parseInt(parts[2]);
                try {
                    Student student = new Student(name, bagSize);
                    Locker assigned = room.put(student);
                    System.out.println(student.getName() + " -> locker "
                        + assigned.getNumber() + " (" + assigned.getSize() + "l)");
                } catch (RuntimeException e) {
                    System.out.println(e.getMessage());
                }
            } else if (cmd.equals("take")) {
                if (room == null) {
                    System.out.println("Error: locker room is not initialized");
                    continue;
                }
                if (parts.length != 2) {
                    System.out.println("Error: invalid take command");
                    continue;
                }
                String name = parts[1];
                try {
                    Locker freed = room.take(name);
                    System.out.println(name + " took the bag from locker " + freed.getNumber());
                } catch (RuntimeException e) {
                    System.out.println(e.getMessage());
                }
            } else if (cmd.equals("where")) {
                if (room == null) {
                    System.out.println("Error: locker room is not initialized");
                    continue;
                }
                if (parts.length != 2) {
                    System.out.println("Error: invalid where command");
                    continue;
                }
                String name = parts[1];
                try {
                    int lockerNum = room.findLockerNumber(name);
                    System.out.println(name + ": locker " + lockerNum);
                } catch (RuntimeException e) {
                    System.out.println(e.getMessage());
                }
            } else if (cmd.equals("status")) {
                if (room == null) {
                    System.out.println("Error: locker room is not initialized");
                    continue;
                }
                System.out.println(room.getStatusText());
            } else if (cmd.equals("report")) {
                if (room == null) {
                    System.out.println("Error: locker room is not initialized");
                    continue;
                }
                System.out.println(room.getReportText());
            } else if (cmd.equals("day")) {
                if (parts.length != 2 || !parts[1].matches("\\d{6}")) {
                    System.out.println("Error: barcode must be exactly 6 digits");
                    continue;
                }
                runTask4(parts[1]);
            } else if (cmd.equals("run-tests")) {
                runSampleTests();
            } else {
                System.out.println("Error: unknown command");
            }
        }
        scanner.close();
    }

    private static void runTask4(String barcode) {
        LockerRoom dayRoom = new LockerRoom(6);
        int[] initialSizes = {10, 20, 20, 30, 50, 80};
        for (int s : initialSizes) {
            dayRoom.addLocker(s);
        }

        // Step 1: S1..S6 put bags derived from the barcode digits.
        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            int bagSize = (digit + 1) * 5;
            String studentName = "S" + (i + 1);
            try {
                Locker l = dayRoom.put(new Student(studentName, bagSize));
                System.out.println(studentName + " (" + bagSize + "l) -> locker "
                    + l.getNumber() + " (" + l.getSize() + "l)");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        // Step 2: S2 and S5 take their bags.
        for (String name : new String[]{"S2", "S5"}) {
            try {
                Locker l = dayRoom.take(name);
                System.out.println(name + " took the bag from locker " + l.getNumber());
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        // Step 3: S7 puts 40l, S8 puts 15l.
        String[] extraNames = {"S7", "S8"};
        int[] extraBags = {40, 15};
        for (int i = 0; i < extraNames.length; i++) {
            try {
                Locker l = dayRoom.put(new Student(extraNames[i], extraBags[i]));
                System.out.println(extraNames[i] + " (" + extraBags[i] + "l) -> locker "
                    + l.getNumber() + " (" + l.getSize() + "l)");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        // Step 4: Print the final report.
        System.out.println(dayRoom.getReportText());
    }

    private static void runSampleTests() {
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int s : sizes) {
            room.addLocker(s);
        }

        check("T1", "put Aliya 15", "Aliya -> locker 2 (20l)", tryPut(room, "Aliya", 15));
        check("T2", "put Dana 20", "Dana -> locker 3 (20l)", tryPut(room, "Dana", 20));
        check("T3", "put Timur 90", "Error: no free locker for Timur", tryPut(room, "Timur", 90));
        check("T4", "put Aliya 5", "Error: Aliya already has a locker", tryPut(room, "Aliya", 5));
        check("T5", "put Erlan 120", "Error: a bag must have 1-100l", tryPut(room, "Erlan", 120));
        check("T6", "put Marat 0", "Error: a bag must have 1-100l", tryPut(room, "Marat", 0));
        check("T7", "take Bob", "Error: Bob has no locker", tryTake(room, "Bob"));
        check("T8", "init size 0", "Error: a locker size must be 1-100", tryAddLocker(0));
    }

    private static String tryPut(LockerRoom room, String name, int bagSize) {
        try {
            Locker l = room.put(new Student(name, bagSize));
            return name + " -> locker " + l.getNumber() + " (" + l.getSize() + "l)";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    private static String tryTake(LockerRoom room, String name) {
        try {
            Locker l = room.take(name);
            return name + " took the bag from locker " + l.getNumber();
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    private static String tryAddLocker(int size) {
        try {
            new LockerRoom(1).addLocker(size);
            return "created";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    private static void check(String id, String input, String expected, String actual) {
        if (expected.equals(actual)) {
            System.out.println(id + " " + input + " -> " + actual + " [PASS]");
        } else {
            System.out.println(id + " " + input + " -> " + actual
                + " [FAIL, expected: " + expected + "]");
        }
    }

    private static boolean isInt(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        int start = (s.charAt(0) == '-') ? 1 : 0;
        if (start == s.length()) {
            return false;
        }
        for (int i = start; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
