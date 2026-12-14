public class Locker {
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    private final int number;
    private final int size;
    private Student owner;

    public Locker(int number, int size) {
        if (number <= 0) {
            throw new IllegalArgumentException("Error: locker number must be positive");
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException(
                "Error: a locker size must be " + MIN_SIZE + "-" + MAX_SIZE
            );
        }
        this.number = number;
        this.size = size;
        this.owner = null;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    public boolean isFree() {
        return owner == null;
    }

    public int getEmptySpace() {
        if (isFree()) {
            return size;
        }
        return size - owner.getBagSize();
    }

    public void put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Error: student must not be null");
        }
        if (!isFree()) {
            throw new IllegalStateException("Error: locker " + number + " is already occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException(
                "Error: bag size (" + student.getBagSize() + "l) exceeds locker " + number + " size (" + size + "l)"
            );
        }
        this.owner = student;
    }

    public Student take() {
        if (isFree()) {
            throw new IllegalStateException("Error: locker " + number + " is already free");
        }
        Student currentOwner = this.owner;
        this.owner = null;
        return currentOwner;
    }

    public String formatStatus() {
        String base = "Locker " + number + " (" + size + "l): ";
        if (isFree()) {
            return base + "free";
        }
        return base + owner.getName() + ", bag " + owner.getBagSize() + "l";
    }

    public String formatReportLine() {
        if (isFree()) {
            return formatStatus();
        }
        return formatStatus() + ", empty " + getEmptySpace() + "l";
    }
}
