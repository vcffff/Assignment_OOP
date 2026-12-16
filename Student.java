import core.Errors;

public class Student {
    private static final int MIN_BAG_SIZE = 1;
    private static final int MAX_BAG_SIZE = 100;

    private String name;
    private int bagSize;
    private Locker locker;

    public Student(String name, int bagSize) {
        setName(name);
        validateBagSize(bagSize);
        this.bagSize = bagSize;
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) {
            throw Errors.argument("student name must not be empty");
        }
        this.name = name.trim();
    }

    public void setBagSize(int bagSize) {
        validateBagSize(bagSize);
        if (locker != null && bagSize > locker.getSize()) {
            throw Errors.argument("bag size exceeds the assigned locker size");
        }
        this.bagSize = bagSize;
    }

    public boolean hasLocker() {
        return locker != null;
    }

    void assignLocker(Locker locker) {
        if (hasLocker()) {
            throw Errors.state(name + " already has a locker");
        }
        this.locker = locker;
    }

    void releaseLocker() {
        this.locker = null;
    }

    private void validateBagSize(int bagSize) {
        if (bagSize < MIN_BAG_SIZE || bagSize > MAX_BAG_SIZE) {
            throw Errors.argument(
                "a bag must have " + MIN_BAG_SIZE + "-" + MAX_BAG_SIZE + "l"
            );
        }
    }
}
