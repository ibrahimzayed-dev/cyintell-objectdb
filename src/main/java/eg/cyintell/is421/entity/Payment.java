package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * A single payment received against an invoice.
 * Relations: Payment *..1 Invoice.
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Payment.findAll",
                query = "SELECT p FROM Payment p ORDER BY p.paidOn DESC"),
    @NamedQuery(name = "Payment.totalPerMethod",
                query = "SELECT p.method, COUNT(p), SUM(p.amount) FROM Payment p "
                      + "GROUP BY p.method ORDER BY SUM(p.amount) DESC"),
    @NamedQuery(name = "Payment.summary",
                query = "SELECT COUNT(p), SUM(p.amount), AVG(p.amount), MIN(p.amount), MAX(p.amount) "
                      + "FROM Payment p")
})
public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private double amount;

    @Temporal(TemporalType.DATE)
    private Date paidOn;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    private String reference;

    @ManyToOne
    private Invoice invoice;

    public Payment() {
    }

    public Payment(double amount, Date paidOn, PaymentMethod method, String reference) {
        this.amount = amount;
        this.paidOn = paidOn;
        this.method = method;
        this.reference = reference;
    }

    public Long getId() { return id; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Date getPaidOn() { return paidOn; }
    public void setPaidOn(Date paidOn) { this.paidOn = paidOn; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }

    @Override
    public String toString() {
        return amount + " EGP via " + method + " on " + paidOn;
    }
}
