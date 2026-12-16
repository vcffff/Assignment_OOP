public class LockerTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        if (run() > 0) {
            System.exit(1);
        }
    }

    public static int run() {
        passed = 0;
        failed = 0;
        LockerRoom room = Main.createSampleRoom();

        check("T1 put Aliya 15", "Aliya -> locker 2 (20l)", tryPut(room, "Aliya", 15));
        check("T2 put Dana 20 (exact fit)", "Dana -> locker 3 (20l)", tryPut(room, "Dana", 20));
        check("T3 put Timur 90", "Error: no free locker for Timur", tryPut(room, "Timur", 90));
        check("T4 put Aliya 5", "Error: Aliya already has a locker", tryPut(room, "Aliya", 5));
        check("T5 put Erlan 120", "Error: a bag must have 1-100l", tryPut(room, "Erlan", 120));
        check("T6 put Marat 0", "Error: a bag must have 1-100l", tryPut(room, "Marat", 0));
        check("T7 take Bob", "Error: Bob has no locker", tryTake(room, "Bob"));
        expectError("T8 addLocker(0)", "Error: a locker size must be 1-100",
            () -> new LockerRoom(1).addLocker(0));
        check("T9 take Aliya", "Aliya took the bag from locker 2", tryTake(room, "Aliya"));
        check("T10 reuse locker", "Bob -> locker 2 (20l)", tryPut(room, "Bob", 20));

        LockerRoom boundaries = new LockerRoom(2);
        boundaries.addLocker(1);
        boundaries.addLocker(100);
        check("T11 minimum size", "Min -> locker 1 (1l)", tryPut(boundaries, "Min", 1));
        check("T12 maximum size", "Max -> locker 2 (100l)", tryPut(boundaries, "Max", 100));
        expectError("T13 room full", "Error: locker room is full", () -> boundaries.addLocker(10));
        expectError("T14 zero capacity", "Error: locker room capacity must be greater than 0",
            () -> new LockerRoom(0));
        expectError("T15 huge capacity", "Error: locker room capacity must not exceed 10000",
            () -> new LockerRoom(Integer.MAX_VALUE));
        expectError("T16 empty name", "Error: student name must not be empty",
            () -> new Student("  ", 10));
        expectError("T17 null student", "Error: student must not be null", () -> room.put(null));

        Student changing = new Student("Changing", 10);
        Locker first = new Locker(1, 20);
        Locker second = new Locker(2, 30);
        first.put(changing);
        expectError("T18 enlarge stored bag", "Error: bag size exceeds the assigned locker size",
            () -> changing.setBagSize(100));
        check("T19 rejected change preserves state", "10", String.valueOf(first.getEmptySpace()));
        expectError("T20 same student in two lockers", "Error: Changing already has a locker",
            () -> second.put(changing));
        check("T21 rejected put preserves free locker", "true", String.valueOf(second.isFree()));
        first.take();
        changing.setBagSize(30);
        second.put(changing);
        check("T22 reassignment after take", "0", String.valueOf(second.getEmptySpace()));
        changing.setBagSize(15);
        check("T23 valid stored bag change", "15", String.valueOf(second.getEmptySpace()));
        expectError("T24 occupied locker", "Error: locker 2 is already occupied",
            () -> second.put(new Student("Other", 1)));
        expectError("T25 take free locker", "Error: locker 1 is already free", () -> first.take());

        LockerRoom reportRoom = Main.createSampleRoom();
        reportRoom.put(new Student("Aliya", 15));
        reportRoom.put(new Student("Dias", 25));
        reportRoom.put(new Student("Erlan", 18));
        String separator = System.lineSeparator();
        String expectedReport = String.join(separator,
            "Locker 1 (10l): free",
            "Locker 2 (20l): Aliya, bag 15l, empty 5l",
            "Locker 3 (20l): Erlan, bag 18l, empty 2l",
            "Locker 4 (30l): Dias, bag 25l, empty 5l",
            "Locker 5 (50l): free",
            "Locker 6 (80l): free",
            "Occupied lockers: 3 of 6",
            "Free volume: 140",
            "Occupied volume: 70 (bags 58, empty 12)");
        check("T26 Task 3 full report", expectedReport, reportRoom.getReportText());
        check("T27 find Dias", "4", String.valueOf(reportRoom.findLockerNumber("Dias")));
        expectError("T28 missing student", "Error: Bob has no locker",
            () -> reportRoom.findLockerNumber("Bob"));

        LockerRoom retry = new LockerRoom(2);
        retry.addLocker(10);
        expectError("T29 invalid add", "Error: a locker size must be 1-100", () -> retry.addLocker(-50));
        check("T30 invalid add preserves count", "1", String.valueOf(retry.getCount()));
        check("T31 invalid add preserves number", "2", String.valueOf(retry.addLocker(20).getNumber()));
        System.out.println("Tests: " + passed + " passed, " + failed + " failed");
        return failed;
    }

    private static String tryPut(LockerRoom room, String name, int bagSize) {
        try {
            Locker locker = room.put(new Student(name, bagSize));
            return name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + "l)";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    private static String tryTake(LockerRoom room, String name) {
        try {
            Locker locker = room.take(name);
            return name + " took the bag from locker " + locker.getNumber();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    private static void expectError(String input, String expected, Runnable action) {
        String actual = "No error";
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            actual = e.getMessage();
        }
        check(input, expected, actual);
    }

    private static void check(String input, String expected, String actual) {
        boolean matches = expected.equals(actual);
        if (matches) {
            passed++;
        } else {
            failed++;
        }
        System.out.println(input);
        System.out.println("Expected: " + expected);
        System.out.println("Actual: " + actual);
        if (matches) {
            System.out.println("Result: PASS");
        } else {
            System.out.println("Result: FAIL");
        }
    }
}
