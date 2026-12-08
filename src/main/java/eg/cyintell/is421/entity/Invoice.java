package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * An invoice raised against a project. Each invoice can be settled by one or
 * more payments.
 *
 * Relations: Invoice *..1 Project, Invoice 1..* Payment.
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Invoice.findAll",
                query = "SELECT i FROM Invoice i ORDER BY i.issueDate DESC"),
    @NamedQuery(name = "Invoice.findByStatus",
                query = "SELECT i FROM Invoice i WHERE i.status = :status ORDER BY i.dueDate"),
    @NamedQuery(name = "Invoice.findUnpaid",
                query = "SELECT i FROM Invoice i WHERE i.status <> :paidStatus ORDER BY i.dueDate"),
    @NamedQuery(name = "Invoice.findByProjectCode",
                query = "SELECT i FROM Invoice i WHERE i.project.code = :code ORDER BY i.issueDate"),
    @NamedQuery(name = "Invoice.amountSummary",
                query = "SELECT COUNT(i), SUM(i.amount), AVG(i.amount), MIN(i.amount), MAX(i.amount) "
                      + "FROM Invoice i"),
    @NamedQuery(name = "Invoice.totalPerClient",
                query = "SELECT c.name, COUNT(i), SUM(i.amount) FROM Invoice i "
                      + "JOIN i.project p JOIN p.client c GROUP BY c.name ORDER BY SUM(i.amount) DESC")
})
public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private String invoiceNumber;
    private double amount;

    @Temporal(TemporalType.DATE)
    private Date issueDate;

    @Temporal(TemporalType.DATE)
    private Date dueDate;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @ManyToOne
    private Project project;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<Payment>();

    public Invoice() {
    }

    public Invoice(String invoiceNumber, double amount, Date issueDate, Date dueDate,
                   InvoiceStatus status) {
        this.invoiceNumber = invoiceNumber;
        this.amount = amount;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Date getIssueDate() { return issueDate; }
    public void setIssueDate(Date issueDate) { this.issueDate = issueDate; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public List<Payment> getPayments() { return payments; }

    public void addPayment(Payment payment) {
        payments.add(payment);
        payment.setInvoice(this);
    }

    public double paidTotal() {
        double total = 0;
        for (Payment p : payments) {
            total += p.getAmount();
        }
        return total;
    }

    @Override
    public String toString() {
        return invoiceNumber + " (" + amount + " EGP, " + status + ")";
    }
}
