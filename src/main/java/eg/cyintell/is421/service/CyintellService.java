package eg.cyintell.is421.service;

import eg.cyintell.is421.db.Db;
import eg.cyintell.is421.entity.Client;
import eg.cyintell.is421.entity.Engineer;
import eg.cyintell.is421.entity.Invoice;
import eg.cyintell.is421.entity.InvoiceStatus;
import eg.cyintell.is421.entity.Payment;
import eg.cyintell.is421.entity.PaymentMethod;
import eg.cyintell.is421.entity.Project;
import eg.cyintell.is421.entity.ProjectStatus;
import eg.cyintell.is421.entity.ServiceItem;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.persistence.EntityManager;

/**
 * All database work used by the GUI lives here, so the screens only deal with
 * plain values. Every method opens its own EntityManager and runs its own
 * transaction.
 */
public final class CyintellService {

    private CyintellService() {
    }

    private static String day(Date date) {
        return date == null ? "" : new java.text.SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    // ------------------------------------------------------------ row types

    public static final class ProjectRow {
        public Long id;
        public String code;
        public String title;
        public String client;
        public String status;
        public double budget;
        public int engineers;
        public int services;
        public int invoices;
        public String start;

        @Override
        public String toString() {
            return code + " - " + title;
        }
    }

    public static final class InvoiceRow {
        public Long id;
        public String number;
        public String project;
        public String status;
        public double amount;
        public double paid;
        public String issue;
        public String due;
    }

    public static final class EngineerRow {
        public Long id;
        public String fullName;
        public String role;
        public String specialization;
        public String certification;
        public double salary;
        public String hire;
        public int projects;
    }

    public static final class ServiceRow {
        public Long id;
        public String name;
        public String category;
        public String vendor;
        public String description;
        public double unitPrice;
        public int projects;
    }

    public static final class PaymentRow {
        public Long id;
        public String paidOn;
        public double amount;
        public String method;
        public String reference;
    }

    // -------------------------------------------------------------- clients

    public static List<Client> clients() {
        return Db.read(em -> em.createNamedQuery("Client.findAll", Client.class).getResultList());
    }

    public static void saveClient(Long id, String name, String industry, String contactPerson,
                                  String email, String phone, String city, Date clientSince) {
        Db.write(em -> {
            Client c = (id == null) ? new Client() : em.find(Client.class, id);
            c.setName(name);
            c.setIndustry(industry);
            c.setContactPerson(contactPerson);
            c.setEmail(email);
            c.setPhone(phone);
            c.setCity(city);
            c.setClientSince(clientSince);
            if (id == null) {
                em.persist(c);
            }
            return null;
        });
    }

    public static long projectsOfClient(Long clientId) {
        return Db.read(em -> em.createQuery(
                "SELECT COUNT(p) FROM Project p WHERE p.client.id = :id", Long.class)
                .setParameter("id", clientId).getSingleResult());
    }

    public static void deleteClient(Long id) {
        Db.write(em -> {
            Client c = em.find(Client.class, id);
            if (c != null) {
                em.remove(c);
            }
            return null;
        });
    }

    // ------------------------------------------------------------ engineers

    public static List<Engineer> engineers() {
        return Db.read(em -> em.createNamedQuery("Engineer.findAll", Engineer.class).getResultList());
    }

    public static List<EngineerRow> engineerRows() {
        return Db.read(em -> {
            List<Engineer> rows = em.createNamedQuery("Engineer.findAll", Engineer.class)
                    .getResultList();
            List<EngineerRow> out = new ArrayList<EngineerRow>();
            for (Engineer e : rows) {
                EngineerRow r = new EngineerRow();
                r.id = e.getId();
                r.fullName = e.getFullName();
                r.role = e.getRole();
                r.specialization = e.getSpecialization();
                r.certification = e.getCertification();
                r.salary = e.getMonthlySalary();
                r.hire = day(e.getHireDate());
                r.projects = e.getProjects().size();
                out.add(r);
            }
            return out;
        });
    }

    public static void saveEngineer(Long id, String fullName, String role, String specialization,
                                    String certification, double monthlySalary, Date hireDate) {
        Db.write(em -> {
            Engineer e = (id == null) ? new Engineer() : em.find(Engineer.class, id);
            e.setFullName(fullName);
            e.setRole(role);
            e.setSpecialization(specialization);
            e.setCertification(certification);
            e.setMonthlySalary(monthlySalary);
            e.setHireDate(hireDate);
            if (id == null) {
                em.persist(e);
            }
            return null;
        });
    }

    public static void deleteEngineer(Long id) {
        Db.write(em -> {
            Engineer e = em.find(Engineer.class, id);
            if (e != null) {
                for (Project p : new ArrayList<Project>(e.getProjects())) {
                    p.getEngineers().remove(e);
                    e.getProjects().remove(p);
                }
                em.remove(e);
            }
            return null;
        });
    }

    // ------------------------------------------------------------- services

    public static List<ServiceItem> services() {
        return Db.read(em -> em.createNamedQuery("ServiceItem.findAll", ServiceItem.class)
                .getResultList());
    }

    public static List<ServiceRow> serviceRows() {
        return Db.read(em -> {
            List<ServiceItem> rows = em.createNamedQuery("ServiceItem.findAll", ServiceItem.class)
                    .getResultList();
            List<ServiceRow> out = new ArrayList<ServiceRow>();
            for (ServiceItem s : rows) {
                ServiceRow r = new ServiceRow();
                r.id = s.getId();
                r.name = s.getName();
                r.category = String.valueOf(s.getCategory());
                r.vendor = s.getVendor();
                r.description = s.getDescription();
                r.unitPrice = s.getUnitPrice();
                r.projects = s.getProjects().size();
                out.add(r);
            }
            return out;
        });
    }

    public static void saveService(Long id, String name, eg.cyintell.is421.entity.ServiceCategory category,
                                   double unitPrice, String vendor, String description) {
        Db.write(em -> {
            ServiceItem s = (id == null) ? new ServiceItem() : em.find(ServiceItem.class, id);
            s.setName(name);
            s.setCategory(category);
            s.setUnitPrice(unitPrice);
            s.setVendor(vendor);
            s.setDescription(description);
            if (id == null) {
                em.persist(s);
            }
            return null;
        });
    }

    public static void deleteService(Long id) {
        Db.write(em -> {
            ServiceItem s = em.find(ServiceItem.class, id);
            if (s != null) {
                for (Project p : new ArrayList<Project>(s.getProjects())) {
                    p.getServices().remove(s);
                    s.getProjects().remove(p);
                }
                em.remove(s);
            }
            return null;
        });
    }

    // ------------------------------------------------------------- projects

    public static List<ProjectRow> projects() {
        return Db.read(em -> {
            List<Project> rows = em.createNamedQuery("Project.findAll", Project.class)
                    .getResultList();
            List<ProjectRow> out = new ArrayList<ProjectRow>();
            for (Project p : rows) {
                ProjectRow r = new ProjectRow();
                r.id = p.getId();
                r.code = p.getCode();
                r.title = p.getTitle();
                r.client = p.getClient() == null ? "-" : p.getClient().getName();
                r.status = String.valueOf(p.getStatus());
                r.budget = p.getBudget();
                r.engineers = p.getEngineers().size();
                r.services = p.getServices().size();
                r.invoices = p.getInvoices().size();
                r.start = day(p.getStartDate());
                out.add(r);
            }
            return out;
        });
    }

    public static List<Long> engineerIdsOf(Long projectId) {
        return Db.read(em -> {
            Project p = em.find(Project.class, projectId);
            List<Long> ids = new ArrayList<Long>();
            if (p != null) {
                for (Engineer e : p.getEngineers()) {
                    ids.add(e.getId());
                }
            }
            return ids;
        });
    }

    public static List<Long> serviceIdsOf(Long projectId) {
        return Db.read(em -> {
            Project p = em.find(Project.class, projectId);
            List<Long> ids = new ArrayList<Long>();
            if (p != null) {
                for (ServiceItem s : p.getServices()) {
                    ids.add(s.getId());
                }
            }
            return ids;
        });
    }

    public static void saveProject(Long id, String code, String title, double budget,
                                   ProjectStatus status, Date start, Date end, Long clientId,
                                   List<Long> engineerIds, List<Long> serviceIds) {
        Db.write(em -> {
            Project p = (id == null) ? new Project() : em.find(Project.class, id);
            p.setCode(code);
            p.setTitle(title);
            p.setBudget(budget);
            p.setStatus(status);
            p.setStartDate(start);
            p.setEndDate(end);
            p.setClient(clientId == null ? null : em.find(Client.class, clientId));

            Set<Engineer> wantedEngineers = new HashSet<Engineer>();
            for (Long eid : engineerIds) {
                wantedEngineers.add(em.find(Engineer.class, eid));
            }
            for (Engineer e : new ArrayList<Engineer>(p.getEngineers())) {
                if (!wantedEngineers.contains(e)) {
                    e.getProjects().remove(p);
                }
            }
            for (Engineer e : wantedEngineers) {
                if (!p.getEngineers().contains(e)) {
                    e.getProjects().add(p);
                }
            }
            p.getEngineers().clear();
            p.getEngineers().addAll(wantedEngineers);

            Set<ServiceItem> wantedServices = new HashSet<ServiceItem>();
            for (Long sid : serviceIds) {
                wantedServices.add(em.find(ServiceItem.class, sid));
            }
            for (ServiceItem s : new ArrayList<ServiceItem>(p.getServices())) {
                if (!wantedServices.contains(s)) {
                    s.getProjects().remove(p);
                }
            }
            for (ServiceItem s : wantedServices) {
                if (!p.getServices().contains(s)) {
                    s.getProjects().add(p);
                }
            }
            p.getServices().clear();
            p.getServices().addAll(wantedServices);

            if (id == null) {
                em.persist(p);
            }
            return null;
        });
    }

    public static long invoicesOfProject(Long projectId) {
        return Db.read(em -> em.createQuery(
                "SELECT COUNT(i) FROM Invoice i WHERE i.project.id = :id", Long.class)
                .setParameter("id", projectId).getSingleResult());
    }

    public static void deleteProject(Long id) {
        Db.write(em -> {
            Project p = em.find(Project.class, id);
            if (p != null) {
                for (Engineer e : new ArrayList<Engineer>(p.getEngineers())) {
                    e.getProjects().remove(p);
                }
                for (ServiceItem s : new ArrayList<ServiceItem>(p.getServices())) {
                    s.getProjects().remove(p);
                }
                em.remove(p);
            }
            return null;
        });
    }

    // ------------------------------------------------------------- invoices

    public static List<InvoiceRow> invoices() {
        return Db.read(em -> {
            List<Invoice> rows = em.createNamedQuery("Invoice.findAll", Invoice.class)
                    .getResultList();
            List<InvoiceRow> out = new ArrayList<InvoiceRow>();
            for (Invoice i : rows) {
                InvoiceRow r = new InvoiceRow();
                r.id = i.getId();
                r.number = i.getInvoiceNumber();
                r.project = i.getProject() == null ? "-" : i.getProject().getCode();
                r.status = String.valueOf(i.getStatus());
                r.amount = i.getAmount();
                r.paid = i.paidTotal();
                r.issue = day(i.getIssueDate());
                r.due = day(i.getDueDate());
                out.add(r);
            }
            return out;
        });
    }

    public static void saveInvoice(Long id, String number, double amount, Date issue, Date due,
                                   InvoiceStatus status, Long projectId) {
        Db.write(em -> {
            Invoice i = (id == null) ? new Invoice() : em.find(Invoice.class, id);
            i.setInvoiceNumber(number);
            i.setAmount(amount);
            i.setIssueDate(issue);
            i.setDueDate(due);
            i.setStatus(status);
            if (projectId != null) {
                Project p = em.find(Project.class, projectId);
                if (i.getId() == null) {
                    p.addInvoice(i);
                } else if (i.getProject() != p) {
                    i.setProject(p);
                }
            }
            if (id == null) {
                em.persist(i);
            }
            return null;
        });
    }

    public static void deleteInvoice(Long id) {
        Db.write(em -> {
            Invoice i = em.find(Invoice.class, id);
            if (i != null) {
                em.remove(i);
            }
            return null;
        });
    }

    public static List<PaymentRow> paymentsOf(Long invoiceId) {
        return Db.read(em -> {
            Invoice i = em.find(Invoice.class, invoiceId);
            List<PaymentRow> out = new ArrayList<PaymentRow>();
            if (i != null) {
                for (Payment p : i.getPayments()) {
                    PaymentRow r = new PaymentRow();
                    r.id = p.getId();
                    r.paidOn = day(p.getPaidOn());
                    r.amount = p.getAmount();
                    r.method = String.valueOf(p.getMethod());
                    r.reference = p.getReference();
                    out.add(r);
                }
            }
            return out;
        });
    }

    public static void addPayment(Long invoiceId, double amount, Date paidOn, PaymentMethod method,
                                  String reference) {
        Db.write(em -> {
            Invoice i = em.find(Invoice.class, invoiceId);
            Payment p = new Payment(amount, paidOn, method, reference);
            i.addPayment(p);
            double paid = i.paidTotal();
            if (paid >= i.getAmount()) {
                i.setStatus(InvoiceStatus.PAID);
            } else if (paid > 0) {
                i.setStatus(InvoiceStatus.PARTIALLY_PAID);
            }
            return null;
        });
    }

    public static void deletePayment(Long id) {
        Db.write(em -> {
            Payment p = em.find(Payment.class, id);
            if (p != null) {
                em.remove(p);
            }
            return null;
        });
    }

    // ------------------------------------------------------------ dashboard

    public static Map<String, String> dashboard() {
        return Db.read(em -> {
            Map<String, String> m = new LinkedHashMap<String, String>();
            m.put("Clients", String.valueOf(count(em, "Client")));
            m.put("Engineers", String.valueOf(count(em, "Engineer")));
            m.put("Services on the price list", String.valueOf(count(em, "ServiceItem")));
            m.put("Projects", String.valueOf(count(em, "Project")));
            m.put("Invoices", String.valueOf(count(em, "Invoice")));
            m.put("Payments", String.valueOf(count(em, "Payment")));

            Object[] budget = (Object[]) em.createNamedQuery("Project.budgetSummary")
                    .getSingleResult();
            if (budget[1] != null) {
                m.put("Total project budget", String.format("%,.2f EGP", (Double) budget[1]));
                m.put("Average project budget", String.format("%,.2f EGP", (Double) budget[2]));
                m.put("Largest project", String.format("%,.2f EGP", (Double) budget[4]));
                m.put("Smallest project", String.format("%,.2f EGP", (Double) budget[3]));
            }

            Object[] invoice = (Object[]) em.createNamedQuery("Invoice.amountSummary")
                    .getSingleResult();
            if (invoice[1] != null) {
                m.put("Total invoiced", String.format("%,.2f EGP", (Double) invoice[1]));
                m.put("Average invoice", String.format("%,.2f EGP", (Double) invoice[2]));
            }

            Object[] payments = (Object[]) em.createNamedQuery("Payment.summary")
                    .getSingleResult();
            if (payments[1] != null) {
                m.put("Total collected", String.format("%,.2f EGP", (Double) payments[1]));
            }

            int overdue = em.createNamedQuery("Invoice.findByStatus", Invoice.class)
                    .setParameter("status", InvoiceStatus.OVERDUE).getResultList().size();
            m.put("Overdue invoices", String.valueOf(overdue));
            return m;
        });
    }

    private static long count(EntityManager em, String entity) {
        return em.createQuery("SELECT COUNT(o) FROM " + entity + " o", Long.class)
                .getSingleResult();
    }
}
