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
import eg.cyintell.is421.entity.ServiceCategory;
import eg.cyintell.is421.entity.ServiceItem;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.persistence.EntityManager;

/**
 * Fills an empty database with a small but realistic slice of Cyintell's
 * business: clients, engineers, installed systems, projects, invoices and
 * payments.
 */
public final class Seed {

    /** Ids of the seeded rows, so the demo can read them back later. */
    public static final Map<String, Long> IDS = new LinkedHashMap<String, Long>();

    private Seed() {
    }

    private static Date d(String iso) {
        return Date.valueOf(iso);
    }

    public static void run() {
        Db.write(em -> {
            seed(em);
            return null;
        });
        rememberIds();
    }

    /** Primary keys are assigned by ObjectDB on commit, so read them back afterwards. */
    private static void rememberIds() {
        Db.read(em -> {
            IDS.put("client", em.createQuery(
                    "SELECT c FROM Client c WHERE c.name = :n", Client.class)
                    .setParameter("n", "Nile Delta Foods").getSingleResult().getId());
            IDS.put("project", em.createQuery(
                    "SELECT p FROM Project p WHERE p.code = :c", Project.class)
                    .setParameter("c", "CYT-2026-01").getSingleResult().getId());
            IDS.put("engineer", em.createQuery(
                    "SELECT e FROM Engineer e WHERE e.fullName = :n", Engineer.class)
                    .setParameter("n", "Ahmed Samir").getSingleResult().getId());
            IDS.put("service", em.createQuery(
                    "SELECT s FROM ServiceItem s WHERE s.name LIKE :n", ServiceItem.class)
                    .setParameter("n", "Cat6A%").getSingleResult().getId());
            IDS.put("invoice", em.createQuery(
                    "SELECT i FROM Invoice i WHERE i.invoiceNumber = :n", Invoice.class)
                    .setParameter("n", "INV-2026-0101").getSingleResult().getId());
            IDS.put("payment", em.createQuery(
                    "SELECT p FROM Payment p WHERE p.reference = :r", Payment.class)
                    .setParameter("r", "TRF-88213").getSingleResult().getId());
            return null;
        });
    }

