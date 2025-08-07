package student;

public class Teacher {
    private String name, esn, department, email, designation;
    private double experience;

    public Teacher(String name, String esn, String department, String email, double experience, String designation) {
        this.name = name;
        this.esn = esn;
        this.department = department;
        this.email = email;
        this.experience = experience;
        this.designation = designation;
    }

    public String getName() { return name; }
    public String getEsn() { return esn; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public double getExperience() { return experience; }
    public String getDesignation() { return designation; }
}
