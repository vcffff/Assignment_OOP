import core.Errors;

public class LockerRoom {
    private static final String SEP = System.lineSeparator();
    private static final int MAX_CAPACITY = 10000;

    private final Locker[] lockers;
    private int count;
    private int nextNumber;

    public LockerRoom(int capacity) {
        if (capacity <= 0) {
            throw Errors.argument("locker room capacity must be greater than 0");
        }
        if (capacity > MAX_CAPACITY) {
            throw Errors.argument("locker room capacity must not exceed " + MAX_CAPACITY);
        }
        this.lockers = new Locker[capacity];
        this.count = 0;
        this.nextNumber = 1;
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return lockers.length;
    }

    public Locker addLocker(int size) {
        if (count >= lockers.length) {
            throw Errors.state("locker room is full");
        }
        Locker locker = new Locker(nextNumber, size);
        lockers[count] = locker;
        count++;
        nextNumber++;
        return locker;
    }

    private int findStudentLockerIndex(String studentName) {
        if (studentName == null) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            Student owner = lockers[i].getOwner();
            if (owner != null && owner.getName().equals(studentName)) {
                return i;
            }
        }
        return -1;
    }

    public Locker put(Student student) {
        if (student == null) {
            throw Errors.argument("student must not be null");
        }
        String studentName = student.getName();
        int lockerIndex = findStudentLockerIndex(studentName);
        boolean alreadyHasLocker = lockerIndex != -1 || student.hasLocker();

        if (alreadyHasLocker) {
            throw Errors.state(studentName + " already has a locker");
        }

        Locker selectedLocker = null;

        for (int i = 0; i < count; i++) {
            Locker currentLocker = lockers[i];
            boolean bagFits = student.getBagSize() <= currentLocker.getSize();

            if (currentLocker.isFree() && bagFits) {
                if (selectedLocker == null) {
                    selectedLocker = currentLocker;
                } else if (currentLocker.getSize() < selectedLocker.getSize()) {
                    selectedLocker = currentLocker;
                }
            }
        }

        if (selectedLocker == null) {
            throw Errors.state("no free locker for " + student.getName());
        }

        selectedLocker.put(student);
        return selectedLocker;
    }

    public Locker take(String studentName) {
        int index = findStudentLockerIndex(studentName);
        if (index == -1) {
            throw Errors.state(studentName + " has no locker");
        }
        Locker target = lockers[index];
        target.take();
        return target;
    }

    public int findLockerNumber(String studentName) {
        int index = findStudentLockerIndex(studentName);
        if (index == -1) {
            throw Errors.state(studentName + " has no locker");
        }
        return lockers[index].getNumber();
    }

    public String getStatusText() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                text.append(SEP);
            }
            text.append(lockers[i].formatStatus());
        }
        return text.toString();
    }

    public String getReportText() {
        StringBuilder text = new StringBuilder();
        int occupiedCount = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        int emptyVolume = 0;

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                text.append(SEP);
            }
            Locker locker = lockers[i];
            text.append(locker.formatReportLine());
            if (locker.isFree()) {
                freeVolume += locker.getSize();
            } else {
                occupiedCount++;
                int bag = locker.getOwner().getBagSize();
                int empty = locker.getEmptySpace();
                occupiedVolume += locker.getSize();
                bagsVolume += bag;
                emptyVolume += empty;
            }
        }

        if (count > 0) {
            text.append(SEP);
        }
        text.append("Occupied lockers: ").append(occupiedCount).append(" of ").append(count).append(SEP);
        text.append("Free volume: ").append(freeVolume).append(SEP);
        text.append("Occupied volume: ").append(occupiedVolume)
          .append(" (bags ").append(bagsVolume)
          .append(", empty ").append(emptyVolume).append(")");
        return text.toString();
    }
}
