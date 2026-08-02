package Implementation.data;

/** Plain data holder for one election / vote type created by an admin. */
public class Election {

    private final int id;
    private final String name;
    private final String description;
    private final String status;

    public Election(int id, String name, String description, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    @Override
    public String toString() {
        return name;
    }
}
