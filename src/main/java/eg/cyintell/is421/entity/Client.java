package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * A company that contracts Cyintell for IT infrastructure and security work.
 * One client has many projects (one-to-many).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Client.findAll",
                query = "SELECT c FROM Client c ORDER BY c.name"),
    @NamedQuery(name = "Client.findByIndustry",
                query = "SELECT c FROM Client c WHERE c.industry = :industry ORDER BY c.name"),
    @NamedQuery(name = "Client.countByCity",
                query = "SELECT c.city, COUNT(c) FROM Client c GROUP BY c.city ORDER BY COUNT(c) DESC")
})
public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private String industry;
    private String contactPerson;
    private String email;
    private String phone;
    private String city;

    @Temporal(TemporalType.DATE)
    private Date clientSince;

    /** Inverse side of the Client 1..* Project relation. */
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    private List<Project> projects = new ArrayList<Project>();

    public Client() {
    }

    public Client(String name, String industry, String contactPerson,
                  String email, String phone, String city, Date clientSince) {
        this.name = name;
        this.industry = industry;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.clientSince = clientSince;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Date getClientSince() { return clientSince; }
    public void setClientSince(Date clientSince) { this.clientSince = clientSince; }
    public List<Project> getProjects() { return projects; }

    public void addProject(Project project) {
        projects.add(project);
        project.setClient(this);
    }

    @Override
    public String toString() {
        return name + " (" + industry + ", " + city + ")";
    }
}
