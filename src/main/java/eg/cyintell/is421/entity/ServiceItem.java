package eg.cyintell.is421.entity;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;

/**
 * A system or service Cyintell installs (structured cabling, CCTV, servers,
 * cybersecurity ...). One service item can appear on many projects
 * (many-to-many, inverse side).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "ServiceItem.findAll",
                query = "SELECT s FROM ServiceItem s ORDER BY s.category, s.name"),
    @NamedQuery(name = "ServiceItem.findByCategory",
                query = "SELECT s FROM ServiceItem s WHERE s.category = :category ORDER BY s.name"),
    @NamedQuery(name = "ServiceItem.priceStats",
                query = "SELECT COUNT(s), SUM(s.unitPrice), AVG(s.unitPrice), "
                      + "MIN(s.unitPrice), MAX(s.unitPrice) FROM ServiceItem s")
})
public class ServiceItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private ServiceCategory category;

    private double unitPrice;
    private String vendor;
    private String description;

    @ManyToMany(mappedBy = "services")
    private Set<Project> projects = new LinkedHashSet<Project>();

    public ServiceItem() {
    }

    public ServiceItem(String name, ServiceCategory category, double unitPrice,
                       String vendor, String description) {
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.vendor = vendor;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ServiceCategory getCategory() { return category; }
    public void setCategory(ServiceCategory category) { this.category = category; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public String getVendor() { return vendor; }
    public void setVendor(String vendor) { this.vendor = vendor; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<Project> getProjects() { return projects; }

    @Override
    public String toString() {
        return name + " [" + category + "]";
    }
}
