package eg.cyintell.is421;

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
import java.sql.Date;
import java.util.List;
import java.util.Locale;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

/**
 * Console walkthrough of the whole project: CRUD through an EntityManager with
 * explicit transactions, then every kind of JPQL query the brief asks for.
 *
 * Run with:  ./run-demo.sh
 */
public final class Demo {

    private Demo() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && "seed".equals(args[0])) {
            Seed.run();
            System.out.println("sample data written to "
                    + new java.io.File(System.getProperty("cyintell.db.url", "db/cyintell.odb"))
                            .getAbsolutePath());
            Db.shutdown();
            return;
        }
        System.out.println("==============================================================");
        System.out.println(" Cyintell IT Infrastructure & Security - IS421 ObjectDB project");
        System.out.println("==============================================================");
        System.out.println("Database file : "
                + new java.io.File(System.getProperty("cyintell.db.url", "db/cyintell.odb"))
                        .getAbsolutePath());
        System.out.println("ObjectDB      : " + Db.emf().getProperties().get("javax.persistence.jdbc.url"));

        try {
            create();
            read();
            update();
            delete();
            queries();
        } finally {
            Db.shutdown();
        }
        System.out.println();
        System.out.println("=== demo finished: every step above ran against the real .odb file ===");
    }

    // ------------------------------------------------------------------ CRUD

    private static void create() {
        section("1. CREATE  -  persist the Cyintell data set in one transaction");
        Seed.run();

        // one more row created directly in this run: a new hire with no project yet
        Db.write(em -> {
            Engineer hire = new Engineer("Nada Fekry", "Junior Network Engineer",
                    "Networking", "CCNA", 17000, Date.valueOf("2026-11-01"));
            em.persist(hire);
            System.out.println("persisted new engineer: " + hire.getFullName()
                    + " (no project assigned yet)");
            System.out.println();
            return null;
        });

        Db.read(em -> {
            System.out.println("clients   : " + count(em, "Client"));
            System.out.println("engineers : " + count(em, "Engineer"));
            System.out.println("services  : " + count(em, "ServiceItem"));
            System.out.println("projects  : " + count(em, "Project"));
            System.out.println("invoices  : " + count(em, "Invoice"));
            System.out.println("payments  : " + count(em, "Payment"));
            System.out.println();
            System.out.println("One project with its relations loaded from the object graph:");
            Project p = em.find(Project.class, Seed.IDS.get("project"));
            System.out.println("  " + p.getCode() + " | " + p.getTitle()
                    + " | client: " + p.getClient().getName()
                    + " | budget: " + money(p.getBudget())
                    + " | status: " + p.getStatus());
            System.out.println("  engineers : " + p.getEngineers());
            System.out.println("  services  : " + p.getServices());
            System.out.println("  invoices  : " + p.getInvoices());
            return null;
        });
    }

    private static void read() {
        section("2. READ  -  em.find() by primary key, then a named query for the list");

        Db.read(em -> {
            Client c = em.find(Client.class, Seed.IDS.get("client"));
            System.out.println("em.find(Client.class, " + Seed.IDS.get("client") + ") -> " + c
                    + " | contact: " + c.getContactPerson() + " | since " + c.getClientSince());

            Engineer e = em.find(Engineer.class, Seed.IDS.get("engineer"));
            System.out.println("em.find(Engineer.class, " + Seed.IDS.get("engineer") + ") -> "
                    + e.getFullName() + ", " + e.getRole() + ", " + e.getCertification());

            List<Project> projects = em.createNamedQuery("Project.findAll", Project.class)
                    .getResultList();
            System.out.println();
            System.out.println("Project.findAll (named query), " + projects.size() + " rows:");
            for (Project p : projects) {
                System.out.printf(Locale.US, "  %-12s %-38s %-12s %12s%n",
                        p.getCode(), p.getTitle(), p.getStatus(), money(p.getBudget()));
            }
            return null;
        });
    }

    private static void update() {
        section("3. UPDATE  -  change a managed entity, then a detached entity via merge()");

        Db.write(em -> {
            Project p = em.find(Project.class, Seed.IDS.get("project"));
            System.out.println("before: " + p.getCode() + " status=" + p.getStatus()
                    + " budget=" + money(p.getBudget()));
            p.setStatus(ProjectStatus.ON_HOLD);
            p.setBudget(p.getBudget() + 75000);
            System.out.println("after : " + p.getCode() + " status=" + p.getStatus()
                    + " budget=" + money(p.getBudget()) + "  (still inside the transaction)");
            return null;
        });

        Db.read(em -> {
            Project p = em.find(Project.class, Seed.IDS.get("project"));
            System.out.println("re-read in a new EntityManager: status=" + p.getStatus()
                    + " budget=" + money(p.getBudget()));
            return null;
        });

        // detached update through merge()
        Client detached = Db.read(em -> em.find(Client.class, Seed.IDS.get("client")));
        detached.setPhone("+20 100 999 0000");
        detached.setContactPerson("Eng. Hoda Kamel (Procurement)");
        Db.write(em -> em.merge(detached));
        Db.read(em -> {
            Client c = em.find(Client.class, Seed.IDS.get("client"));
            System.out.println("merge() persisted the detached change: " + c.getContactPerson()
                    + " / " + c.getPhone());
            return null;
        });
    }

    private static void delete() {
        section("4. DELETE  -  remove a child row, then a whole aggregate");

        Db.write(em -> {
            Payment p = em.find(Payment.class, Seed.IDS.get("payment"));
            System.out.println("removing payment " + p.getAmount() + " EGP on invoice "
                    + p.getInvoice().getInvoiceNumber());
            em.remove(p);
            return null;
        });
        Db.read(em -> {
            System.out.println("payments left: " + count(em, "Payment"));
            return null;
        });

        // delete a project (its invoices go with it through cascade)
        Db.write(em -> {
            Project p = em.createNamedQuery("Project.findAll", Project.class)
                    .getResultList().get(0);
            System.out.println("removing project " + p.getCode() + " with "
                    + p.getInvoices().size() + " invoice(s)");
            em.remove(p);
            return null;
        });
        Db.read(em -> {
            System.out.println("projects left : " + count(em, "Project"));
            System.out.println("invoices left : " + count(em, "Invoice"));
            return null;
        });
    }

    // --------------------------------------------------------------- queries

    private static void queries() {
        section("5. PLAIN QUERY  -  em.createQuery(...) returning an untyped List");
        Db.read(em -> {
            Query q = em.createQuery(
                    "SELECT s FROM ServiceItem s WHERE s.unitPrice BETWEEN :low AND :high "
                  + "ORDER BY s.unitPrice");
            q.setParameter("low", 200000.0);
            q.setParameter("high", 400000.0);
            List<?> rows = q.getResultList();
            System.out.println("services priced between 200,000 and 400,000 EGP (" + rows.size() + "):");
            for (Object row : rows) {
                ServiceItem s = (ServiceItem) row;
                System.out.printf(Locale.US, "  %-42s %-20s %12s%n",
                        s.getName(), s.getCategory(), money(s.getUnitPrice()));
            }
            return null;
        });

        section("6. TYPED QUERY  -  em.createQuery(jpql, Class) with a named parameter");
        Db.read(em -> {
            TypedQuery<Project> q = em.createQuery(
                    "SELECT p FROM Project p WHERE p.budget > :minBudget ORDER BY p.budget DESC",
                    Project.class);
            q.setParameter("minBudget", 600000.0);
            List<Project> rows = q.getResultList();
            System.out.println("projects above 600,000 EGP (" + rows.size() + "):");
            for (Project p : rows) {
                System.out.printf(Locale.US, "  %-12s %-38s %12s  %s%n",
                        p.getCode(), p.getTitle(), money(p.getBudget()), p.getStatus());
            }
            return null;
        });

        section("7. ORDINAL PARAMETER  -  ?1 in the JPQL");
        Db.read(em -> {
            TypedQuery<Engineer> q = em.createQuery(
                    "SELECT e FROM Engineer e WHERE e.specialization = ?1 ORDER BY e.fullName",
                    Engineer.class);
            q.setParameter(1, "Cybersecurity");
            List<Engineer> rows = q.getResultList();
            System.out.println("engineers specialised in Cybersecurity (" + rows.size() + "):");
            for (Engineer e : rows) {
                System.out.println("  " + e.getFullName() + " - " + e.getRole()
                        + " (" + e.getCertification() + ")");
            }
            return null;
        });

        section("8. NAMED QUERIES  -  @NamedQuery on the entities");
        Db.read(em -> {
            List<Project> active = em.createNamedQuery("Project.findByStatus", Project.class)
                    .setParameter("status", ProjectStatus.ACTIVE)
                    .getResultList();
            System.out.println("Project.findByStatus(ACTIVE): " + active.size() + " project(s)");
            for (Project p : active) {
                System.out.println("  " + p.getCode() + " " + p.getTitle()
                        + " - " + p.getClient().getName());
            }

            List<Project> byClient = em.createNamedQuery("Project.findByClientName", Project.class)
                    .setParameter("name", "%Fintech%")
                    .getResultList();
            System.out.println();
            System.out.println("Project.findByClientName('%Fintech%'): " + byClient.size());
            for (Project p : byClient) {
                System.out.println("  " + p.getCode() + " " + p.getTitle());
            }

            List<Engineer> idle = em.createNamedQuery("Engineer.findWithoutProjects", Engineer.class)
                    .getResultList();
            System.out.println();
            System.out.println("Engineer.findWithoutProjects (LEFT JOIN ... WHERE p IS NULL): "
                    + idle.size());
            for (Engineer e : idle) {
                System.out.println("  " + e.getFullName() + " - " + e.getRole());
            }

            List<Invoice> unpaid = em.createNamedQuery("Invoice.findUnpaid", Invoice.class)
                    .setParameter("paidStatus", InvoiceStatus.PAID)
                    .getResultList();
            System.out.println();
            System.out.println("Invoice.findUnpaid: " + unpaid.size() + " invoice(s)");
            for (Invoice i : unpaid) {
                System.out.printf(Locale.US, "  %-14s %12s  due %s  %-15s project %s%n",
                        i.getInvoiceNumber(), money(i.getAmount()), i.getDueDate(),
                        i.getStatus(), i.getProject().getCode());
            }

            List<ServiceItem> security = em.createNamedQuery("ServiceItem.findByCategory",
                    ServiceItem.class)
                    .setParameter("category", eg.cyintell.is421.entity.ServiceCategory.CYBERSECURITY)
                    .getResultList();
            System.out.println();
            System.out.println("ServiceItem.findByCategory(CYBERSECURITY): " + security.size());
            for (ServiceItem s : security) {
                System.out.println("  " + s.getName() + " - " + s.getVendor());
            }
            return null;
        });

        section("9. AGGREGATES  -  COUNT / SUM / AVG / MIN / MAX");
        Db.read(em -> {
            Object[] budget = (Object[]) em.createNamedQuery("Project.budgetSummary")
                    .getSingleResult();
            System.out.println("Project.budgetSummary");
            System.out.println("  COUNT = " + budget[0]);
            System.out.println("  SUM   = " + money((Double) budget[1]));
            System.out.println("  AVG   = " + money((Double) budget[2]));
            System.out.println("  MIN   = " + money((Double) budget[3]));
            System.out.println("  MAX   = " + money((Double) budget[4]));

            Object[] price = (Object[]) em.createNamedQuery("ServiceItem.priceStats")
                    .getSingleResult();
            System.out.println();
            System.out.println("ServiceItem.priceStats  COUNT=" + price[0]
                    + "  SUM=" + money((Double) price[1])
                    + "  AVG=" + money((Double) price[2])
                    + "  MIN=" + money((Double) price[3])
                    + "  MAX=" + money((Double) price[4]));

            Object[] paid = (Object[]) em.createNamedQuery("Payment.summary").getSingleResult();
            System.out.println();
            System.out.println("Payment.summary         COUNT=" + paid[0]
                    + "  SUM=" + money((Double) paid[1])
                    + "  AVG=" + money((Double) paid[2])
                    + "  MIN=" + money((Double) paid[3])
                    + "  MAX=" + money((Double) paid[4]));

            Long invoiceCount = em.createQuery("SELECT COUNT(i) FROM Invoice i", Long.class)
                    .getSingleResult();
            Double invoiceTotal = em.createQuery("SELECT SUM(i.amount) FROM Invoice i", Double.class)
                    .getSingleResult();
            System.out.println();
            System.out.println("Invoiced: " + invoiceCount + " invoices worth " + money(invoiceTotal));

            Double avgInvoice = em.createQuery("SELECT AVG(i.amount) FROM Invoice i", Double.class)
                    .getSingleResult();
            Double minInvoice = em.createQuery("SELECT MIN(i.amount) FROM Invoice i", Double.class)
                    .getSingleResult();
            Double maxInvoice = em.createQuery("SELECT MAX(i.amount) FROM Invoice i", Double.class)
                    .getSingleResult();
            System.out.println("Invoice AVG=" + money(avgInvoice) + "  MIN=" + money(minInvoice)
                    + "  MAX=" + money(maxInvoice));
            return null;
        });

        section("10. GROUP BY + JOIN  -  totals per status, per client, per engineer");
        Db.read(em -> {
            System.out.println("Project.budgetByStatus");
            List<Object[]> byStatus = em.createNamedQuery("Project.budgetByStatus").getResultList();
            for (Object[] r : byStatus) {
                System.out.printf(Locale.US, "  %-10s count=%d  total=%12s  avg=%12s%n",
                        r[0], ((Long) r[1]).intValue(), money((Double) r[2]),
                        money((Double) r[3]));
            }

            System.out.println();
            System.out.println("Invoice.totalPerClient");
            List<Object[]> perClient = em.createNamedQuery("Invoice.totalPerClient").getResultList();
            for (Object[] r : perClient) {
                System.out.printf(Locale.US, "  %-30s invoices=%d  total=%12s%n",
                        r[0], ((Long) r[1]).intValue(), money((Double) r[2]));
            }

            System.out.println();
            System.out.println("Project.engineerWorkload");
            List<Object[]> workload = em.createNamedQuery("Project.engineerWorkload").getResultList();
            for (Object[] r : workload) {
                System.out.printf(Locale.US, "  %-24s projects=%d%n",
                        r[0], ((Long) r[1]).intValue());
            }

            System.out.println();
            System.out.println("Project.servicesPerProject");
            List<Object[]> perProject = em.createNamedQuery("Project.servicesPerProject")
                    .getResultList();
            for (Object[] r : perProject) {
                System.out.printf(Locale.US, "  %-12s services=%d%n", r[0], ((Long) r[1]).intValue());
            }

            System.out.println();
            System.out.println("Payment.totalPerMethod");
            List<Object[]> perMethod = em.createNamedQuery("Payment.totalPerMethod").getResultList();
            for (Object[] r : perMethod) {
                System.out.printf(Locale.US, "  %-14s count=%d  total=%12s%n",
                        r[0], ((Long) r[1]).intValue(), money((Double) r[2]));
            }
            return null;
        });

        section("11. BATCH CHANGE  -  many rows in one transaction");
        System.out.println("(ObjectDB does not implement JPQL bulk UPDATE/DELETE, so batch");
        System.out.println(" changes are done by iterating the query result inside one transaction.)");
        System.out.println();

        Db.write(em -> {
            Date today = Date.valueOf(java.time.LocalDate.now());
            List<Invoice> late = em.createQuery(
                    "SELECT i FROM Invoice i WHERE i.dueDate < :today AND i.status = :oldStatus",
                    Invoice.class)
                    .setParameter("today", today)
                    .setParameter("oldStatus", InvoiceStatus.ISSUED)
                    .getResultList();
            System.out.println("invoices past their due date still marked ISSUED: " + late.size());
            for (Invoice i : late) {
                System.out.println("  flagging " + i.getInvoiceNumber() + " as OVERDUE (was due "
                        + i.getDueDate() + ")");
                i.setStatus(InvoiceStatus.OVERDUE);
            }
            return null;
        });

        Db.read(em -> {
            List<Invoice> overdue = em.createNamedQuery("Invoice.findByStatus", Invoice.class)
                    .setParameter("status", InvoiceStatus.OVERDUE)
                    .getResultList();
            System.out.println("invoices now OVERDUE (" + overdue.size() + "):");
            for (Invoice i : overdue) {
                System.out.printf(Locale.US, "  %-14s %12s  due %s%n",
                        i.getInvoiceNumber(), money(i.getAmount()), i.getDueDate());
            }
            return null;
        });

        Db.write(em -> {
            List<Payment> small = em.createQuery(
                    "SELECT p FROM Payment p WHERE p.amount < :min", Payment.class)
                    .setParameter("min", 200000.0)
                    .getResultList();
            System.out.println();
            System.out.println("small payments to remove: " + small.size());
            for (Payment p : small) {
                System.out.println("  removing " + p.getAmount() + " EGP (" + p.getMethod() + ")");
                em.remove(p);
            }
            return null;
        });

        Db.read(em -> {
            System.out.println("payments left: " + count(em, "Payment"));
            return null;
        });
    }

    // --------------------------------------------------------------- helpers

    private static long count(EntityManager em, String entity) {
        return em.createQuery("SELECT COUNT(o) FROM " + entity + " o", Long.class)
                .getSingleResult();
    }

    private static String money(double v) {
        return String.format(Locale.US, "%,.2f EGP", v);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--------------------------------------------------------------");
        System.out.println(title);
        System.out.println("--------------------------------------------------------------");
    }
}
