import java.util.Scanner;
import core.Errors;

public class Main {
    private LockerRoom room;

    public static void main(String[] args) {
        Main program = new Main();
        program.run();
    }

    private void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\s+");
                try {
                    processCommand(parts, scanner);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    private void processCommand(String[] parts, Scanner scanner) {
        String command = parts[0];

        if (isInt(command)) {
            createRoom(parts, scanner);
        } else if (command.equals("put")) {
            putBag(parts);
        } else if (command.equals("take")) {
            takeBag(parts);
        } else if (command.equals("where")) {
            showLockerNumber(parts);
        } else if (command.equals("status")) {
            requireRoom();
            requireNoArguments(parts);
            System.out.println(room.getStatusText());
        } else if (command.equals("report")) {
            requireRoom();
            requireNoArguments(parts);
            System.out.println(room.getReportText());
        } else if (command.equals("day")) {
            if (parts.length != 2 || !parts[1].matches("\\d{6}")) {
                throw Errors.argument("barcode must be exactly 6 digits");
            }
            runTask4(parts[1]);
        } else if (command.equals("run-tests")) {
            requireNoArguments(parts);
            LockerTests.run();
        } else {
            throw Errors.argument("unknown command");
        }
    }

    private void createRoom(String[] parts, Scanner scanner) {
        if (parts.length != 1) {
            throw Errors.argument("enter only the locker room capacity");
        }
        int capacity = readInt(parts[0], "invalid locker room capacity");
        String sizesLine = "";
        if (scanner.hasNextLine()) {
            sizesLine = scanner.nextLine().trim();
        }

        LockerRoom newRoom = new LockerRoom(capacity);
        String[] sizes = new String[0];
        if (!sizesLine.isEmpty()) {
            sizes = sizesLine.split("\\s+");
        }
        if (sizes.length != capacity) {
            throw Errors.argument("expected " + capacity + " locker sizes");
        }

        for (String sizeText : sizes) {
            int size = readInt(sizeText, "a locker size must be 1-100");
            newRoom.addLocker(size);
        }

        room = newRoom;
        System.out.println(room.getStatusText());
    }

    private void putBag(String[] parts) {
        requireRoom();
        if (parts.length != 3) {
            throw Errors.argument("invalid put command");
        }
        String name = parts[1];
        int bagSize = readInt(parts[2], "invalid put command");
        Student student = new Student(name, bagSize);
        Locker assigned = room.put(student);
        System.out.println(student.getName() + " -> locker "
            + assigned.getNumber() + " (" + assigned.getSize() + "l)");
    }

    private void takeBag(String[] parts) {
        requireRoom();
        if (parts.length != 2) {
            throw Errors.argument("invalid take command");
        }
        String name = parts[1];
        Locker freed = room.take(name);
        System.out.println(name + " took the bag from locker " + freed.getNumber());
    }

    private void showLockerNumber(String[] parts) {
        requireRoom();
        if (parts.length != 2) {
            throw Errors.argument("invalid where command");
        }
        String name = parts[1];
        int lockerNumber = room.findLockerNumber(name);
        System.out.println(name + ": locker " + lockerNumber);
    }

    private void requireRoom() {
        if (room == null) {
            throw Errors.state("locker room is not initialized");
        }
    }

    private void requireNoArguments(String[] parts) {
        if (parts.length != 1) {
            throw Errors.argument("invalid " + parts[0] + " command");
        }
    }

    private static int readInt(String text, String errorMessage) {
        if (!isInt(text)) {
            throw Errors.argument(errorMessage);
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw Errors.argument(errorMessage);
        }
    }

    private static void runTask4(String barcode) {
        LockerRoom dayRoom = createSampleRoom();

        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            int bagSize = (digit + 1) * 5;
            String studentName = "S" + (i + 1);
            try {
                Locker locker = dayRoom.put(new Student(studentName, bagSize));
                System.out.println(studentName + " (" + bagSize + "l) -> locker "
                    + locker.getNumber() + " (" + locker.getSize() + "l)");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        for (String name : new String[]{"S2", "S5"}) {
            try {
                Locker locker = dayRoom.take(name);
                System.out.println(name + " took the bag from locker " + locker.getNumber());
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        String[] extraNames = {"S7", "S8"};
        int[] extraBags = {40, 15};
        for (int i = 0; i < extraNames.length; i++) {
            try {
                Locker locker = dayRoom.put(new Student(extraNames[i], extraBags[i]));
                System.out.println(extraNames[i] + " (" + extraBags[i] + "l) -> locker "
                    + locker.getNumber() + " (" + locker.getSize() + "l)");
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        System.out.println(dayRoom.getReportText());
    }

    static LockerRoom createSampleRoom() {
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int s : sizes) {
            room.addLocker(s);
        }

        return room;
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
