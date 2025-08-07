package student;

public class Student {
    private String name, rollNo, department, email;
    private double cgpa;

    public Student(String name, String rollNo, String department, String email, double cgpa) {
        this.name = name;
        this.rollNo = rollNo;
        this.department = department;
        this.email = email;
        this.cgpa = cgpa;
    }

    public String getName() { return name; }
    public String getRollNo() { return rollNo; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public double getCgpa() { return cgpa; }
}