    private static void seed(EntityManager em) {
        // --- engineers (independent entities) -------------------------------
        Engineer ahmed = new Engineer("Ahmed Samir", "Senior Network Engineer",
                "Networking", "CCNP", 38000, d("2019-03-01"));
        Engineer mariam = new Engineer("Mariam Adel", "Cybersecurity Analyst",
                "Cybersecurity", "CEH", 32000, d("2021-07-15"));
        Engineer karim = new Engineer("Karim Fouad", "CCTV & ELV Technician",
                "CCTV", "Hikvision Certified", 21000, d("2020-01-20"));
        Engineer salma = new Engineer("Salma Hassan", "Systems Administrator",
                "Servers", "RHCE", 29000, d("2022-02-10"));
        Engineer omar = new Engineer("Omar Khaled", "Project Manager",
                "Infrastructure", "PMP", 45000, d("2018-09-05"));
        Engineer youssef = new Engineer("Youssef Ibrahim", "Field Cabling Supervisor",
                "Structured Cabling", "Panduit Installer", 19000, d("2023-05-02"));
        em.persist(ahmed);
        em.persist(mariam);
        em.persist(karim);
        em.persist(salma);
        em.persist(omar);
        em.persist(youssef);

        // --- the systems Cyintell installs ----------------------------------
        ServiceItem cabling = new ServiceItem("Cat6A Structured Cabling (per floor)",
                ServiceCategory.STRUCTURED_CABLING, 185000, "Panduit",
                "Copper backbone, patch panels and testing for one floor");
        ServiceItem switching = new ServiceItem("Core Switch Deployment (48-port)",
                ServiceCategory.NETWORKING, 240000, "Cisco",
                "Core and access switching with VLAN design");
        ServiceItem cctv = new ServiceItem("IP CCTV System (32 cameras)",
                ServiceCategory.CCTV, 310000, "Hikvision",
                "IP cameras, NVR, storage and remote viewing");
        ServiceItem servers = new ServiceItem("Rack Server + Virtualisation Host",
                ServiceCategory.SERVERS, 420000, "Dell EMC",
                "Two-socket host, VMware licences and storage");
        ServiceItem firewall = new ServiceItem("Firewall & Endpoint Security Rollout",
                ServiceCategory.CYBERSECURITY, 275000, "Fortinet",
                "Perimeter firewall, endpoint agents and policy tuning");
        ServiceItem voip = new ServiceItem("IP Telephony Migration",
                ServiceCategory.VOIP, 160000, "Yealink",
                "PBX replacement and handset rollout");
        em.persist(cabling);
        em.persist(switching);
        em.persist(cctv);
        em.persist(servers);
        em.persist(firewall);
        em.persist(voip);

        // --- clients with their projects (cascade from Client) --------------
        Client foods = new Client("Nile Delta Foods", "Food & Beverage",
                "Eng. Hoda Kamel", "hoda.kamel@niledelta.example", "+20 100 111 2233",
                "Cairo", d("2021-04-12"));
        Client clinic = new Client("Cairo Medical Center", "Healthcare",
                "Dr. Sherif Amin", "sherif.amin@cairomed.example", "+20 100 222 3344",
                "Cairo", d("2022-08-01"));
        Client port = new Client("Alexandria Port Logistics", "Logistics",
                "Mohamed Fathy", "m.fathy@alexport.example", "+20 100 333 4455",
                "Alexandria", d("2023-01-19"));
        Client textiles = new Client("Delta Textiles Group", "Manufacturing",
                "Nour El-Sayed", "nour@deltatextiles.example", "+20 100 444 5566",
                "El Mahalla El Kubra", d("2020-11-03"));
        Client fintech = new Client("Smart Village Fintech", "Financial Services",
                "Yasmine Adel", "yasmine@svfintech.example", "+20 100 555 6677",
                "Giza", d("2024-05-27"));
        em.persist(foods);
        em.persist(clinic);
        em.persist(port);
        em.persist(textiles);
        em.persist(fintech);

        Project p1 = new Project("CYT-2026-01", "New Cairo HQ Network & Cabling",
                1450000, ProjectStatus.ACTIVE, d("2026-01-15"), d("2026-05-30"));
        Project p2 = new Project("CYT-2026-02", "Warehouse CCTV Expansion",
                620000, ProjectStatus.ACTIVE, d("2026-03-01"), d("2026-07-31"));
        Project p3 = new Project("CYT-2025-07", "Clinic Server Room Upgrade",
                980000, ProjectStatus.COMPLETED, d("2025-11-05"), d("2026-02-20"));
        Project p4 = new Project("CYT-2026-03", "Plant-Wide Cybersecurity Hardening",
                1150000, ProjectStatus.ON_HOLD, d("2026-04-01"), d("2026-10-01"));
        Project p5 = new Project("CYT-2026-04", "Branch Telephony Rollout",
                430000, ProjectStatus.PLANNED, d("2026-09-01"), d("2026-12-31"));
        Project p6 = new Project("CYT-2025-12", "Data Centre Rack Build",
                1320000, ProjectStatus.COMPLETED, d("2025-06-01"), d("2025-10-30"));

        p1.addEngineer(ahmed);
        p1.addEngineer(omar);
        p1.addEngineer(youssef);
        p1.addService(cabling);
        p1.addService(switching);

        p2.addEngineer(karim);
        p2.addEngineer(omar);
        p2.addService(cctv);

        p3.addEngineer(salma);
        p3.addEngineer(omar);
        p3.addService(servers);
        p3.addService(firewall);

        p4.addEngineer(mariam);
        p4.addEngineer(ahmed);
        p4.addService(firewall);
        p4.addService(switching);

        p5.addEngineer(ahmed);
        p5.addService(voip);
        p5.addService(switching);

        p6.addEngineer(salma);
        p6.addEngineer(omar);
        p6.addEngineer(mariam);
        p6.addService(servers);
        p6.addService(switching);
        p6.addService(firewall);

        foods.addProject(p1);
        port.addProject(p2);
        clinic.addProject(p3);
        textiles.addProject(p4);
        fintech.addProject(p5);
        fintech.addProject(p6);

        // --- invoices and their payments (cascade from Project) -------------
        Invoice i1 = new Invoice("INV-2026-0101", 725000, d("2026-02-01"), d("2026-03-03"),
                InvoiceStatus.PARTIALLY_PAID);
        Invoice i2 = new Invoice("INV-2026-0102", 725000, d("2026-05-02"), d("2026-06-01"),
                InvoiceStatus.ISSUED);
        Invoice i3 = new Invoice("INV-2026-0115", 310000, d("2026-04-05"), d("2026-05-05"),
                InvoiceStatus.OVERDUE);
        Invoice i4 = new Invoice("INV-2026-0120", 310000, d("2026-07-01"), d("2026-07-31"),
                InvoiceStatus.ISSUED);
        Invoice i5 = new Invoice("INV-2025-0400", 980000, d("2025-12-01"), d("2026-01-05"),
                InvoiceStatus.PAID);
        Invoice i6 = new Invoice("INV-2026-0130", 575000, d("2026-04-20"), d("2026-05-20"),
                InvoiceStatus.OVERDUE);
        Invoice i7 = new Invoice("INV-2026-0131", 575000, d("2026-09-15"), d("2026-10-15"),
                InvoiceStatus.DRAFT);
        Invoice i8 = new Invoice("INV-2025-0388", 1320000, d("2025-10-31"), d("2025-11-30"),
                InvoiceStatus.PAID);
        Invoice i9 = new Invoice("INV-2026-0140", 215000, d("2026-10-01"), d("2026-11-01"),
                InvoiceStatus.ISSUED);

        i1.addPayment(new Payment(300000, d("2026-02-20"), PaymentMethod.BANK_TRANSFER, "TRF-88213"));
        i1.addPayment(new Payment(150000, d("2026-04-11"), PaymentMethod.CHEQUE, "CHQ-10455"));
        i5.addPayment(new Payment(980000, d("2026-01-04"), PaymentMethod.BANK_TRANSFER, "TRF-90112"));
        i8.addPayment(new Payment(1320000, d("2025-11-27"), PaymentMethod.BANK_TRANSFER, "TRF-77410"));

        p1.addInvoice(i1);
        p1.addInvoice(i2);
        p2.addInvoice(i3);
        p2.addInvoice(i4);
        p3.addInvoice(i5);
        p4.addInvoice(i6);
        p4.addInvoice(i7);
        p6.addInvoice(i8);
        p5.addInvoice(i9);

    }
}
