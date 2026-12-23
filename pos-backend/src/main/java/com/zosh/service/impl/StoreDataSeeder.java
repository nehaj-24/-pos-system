package com.zosh.service.impl;

import com.zosh.domain.*;
import com.zosh.modal.*;
import com.zosh.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

@Component
@Profile("stores")
@RequiredArgsConstructor
public class StoreDataSeeder implements CommandLineRunner {

    private final EntityManager em;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;

    private final Random random = new Random(42);
    private final List<String> logins = new ArrayList<>();
    private final List<Object[]> dates = new ArrayList<>(); // table, id, createdAt
    private String hash;

    // name | type | area | status | branches
    private static final String[] STORES = {
            "Annapurna Provisions|Grocery|Jayanagar|ACTIVE|6",
            "Indiranagar Fresh Mart|Supermarket|Indiranagar|ACTIVE|5",
            "Malnad Organics|Organic Store|Malleshwaram|ACTIVE|3",
            "Arogya Pharmacy|Pharmacy|Basavanagudi|ACTIVE|2",
            "Koramangala Bake House|Bakery|Koramangala|ACTIVE|4",
            "Cauvery Electronics|Electronics|Vijayanagar|ACTIVE|3",
            "Namma Threads|Clothing|Rajajinagar|ACTIVE|1",
            "Akshara Stationers|Stationery|HSR Layout|ACTIVE|2",
            "Petal and Bloom|Flower Shop|Whitefield|ACTIVE|1",
            "Hebbal Coffee House|Cafe|Hebbal|ACTIVE|2",
            "Banashankari Stores|Grocery|Banashankari|PENDING|1",
            "Yelahanka Medicals|Pharmacy|Yelahanka|PENDING|1",
            "Marathahalli Cake Corner|Bakery|Marathahalli|PENDING|2",
            "BTM Mobile World|Electronics|BTM Layout|BLOCKED|1",
            "Electronic City Fashions|Clothing|Electronic City|BLOCKED|2"
    };

    // category | product | price in rupees, for each kind of shop
    private static final Map<String, List<String>> CATALOG = Map.ofEntries(
            Map.entry("Grocery", List.of(
                    "Staples|Sona Masoori Rice 5kg|420",
                    "Staples|Toor Dal 1kg|175",
                    "Staples|Sunflower Oil 1L|145",
                    "Snacks|Glucose Biscuits|10",
                    "Snacks|Potato Chips|20",
                    "Snacks|Roasted Peanuts|60")),
            Map.entry("Organic Store", List.of(
                    "Millets|Ragi Millet 1kg|90",
                    "Millets|Foxtail Millet 1kg|140",
                    "Natural Foods|Jaggery 1kg|110",
                    "Natural Foods|Forest Honey 500g|320",
                    "Natural Foods|Cold Pressed Groundnut Oil 1L|340",
                    "Natural Foods|Organic Turmeric 200g|95")),
            Map.entry("Pharmacy", List.of(
                    "First Aid|Bandage Roll|35",
                    "First Aid|Antiseptic Liquid|120",
                    "Hygiene|Hand Sanitiser|99",
                    "Hygiene|Face Masks Pack|80",
                    "Devices|Digital Thermometer|220",
                    "Devices|BP Monitor|1600")),
            Map.entry("Bakery", List.of(
                    "Bread|Milk Bread|45",
                    "Bread|Brown Bread|55",
                    "Cakes|Chocolate Cake|450",
                    "Cakes|Cupcake|60",
                    "Puffs|Veg Puff|25",
                    "Puffs|Egg Puff|30")),
            Map.entry("Electronics", List.of(
                    "Mobile Accessories|Phone Charger|499",
                    "Mobile Accessories|USB Cable|199",
                    "Mobile Accessories|Earphones|699",
                    "Mobile Accessories|Power Bank|1299",
                    "Home Electricals|LED Bulb|120",
                    "Home Electricals|Extension Board|350")),
            Map.entry("Clothing", List.of(
                    "Men|Formal Shirt|899",
                    "Men|Blue Jeans|1299",
                    "Men|Cotton T-Shirt|399",
                    "Women|Cotton Kurta|799",
                    "Women|Silk Saree|2499",
                    "Women|Dupatta|299")),
            Map.entry("Stationery", List.of(
                    "Books|Notebook|60",
                    "Books|Sketch Book|120",
                    "Writing|Ball Pen Pack|50",
                    "Writing|Colour Pencils|90",
                    "Office|File Folder|30",
                    "Office|Stapler|85")),
            Map.entry("Flower Shop", List.of(
                    "Flowers|Rose Bouquet|450",
                    "Flowers|Lily Bouquet|650",
                    "Flowers|Jasmine Garland|80",
                    "Flowers|Orchid Arrangement|1200",
                    "Gift Hampers|Chocolate Gift Hamper|899",
                    "Gift Hampers|Flower and Cake Hamper|1400")),
            Map.entry("Cafe", List.of(
                    "Hot Drinks|Filter Coffee|40",
                    "Hot Drinks|Cappuccino|120",
                    "Hot Drinks|Masala Chai|30",
                    "Cold Drinks|Cold Coffee|140",
                    "Food|Veg Sandwich|90",
                    "Food|Brownie|110")),
            Map.entry("Supermarket", List.of(
                    "Staples|Sona Masoori Rice 5kg|420",
                    "Staples|Toor Dal 1kg|175",
                    "Staples|Sunflower Oil 1L|145",
                    "Snacks|Glucose Biscuits|10",
                    "Snacks|Potato Chips|20",
                    "Snacks|Roasted Peanuts|60")));

