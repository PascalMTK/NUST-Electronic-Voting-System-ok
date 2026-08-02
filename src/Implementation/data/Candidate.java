package Implementation.data;

/** Plain data holder for one candidate row, joined with its election name. */
public class Candidate {

    private final int id;
    private final String studentNumber;
    private final String name;
    private final String bio;
    private final String position;
    private final String course;
    private final String yearOfStudy;
    private final String slogan;
    private final String photoPath;
    private final String status;
    private final int voteCount;
    private final int electionId;
    private final String electionName;

    public Candidate(int id, String studentNumber, String name, String bio, String position, String course,
                      String yearOfStudy, String slogan, String photoPath, String status, int voteCount,
                      int electionId, String electionName) {
        this.id = id;
        this.studentNumber = studentNumber;
        this.name = name;
        this.bio = bio;
        this.position = position;
        this.course = course;
        this.yearOfStudy = yearOfStudy;
        this.slogan = slogan;
        this.photoPath = photoPath;
        this.status = status;
        this.voteCount = voteCount;
        this.electionId = electionId;
        this.electionName = electionName;
    }

    public int getId() {
        return id;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getName() {
        return name;
    }

    public String getBio() {
        return bio;
    }

    public String getPosition() {
        return position;
    }

    public String getCourse() {
        return course;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public String getSlogan() {
        return slogan;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public String getStatus() {
        return status;
    }

    public boolean isApproved() {
        return "APPROVED".equals(status);
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isRejected() {
        return "REJECTED".equals(status);
    }

    public int getVoteCount() {
        return voteCount;
    }

    public int getElectionId() {
        return electionId;
    }

    public String getElectionName() {
        return electionName;
    }
}
