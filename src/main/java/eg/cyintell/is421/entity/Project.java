package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * A delivered engagement: for one client, using a set of engineers and a set of
 * installed systems, billed through invoices.
 *
 * Relations:
 *   Project *..1 Client      (owning side)
 *   Project *..* Engineer    (owning side, join table PROJECT_ENGINEER)
 *   Project *..* ServiceItem (owning side, join table PROJECT_SERVICE)
 *   Project 1..* Invoice     (inverse side)
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Project.findAll",
                query = "SELECT p FROM Project p ORDER BY p.code"),
    @NamedQuery(name = "Project.findByStatus",
                query = "SELECT p FROM Project p WHERE p.status = :status ORDER BY p.budget DESC"),
    @NamedQuery(name = "Project.findByClientName",
                query = "SELECT p FROM Project p WHERE p.client.name LIKE :name ORDER BY p.startDate DESC"),
    @NamedQuery(name = "Project.findAboveBudget",
                query = "SELECT p FROM Project p WHERE p.budget > :minBudget ORDER BY p.budget DESC"),
    @NamedQuery(name = "Project.budgetSummary",
                query = "SELECT COUNT(p), SUM(p.budget), AVG(p.budget), MIN(p.budget), MAX(p.budget) "
                      + "FROM Project p"),
    @NamedQuery(name = "Project.budgetByStatus",
                query = "SELECT p.status, COUNT(p), SUM(p.budget), AVG(p.budget) FROM Project p "
                      + "GROUP BY p.status ORDER BY SUM(p.budget) DESC"),
    @NamedQuery(name = "Project.servicesPerProject",
                query = "SELECT p.code, COUNT(s) FROM Project p JOIN p.services s "
                      + "GROUP BY p.code ORDER BY COUNT(s) DESC"),
    @NamedQuery(name = "Project.engineerWorkload",
                query = "SELECT e.fullName, COUNT(p) FROM Project p JOIN p.engineers e "
                      + "GROUP BY e.fullName ORDER BY COUNT(p) DESC, e.fullName")
})
public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private String code;
    private String title;
    private double budget;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @Temporal(TemporalType.DATE)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    private Date endDate;

    @ManyToOne
    private Client client;

    @ManyToMany
    @JoinTable(name = "PROJECT_ENGINEER")
    private Set<Engineer> engineers = new LinkedHashSet<Engineer>();

    @ManyToMany
    @JoinTable(name = "PROJECT_SERVICE")
    private Set<ServiceItem> services = new LinkedHashSet<ServiceItem>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<Invoice> invoices = new ArrayList<Invoice>();

    public Project() {
    }

    public Project(String code, String title, double budget, ProjectStatus status,
                   Date startDate, Date endDate) {
        this.code = code;
        this.title = title;
        this.budget = budget;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Set<Engineer> getEngineers() { return engineers; }
    public Set<ServiceItem> getServices() { return services; }
    public List<Invoice> getInvoices() { return invoices; }

    public void addEngineer(Engineer engineer) {
        engineers.add(engineer);
        engineer.getProjects().add(this);
    }

    public void addService(ServiceItem service) {
        services.add(service);
        service.getProjects().add(this);
    }

    public void addInvoice(Invoice invoice) {
        invoices.add(invoice);
        invoice.setProject(this);
    }

    @Override
    public String toString() {
        return code + " - " + title;
    }
}
