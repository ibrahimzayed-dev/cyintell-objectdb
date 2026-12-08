package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * A Cyintell engineer. Engineers work on many projects and a project has many
 * engineers (many-to-many, inverse side).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Engineer.findAll",
                query = "SELECT e FROM Engineer e ORDER BY e.fullName"),
    @NamedQuery(name = "Engineer.findBySpecialization",
                query = "SELECT e FROM Engineer e WHERE e.specialization = :spec ORDER BY e.fullName"),
    @NamedQuery(name = "Engineer.findWithoutProjects",
                query = "SELECT e FROM Engineer e LEFT JOIN e.projects p WHERE p IS NULL ORDER BY e.fullName"),
    @NamedQuery(name = "Engineer.salaryByRole",
                query = "SELECT e.role, COUNT(e), AVG(e.monthlySalary) FROM Engineer e "
                      + "GROUP BY e.role ORDER BY COUNT(e) DESC")
})
public class Engineer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private String fullName;
    private String role;
    private String specialization;
    private String certification;
    private double monthlySalary;

    @Temporal(TemporalType.DATE)
    private Date hireDate;

    @ManyToMany(mappedBy = "engineers")
    private Set<Project> projects = new LinkedHashSet<Project>();

    public Engineer() {
    }

    public Engineer(String fullName, String role, String specialization,
                    String certification, double monthlySalary, Date hireDate) {
        this.fullName = fullName;
        this.role = role;
        this.specialization = specialization;
        this.certification = certification;
        this.monthlySalary = monthlySalary;
        this.hireDate = hireDate;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getCertification() { return certification; }
    public void setCertification(String certification) { this.certification = certification; }
    public double getMonthlySalary() { return monthlySalary; }
    public void setMonthlySalary(double monthlySalary) { this.monthlySalary = monthlySalary; }
    public Date getHireDate() { return hireDate; }
    public void setHireDate(Date hireDate) { this.hireDate = hireDate; }
    public Set<Project> getProjects() { return projects; }

    @Override
    public String toString() {
        return fullName + " - " + role;
    }
}