    private static final String[] NAMES = {
            "Aarav Rao", "Diya Shetty", "Rohan Gowda", "Ananya Iyer", "Kiran Kumar", "Meera Nair",
            "Vikram Hegde", "Pooja Bhat", "Arjun Reddy", "Sneha Murthy", "Rahul Das", "Kavya Prasad",
            "Imran Khan", "Divya Menon", "Suresh Naik", "Lakshmi Devi", "Nikhil Jain", "Farah Ali"
    };

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (userRepository.findByEmail("owner@" + slug(STORES[0].split("\\|")[0]) + ".test") != null) {
            System.out.println("Store data already exists. Nothing added.");
            return;
        }
        String password = System.getenv("SEED_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Set SEED_PASSWORD before running the seeder");
        }
        hash = passwordEncoder.encode(password);
        logins.add("Store,Status,Branch,Role,Email");

        List<SubscriptionPlan> plans = List.of(
                plan("Starter", 499.0, 2, 10, 100),
                plan("Growth", 1499.0, 5, 30, 1000),
                plan("Business", 3999.0, 20, 200, 10000));

        for (int i = 0; i < STORES.length; i++) {
            seedStore(i, STORES[i].split("\\|"), plans);
        }

        em.flush();
        for (Object[] d : dates) {
            jdbc.update("UPDATE " + d[0] + " SET created_at = ? WHERE id = ?", d[2], d[1]);
        }
        Files.write(Path.of("store-logins.csv"), logins);
        System.out.println("Store data created. Logins saved in store-logins.csv");
    }

    private void seedStore(int index, String[] s, List<SubscriptionPlan> plans) {
        String name = s[0], area = s[2], slug = slug(name);
        StoreStatus status = StoreStatus.valueOf(s[3]);
        int branchCount = Integer.parseInt(s[4]);
        LocalDateTime opened = LocalDateTime.now().minusDays(
                status == StoreStatus.PENDING ? 1 + random.nextInt(10) : 70 + random.nextInt(250));

        User owner = user(person(), "owner@" + slug + ".test", UserRole.ROLE_STORE_ADMIN, null, null, opened);

        Store store = Store.builder()
                .brand(name).storeAdmin(owner).storeType(s[1])
                .description(s[1] + " serving " + area + ", Bengaluru")
                .contact(new StoreContact(area + ", Bengaluru", phone(), "contact@" + slug + ".test"))
                .build();
        em.persist(store);
        em.flush();
        store.setStatus(status); // set after saving, because new stores always start as PENDING
        owner.setStore(store);
        dates.add(new Object[]{"stores", store.getId(), opened});
        log(name, status, "All", owner);

        Map<String, Category> categories = new HashMap<>();
        List<Product> products = new ArrayList<>();
        List<String> items = CATALOG.get(s[1]);
        for (int p = 0; p < items.size(); p++) {
            String[] row = items.get(p).split("\\|");
            Category category = categories.computeIfAbsent(row[0], c -> {
                Category created = Category.builder().name(c).store(store).build();
                em.persist(created);
                return created;
            });
            double mrp = Double.parseDouble(row[2]);
            Product product = Product.builder()
                    .name(row[1]).sku(slug.toUpperCase() + "-" + (p + 1))
                    .description(row[1]).mrp(mrp).sellingPrice((double) Math.round(mrp * 0.95))
                    .brand(name).category(category).store(store)
                    .image("/products/" + row[1].toLowerCase().replaceAll("[^a-z0-9]+", "-") + ".jpg")
                    .build();
            em.persist(product);
            products.add(product);
        }

        List<Customer> customers = new ArrayList<>();
        for (int c = 0; c < 8; c++) {
            Customer customer = new Customer();
            customer.setStore(store);
            customer.setFullName(person());
            customer.setEmail("customer" + (c + 1) + "@" + slug + ".test");
            customer.setPhone(phone());
            em.persist(customer);
            customers.add(customer);
        }

        if (status == StoreStatus.PENDING) {
            subscription(store, plans.get(0), SubscriptionStatus.TRIAL, PaymentStatus.PENDING, 0, 14);
        } else {
            SubscriptionPlan plan = plans.get(branchCount > 3 ? 2 : branchCount > 1 ? 1 : 0);
            if (status == StoreStatus.BLOCKED) {
                subscription(store, plan, SubscriptionStatus.CANCELLED, PaymentStatus.FAILED, -40, -10);
            } else if (index == 6) {
                subscription(store, plan, SubscriptionStatus.EXPIRED, PaymentStatus.SUCCESS, -45, -15);
            } else {
                subscription(store, plan, SubscriptionStatus.ACTIVE, PaymentStatus.SUCCESS, -10, 20);
            }
            User storeManager = user(person(), "storemanager@" + slug + ".test",
                    UserRole.ROLE_STORE_MANAGER, store, null, opened);
            log(name, status, "All", storeManager);
        }

        for (int b = 1; b <= branchCount; b++) {
            String branchName = area + " Branch " + b;
            Branch branch = Branch.builder()
                    .name(branchName).address(b + ", Main Road, " + area + ", Bengaluru")
                    .phone(phone()).email("branch" + b + "@" + slug + ".test")
                    .workingDays(new ArrayList<>(List.of("MONDAY", "TUESDAY", "WEDNESDAY",
                            "THURSDAY", "FRIDAY", "SATURDAY")))
                    .openTime(LocalTime.of(8, 0)).closeTime(LocalTime.of(21, 0))
                    .store(store).build();
            em.persist(branch);

            User manager = user(person(), "manager" + b + "@" + slug + ".test",
                    UserRole.ROLE_BRANCH_MANAGER, store, branch, opened);
            branch.setManager(manager);
            log(name, status, branchName, manager);

            User cashier = user(person(), "cashier" + b + "@" + slug + ".test",
                    UserRole.ROLE_BRANCH_CASHIER, store, branch, opened);
            log(name, status, branchName, cashier);

            for (Product product : products) {
                int quantity = random.nextInt(8) == 0 ? random.nextInt(6) : 20 + random.nextInt(150);
                em.persist(Inventory.builder().branch(branch).product(product).quantity(quantity).build());
            }

            if (status != StoreStatus.PENDING) {
                int lastDay = status == StoreStatus.BLOCKED ? 15 : 0;
                for (int o = 0; o < 40; o++) {
                    int daysAgo = lastDay + (o < 4 ? 0 : random.nextInt(60 - lastDay));
                    order(branch, cashier, customers, products, daysAgo);
                }
            }
        }
    }

    private void order(Branch branch, User cashier, List<Customer> customers,
                       List<Product> products, int daysAgo) {
        LocalDateTime time = LocalDate.now().minusDays(daysAgo).atTime(8, 0)
                .plusMinutes(random.nextInt(13 * 60));
        if (time.isAfter(LocalDateTime.now())) {
            time = LocalDateTime.now().minusMinutes(random.nextInt(60));
        }
        PaymentType payment = PaymentType.values()[random.nextInt(PaymentType.values().length)];
        boolean refunded = random.nextInt(15) == 0;

        Order order = Order.builder()
                .branch(branch).cashier(cashier)
                .customer(customers.get(random.nextInt(customers.size())))
                .paymentType(payment)
                .status(refunded ? OrderStatus.REFUNDED : OrderStatus.COMPLETED)
                .totalAmount(0.0)
                .build();
        em.persist(order);

        double total = 0;
        for (int i = 0, n = 1 + random.nextInt(4); i < n; i++) {
            Product product = products.get(random.nextInt(products.size()));
            int quantity = 1 + random.nextInt(3);
            double price = product.getSellingPrice() * quantity;
            total += price;
            em.persist(OrderItem.builder().order(order).product(product)
                    .quantity(quantity).price(price).build());
        }
        order.setTotalAmount(total);
        dates.add(new Object[]{"orders", order.getId(), time});

        if (refunded) {
            Refund refund = new Refund();
            refund.setOrder(order);
            refund.setReason("Damaged item returned");
            refund.setAmount(total);
            refund.setCashier(cashier);
            refund.setBranch(branch);
            refund.setPaymentType(payment);
            refund.setCreatedAt(time);
            em.persist(refund);
        }
    }

    private SubscriptionPlan plan(String name, double price, int branches, int users, int products) {
        SubscriptionPlan plan = SubscriptionPlan.builder()
                .name(name).description(name + " plan").price(price)
                .billingCycle(BillingCycle.MONTHLY)
                .maxBranches(branches).maxUsers(users).maxProducts(products)
                .enableAdvancedReports(!name.equals("Starter")).enableInventory(true)
                .enableIntegrations(name.equals("Business")).enableEcommerce(name.equals("Business"))
                .enableInvoiceBranding(!name.equals("Starter")).prioritySupport(name.equals("Business"))
                .enableMultiLocation(true).extraFeatures(new ArrayList<>())
                .build();
        em.persist(plan);
        return plan;
    }

    private void subscription(Store store, SubscriptionPlan plan, SubscriptionStatus status,
                              PaymentStatus payment, int startOffset, int endOffset) {
        em.persist(Subscription.builder()
                .store(store).plan(plan).status(status).paymentStatus(payment)
                .startDate(LocalDate.now().plusDays(startOffset))
                .endDate(LocalDate.now().plusDays(endOffset))
                .build());
    }

    private User user(String fullName, String email, UserRole role, Store store, Branch branch,
                      LocalDateTime created) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(hash);
        user.setPhone(phone());
        user.setRole(role);
        user.setStore(store);
        user.setBranch(branch);
        user.setVerified(true);
        em.persist(user);
        dates.add(new Object[]{"users", user.getId(), created});
        return user;
    }

    private void log(String store, StoreStatus status, String branch, User user) {
        logins.add(String.join(",", store, status.name(), branch, user.getRole().name(), user.getEmail()));
    }

    private String person() {
        return NAMES[random.nextInt(NAMES.length)];
    }

    private String phone() {
        return "9" + (100000000 + random.nextInt(900000000));
    }

    private static String slug(String name) {
        return name.toLowerCase().replaceAll("[^a-z]", "");
    }
}
