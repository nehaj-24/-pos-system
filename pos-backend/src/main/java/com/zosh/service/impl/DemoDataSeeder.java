package com.zosh.service.impl;

import com.zosh.domain.BillingCycle;
import com.zosh.domain.UserRole;
import com.zosh.modal.*;
import com.zosh.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/** Adds realistic sample stores. Runs only with the "seed" profile. */
@Component
@Profile("seed")
@RequiredArgsConstructor
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final SubscriptionPlanRepository planRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment env;

    private String encodedPassword;

    private record ProductSeed(String category, String name, double mrp, double price,
                               String brand, String image) {}
    private record StoreSeed(String brand, String type, String description, String address,
                             String phone, String email, int branches, List<ProductSeed> products) {}

    @Override
    @Transactional
    public void run(String... args) {
        String rawPassword = env.getProperty("SEED_PASSWORD");
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException("Set SEED_PASSWORD before seeding.");
        }
        encodedPassword = passwordEncoder.encode(rawPassword);

        if (planRepository.count() == 0) {
            plan("Starter", 499.0, 2, 10, 100);
            plan("Pro", 1499.0, 10, 50, 1000);
        }

        List<StoreSeed> seeds = storeSeeds();
        int added = 0;
        for (int i = 0; i < seeds.size(); i++) {
            seedStore(i + 1, seeds.get(i));
            added++;
        }
        System.out.println("Store seeding finished. Checked " + added + " store profiles. Existing records were retained.");
    }

    private void plan(String name, double price, int branches, int users, int products) {
        SubscriptionPlan p = new SubscriptionPlan();
        p.setName(name);
        p.setDescription(name + " monthly plan");
        p.setPrice(price);
        p.setBillingCycle(BillingCycle.MONTHLY);
        p.setMaxBranches(branches);
        p.setMaxUsers(users);
        p.setMaxProducts(products);
        p.setEnableInventory(true);
        p.setEnableAdvancedReports(true);
        p.setEnableIntegrations(false);
        p.setEnableEcommerce(false);
        p.setEnableInvoiceBranding(false);
        p.setPrioritySupport(false);
        p.setEnableMultiLocation(true);
        planRepository.save(p);
    }

    private void seedStore(int number, StoreSeed data) {
        Store store = storeRepository.findAll().stream()
                .filter(s -> s.getBrand() != null && s.getBrand().equalsIgnoreCase(data.brand()))
                .findFirst().orElse(null);

        if (store == null) {
            store = new Store();
            store.setBrand(data.brand());
            store.setDescription(data.description());
            store.setStoreType(data.type());
            StoreContact contact = new StoreContact();
            contact.setAddress(data.address());
            contact.setPhone(data.phone());
            contact.setEmail(data.email());
            store.setContact(contact);
            store = storeRepository.save(store); // @PrePersist keeps status PENDING
        }

        User admin = store.getStoreAdmin();
        if (admin == null) {
            admin = getOrCreateUser("store" + String.format("%02d", number) + "@pnspos.local",
                    data.brand() + " Admin", UserRole.ROLE_STORE_ADMIN, store, null,
                    data.phone());
            store.setStoreAdmin(admin);
            storeRepository.save(store);
        } else if (admin.getStore() == null) {
            admin.setStore(store);
            userRepository.save(admin);
        }

        Map<String, Category> categories = new HashMap<>();
        for (Category existing : categoryRepository.findByStoreId(store.getId())) {
            if (existing.getName() != null) categories.put(existing.getName().toLowerCase(Locale.ROOT), existing);
        }

        List<Product> products = productRepository.findByStoreId(store.getId());
        Set<String> existingSkus = productRepository.findAll().stream().map(Product::getSku).filter(Objects::nonNull)
                .map(s -> s.toUpperCase(Locale.ROOT)).collect(Collectors.toSet());

        for (int p = 0; p < data.products().size(); p++) {
            ProductSeed item = data.products().get(p);
            String categoryKey = item.category().toLowerCase(Locale.ROOT);
            Category category = categories.get(categoryKey);
            if (category == null) {
                category = new Category();
                category.setName(item.category());
                category.setStore(store);
                category = categoryRepository.save(category);
                categories.put(categoryKey, category);
            }

            String sku = String.format("PNS-%02d-%03d", number, p + 1);
            if (!existingSkus.contains(sku)) {
                Product product = new Product();
                product.setName(item.name());
                product.setSku(sku);
                product.setDescription(item.name() + " - quality " + data.type().toLowerCase(Locale.ROOT) + " product.");
                product.setMrp(item.mrp());
                product.setSellingPrice(item.price());
                product.setBrand(item.brand());
                product.setImage("/products/" + item.image());
                product.setCategory(category);
                product.setStore(store);
                products.add(productRepository.save(product));
                existingSkus.add(sku);
            }
        }

        List<Branch> existingBranches = branchRepository.findByStoreId(store.getId());
        for (int b = 1; b <= data.branches(); b++) {
            final int branchNo = b;
            Branch branch = existingBranches.stream()
                    .filter(x -> x.getName() != null && x.getName().equalsIgnoreCase(data.brand() + " - Branch " + branchNo))
                    .findFirst().orElse(null);
            if (branch == null) {
                branch = new Branch();
                branch.setName(data.brand() + " - Branch " + b);
                branch.setAddress(data.address() + ", Branch " + b);
                branch.setPhone(data.phone());
                branch.setEmail("branch" + b + "." + number + "@pnspos.local");
                branch.setWorkingDays(new ArrayList<>(List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")));
                branch.setOpenTime(LocalTime.of(9, 0));
                branch.setCloseTime(LocalTime.of(21, 0));
                branch.setStore(store);
                branch = branchRepository.save(branch);
                existingBranches.add(branch);
            }

            User manager = branch.getManager();
            if (manager == null) {
                manager = getOrCreateUser("manager" + number + "" + b + "@pnspos.local",
                        data.brand() + " Branch " + b + " Manager", UserRole.ROLE_BRANCH_MANAGER,
                        store, branch, data.phone());
                branch.setManager(manager);
                branchRepository.save(branch);
            }
            getOrCreateUser("cashier" + number + "" + b + "@pnspos.local",
                    data.brand() + " Branch " + b + " Cashier", UserRole.ROLE_BRANCH_CASHIER,
                    store, branch, data.phone());

            Map<Long, Inventory> inventoryByProduct = new HashMap<>();
            for (Inventory inventory : inventoryRepository.findByBranchId(branch.getId())) {
                if (inventory.getProduct() != null) inventoryByProduct.put(inventory.getProduct().getId(), inventory);
            }
            for (Product product : products) {
                if (!inventoryByProduct.containsKey(product.getId())) {
                    Inventory inventory = new Inventory();
                    inventory.setBranch(branch);
                    inventory.setProduct(product);
                    inventory.setQuantity(35 + (number * 7 + b * 3) % 66);
                    inventoryRepository.save(inventory);
                }
            }
        }
    }

    private User getOrCreateUser(String email, String name, UserRole role, Store store,
                                 Branch branch, String phone) {
        User existing = userRepository.findByEmail(email);
        if (existing != null) return existing;
        User user = new User();
        user.setEmail(email);
        user.setFullName(name);
        user.setPassword(encodedPassword);
        user.setRole(role);
        user.setStore(store);
        user.setBranch(branch);
        user.setPhone(phone);
        user.setVerified(true);
        return userRepository.save(user);
    }

    private List<StoreSeed> storeSeeds() {
        List<ProductSeed> grocery = List.of(
                ps("Rice & Grains", "Sona Masoori Rice 5kg", 390, 365, "India Gate", "sona-masoori-rice-5kg.jpg"),
                ps("Pulses", "Toor Dal 1kg", 175, 160, "Tata Sampann", "toor-dal-1kg.jpg"),
                ps("Cooking Oil", "Sunflower Oil 1L", 160, 148, "Freedom", "sunflower-oil-1l.jpg"),
                ps("Biscuits", "Glucose Biscuits", 30, 28, "Parle", "glucose-biscuits.jpg"),
                ps("Snacks", "Potato Chips", 20, 18, "Lay's", "potato-chips.jpg"),
                ps("Snacks", "Roasted Peanuts", 80, 72, "Local Select", "roasted-peanuts.jpg"));
        List<ProductSeed> organic = List.of(
                ps("Millets", "Ragi Millet 1kg", 95, 88, "Organic Harvest", "ragi-millet-1kg.jpg"),
                ps("Millets", "Foxtail Millet 1kg", 145, 132, "Organic Harvest", "foxtail-millet-1kg.jpg"),
                ps("Sweeteners", "Jaggery 1kg", 110, 99, "Farm Fresh", "jaggery-1kg.jpg"),
                ps("Honey", "Forest Honey 500g", 280, 255, "Wild Roots", "forest-honey-500g.jpg"),
                ps("Cooking Oil", "Cold Pressed Groundnut Oil 1L", 260, 240, "Native Oils", "cold-pressed-groundnut-oil-1l.jpg"),
                ps("Spices", "Organic Turmeric 200g", 95, 85, "Pure Earth", "organic-turmeric-200g.jpg"));
        List<ProductSeed> pharmacy = List.of(
                ps("First Aid", "Bandage Roll", 35, 30, "HealthCare", "bandage-roll.jpg"),
                ps("First Aid", "Antiseptic Liquid", 95, 88, "Antiseptic", "antiseptic-liquid.jpg"),
                ps("Hygiene", "Hand Sanitiser", 75, 68, "SafeHands", "hand-sanitiser.jpg"),
                ps("Protective Care", "Face Masks Pack", 60, 50, "SafeHands", "face-masks-pack.jpg"),
                ps("Health Devices", "Digital Thermometer", 250, 220, "Dr. Care", "digital-thermometer.jpg"),
                ps("Health Devices", "BP Monitor", 1800, 1599, "Dr. Care", "bp-monitor.jpg"));
        List<ProductSeed> bakery = List.of(
                ps("Bread", "Milk Bread", 45, 40, "Daily Bake", "milk-bread.jpg"),
                ps("Bread", "Brown Bread", 55, 49, "Daily Bake", "brown-bread.jpg"),
                ps("Cakes", "Chocolate Cake", 450, 420, "Oven Fresh", "chocolate-cake.jpg"),
                ps("Cakes", "Cupcake", 55, 50, "Oven Fresh", "cupcake.jpg"),
                ps("Puffs", "Veg Puff", 25, 22, "Oven Fresh", "veg-puff.jpg"),
                ps("Puffs", "Egg Puff", 30, 27, "Oven Fresh", "egg-puff.jpg"));
        List<ProductSeed> electronics = List.of(
                ps("Accessories", "Phone Charger", 499, 399, "Voltix", "phone-charger.jpg"),
                ps("Accessories", "USB Cable", 199, 149, "Voltix", "usb-cable.jpg"),
                ps("Audio", "Wired Earphones", 399, 299, "SoundMax", "earphones.jpg"),
                ps("Power", "Power Bank", 1499, 1299, "Voltix", "power-bank.jpg"),
                ps("Lighting", "LED Bulb", 160, 135, "BrightHome", "led-bulb.jpg"),
                ps("Electrical", "Extension Board", 599, 499, "BrightHome", "extension-board.jpg"));
        List<ProductSeed> clothing = List.of(
                ps("Men's Wear", "Formal Shirt", 1299, 999, "Urban Thread", "formal-shirt.jpg"),
                ps("Men's Wear", "Blue Jeans", 1599, 1299, "Urban Thread", "blue-jeans.jpg"),
                ps("Casual Wear", "Cotton T-Shirt", 599, 449, "Cotton Co.", "cotton-t-shirt.jpg"),
                ps("Ethnic Wear", "Cotton Kurta", 999, 799, "Sutra", "cotton-kurta.jpg"),
                ps("Sarees", "Silk Saree", 2999, 2499, "Sutra", "silk-saree.jpg"),
                ps("Accessories", "Dupatta", 499, 399, "Sutra", "dupatta.jpg"));
        List<ProductSeed> stationery = List.of(
                ps("Notebooks", "Notebook", 60, 50, "Classmate", "notebook.jpg"),
                ps("Art Supplies", "Sketch Book", 120, 99, "Artline", "sketch-book.jpg"),
                ps("Writing", "Ball Pen Pack", 50, 45, "Reynolds", "ball-pen-pack.jpg"),
                ps("Art Supplies", "Colour Pencils", 110, 95, "Camlin", "colour-pencils.jpg"),
                ps("Office Supplies", "File Folder", 35, 30, "Solo", "file-folder.jpg"),
                ps("Office Supplies", "Stapler", 90, 79, "Kangaro", "stapler.jpg"));
        List<ProductSeed> flowers = List.of(
                ps("Bouquets", "Rose Bouquet", 650, 599, "Bloom House", "rose-bouquet.jpg"),
                ps("Bouquets", "Lily Bouquet", 850, 799, "Bloom House", "lily-bouquet.jpg"),
                ps("Garlands", "Jasmine Garland", 180, 150, "Bloom House", "jasmine-garland.jpg"),
                ps("Arrangements", "Orchid Arrangement", 1200, 1099, "Bloom House", "orchid-arrangement.jpg"),
                ps("Gift Hampers", "Chocolate Gift Hamper", 999, 899, "Gift Garden", "chocolate-gift-hamper.jpg"),
                ps("Gift Hampers", "Flower and Cake Hamper", 1499, 1349, "Gift Garden", "flower-and-cake-hamper.jpg"));
        List<ProductSeed> cafe = List.of(
                ps("Coffee", "Filter Coffee", 45, 40, "Cafe House", "filter-coffee.jpg"),
                ps("Coffee", "Cappuccino", 130, 120, "Cafe House", "cappuccino.jpg"),
                ps("Tea", "Masala Chai", 35, 30, "Cafe House", "masala-chai.jpg"),
                ps("Cold Beverages", "Cold Coffee", 145, 130, "Cafe House", "cold-coffee.jpg"),
                ps("Food", "Veg Sandwich", 110, 99, "Cafe Kitchen", "veg-sandwich.jpg"),
                ps("Desserts", "Brownie", 95, 85, "Cafe Kitchen", "brownie.jpg"));

        return List.of(
                ss("GreenMart Supermarket", "Grocery", "Neighbourhood supermarket for daily essentials", "Byatarayanapura, Bengaluru", "08040001001", 2, grocery),
                ss("CityFresh Grocers", "Grocery", "Everyday groceries and household essentials", "Mysore Road, Bengaluru", "08040001002", 3, grocery),
                ss("Nature Basket Organics", "Organic Store", "Organic grains, oils and natural foods", "Jayanagar, Bengaluru", "08040001003", 2, organic),
                ss("Root & Grain Organic Store", "Organic Store", "Naturally sourced pantry essentials", "Rajajinagar, Bengaluru", "08040001004", 1, organic),
                ss("WellCare Pharmacy", "Pharmacy", "Pharmacy and everyday healthcare essentials", "Kengeri, Bengaluru", "08040001005", 2, pharmacy),
                ss("MediPlus Health Store", "Pharmacy", "Healthcare, hygiene and medical devices", "Vijayanagar, Bengaluru", "08040001006", 3, pharmacy),
                ss("Daily Crust Bakery", "Bakery", "Fresh breads, cakes and savoury bakes", "Banashankari, Bengaluru", "08040001007", 2, bakery),
                ss("Oven Story Bakers", "Bakery", "Freshly baked breads and treats", "Nagarbhavi, Bengaluru", "08040001008", 1, bakery),
                ss("ElectroHub", "Electronics", "Mobile accessories and home electronics", "Malleshwaram, Bengaluru", "08040001009", 2, electronics),
                ss("BrightTech Electronics", "Electronics", "Everyday electronics and accessories", "Basavanagudi, Bengaluru", "08040001010", 3, electronics),
                ss("Urban Threads Clothing", "Clothing", "Casual, formal and ethnic clothing", "Commercial Street, Bengaluru", "08040001011", 2, clothing),
                ss("Sutra Fashion House", "Clothing", "Traditional and contemporary fashion", "J P Nagar, Bengaluru", "08040001012", 1, clothing),
                ss("PaperPoint Stationery", "Stationery", "School, art and office stationery", "Vijayanagar, Bengaluru", "08040001013", 2, stationery),
                ss("Bloom & Bliss Flowers", "Flower Shop", "Fresh bouquets, arrangements and gift hampers", "Indiranagar, Bengaluru", "08040001014", 1, flowers),
                ss("Bean & Brew Cafe", "Cafe", "Coffee, tea, sandwiches and desserts", "Koramangala, Bengaluru", "08040001015", 2, cafe)
        );
    }

    private ProductSeed ps(String category, String name, double mrp, double price, String brand, String image) {
        return new ProductSeed(category, name, mrp, price, brand, image);
    }

    private StoreSeed ss(String brand, String type, String description, String address,
                         String phone, int branches, List<ProductSeed> products) {
        String email = brand.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", ".") + "@pnspos.local";
        return new StoreSeed(brand, type, description, address, phone, email, branches, products);
    }
}
