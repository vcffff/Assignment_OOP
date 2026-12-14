public class LockerRoom {
    private static final String SEP = System.lineSeparator();

    private final Locker[] lockers;
    private int count;
    private int nextNumber;

    public LockerRoom(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Error: locker room capacity must be greater than 0");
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
            throw new IllegalStateException("Error: locker room is full");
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
            throw new IllegalArgumentException("Error: student must not be null");
        }
        if (findStudentLockerIndex(student.getName()) != -1) {
            throw new IllegalStateException("Error: " + student.getName() + " already has a locker");
        }

        int bestIndex = -1;
        int bestSize = Integer.MAX_VALUE;

        for (int i = 0; i < count; i++) {
            Locker candidate = lockers[i];
            if (candidate.isFree() && candidate.getSize() >= student.getBagSize()) {
                // Rule 2: smallest free locker fitting the bag; smaller number wins ties.
                // Iterating in ascending locker number order means strict '<' keeps the smaller number.
                if (candidate.getSize() < bestSize) {
                    bestSize = candidate.getSize();
                    bestIndex = i;
                }
            }
        }

        if (bestIndex == -1) {
            throw new IllegalStateException("Error: no free locker for " + student.getName());
        }

        lockers[bestIndex].put(student);
        return lockers[bestIndex];
    }

    public Locker take(String studentName) {
        int index = findStudentLockerIndex(studentName);
        if (index == -1) {
            throw new IllegalStateException("Error: " + studentName + " has no locker");
        }
        Locker target = lockers[index];
        target.take();
        return target;
    }

    public int findLockerNumber(String studentName) {
        int index = findStudentLockerIndex(studentName);
        if (index == -1) {
            throw new IllegalStateException("Error: " + studentName + " has no locker");
        }
        return lockers[index].getNumber();
    }

    public String getStatusText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(SEP);
            }
            sb.append(lockers[i].formatStatus());
        }
        return sb.toString();
    }

    public String getReportText() {
        StringBuilder sb = new StringBuilder();
        int occupiedCount = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        int emptyVolume = 0;

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(SEP);
            }
            Locker locker = lockers[i];
            sb.append(locker.formatReportLine());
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
            sb.append(SEP);
        }
        sb.append("Occupied lockers: ").append(occupiedCount).append(" of ").append(count).append(SEP);
        sb.append("Free volume: ").append(freeVolume).append(SEP);
        sb.append("Occupied volume: ").append(occupiedVolume)
          .append(" (bags ").append(bagsVolume)
          .append(", empty ").append(emptyVolume).append(")");
        return sb.toString();
    }
}
