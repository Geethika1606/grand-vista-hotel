import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String name;

    public Person(String name) {
        this.name = name;
    }

    public abstract void displayRole();

    public String getName() {
        return name;
    }
}