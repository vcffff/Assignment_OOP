public class Student {
    public static final int MIN_BAG_SIZE = 1;
    public static final int MAX_BAG_SIZE = 100;

    private String name;
    private int bagSize;

    public Student(String name, int bagSize) {
        setName(name);
        setBagSize(bagSize);
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Error: student name must not be empty");
        }
        this.name = name.trim();
    }

    public void setBagSize(int bagSize) {
        if (bagSize < MIN_BAG_SIZE || bagSize > MAX_BAG_SIZE) {
            throw new IllegalArgumentException(
                "Error: a bag must have " + MIN_BAG_SIZE + "-" + MAX_BAG_SIZE + "l"
            );
        }
        this.bagSize = bagSize;
    }
}
