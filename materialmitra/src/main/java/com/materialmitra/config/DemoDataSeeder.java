package com.materialmitra.config;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.Unit;
import com.materialmitra.entity.User;
import com.materialmitra.repository.ListingRepository;
import com.materialmitra.repository.UserRepository;

@Component
@Order(2)
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.demo-data:false}")
    private boolean enabled;

    public DemoDataSeeder(UserRepository userRepository,
                          ListingRepository listingRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled || listingRepository.count() > 0) {
            return;
        }

        User ravi = user("Ravi Supplier", "ravi@test.com", Role.SUPPLIER);
        User asha = user("Asha Workshop", "asha@test.com", Role.SUPPLIER);
        user("Meena Buyer", "meena@test.com", Role.BUYER);
        user("Kiran Repairs", "kiran@test.com", Role.BUYER);

        // WOOD
        listing(ravi, Category.WOOD, "Pine wood offcuts", "Clean pine offcuts from furniture production",
                "Pine", "30cm x 10cm x 2cm", 100, Unit.KG, ConditionGrade.GOOD, "Guntur", "Weekdays 10am to 5pm", "wood1");
        listing(asha, Category.WOOD, "Teak plank ends", "Short teak planks, good for small crafts",
                "Teak", "60cm x 15cm x 3cm", 80, Unit.KG, ConditionGrade.NEW, "Vijayawada", "Any weekday", "wood2");

        // METAL
        listing(ravi, Category.METAL, "Steel pipe offcuts", "Mild steel pipe offcuts from workshop",
                "Mild steel", "1m length, 50mm diameter", 40, Unit.KG, ConditionGrade.FAIR, "Guntur", "Weekends only", "metal1");
        listing(asha, Category.METAL, "Aluminium sheet scraps", "Flat aluminium sheet cut-offs",
                "Aluminium", "50cm x 50cm x 2mm", 60, Unit.KG, ConditionGrade.GOOD, "Tenali", "Mornings only", "metal2");

        // PLASTIC
        listing(asha, Category.PLASTIC, "HDPE crates", "Used crates, cleaned",
                "HDPE", "60cm x 40cm x 30cm", 30, Unit.PIECES, ConditionGrade.FAIR, "Guntur", "Mornings only", "plastic1");
        listing(ravi, Category.PLASTIC, "PET bottle crates", "Sturdy crates from a bottling unit",
                "PET", "50cm x 35cm x 25cm", 45, Unit.PIECES, ConditionGrade.GOOD, "Mangalagiri", "Call before visiting", "plastic2");

        // TEXTILE
        listing(asha, Category.TEXTILE, "Cotton fabric rolls", "Leftover cotton rolls from a tailoring unit",
                "100% cotton", "20m per roll", 12, Unit.PIECES, ConditionGrade.GOOD, "Vijayawada", "Call before visiting", "textile1");
        listing(ravi, Category.TEXTILE, "Denim fabric offcuts", "Denim cut-offs, mixed sizes",
                "Cotton denim", "Mixed", 70, Unit.KG, ConditionGrade.FAIR, "Guntur", "Weekdays after 4pm", "textile2");

        // PACKAGING
        listing(asha, Category.PACKAGING, "Corrugated cardboard sheets", "Unused sheets from product packaging",
                "Cardboard", "1m x 1m", 250, Unit.PIECES, ConditionGrade.NEW, "Vijayawada", "Any weekday", "packaging1");
        listing(ravi, Category.PACKAGING, "Bubble wrap rolls", "Clean bubble wrap from electronics shipments",
                "Polyethylene", "50m per roll", 20, Unit.PIECES, ConditionGrade.GOOD, "Tenali", "Weekends only", "packaging2");

        // ELECTRONICS
        listing(ravi, Category.ELECTRONICS, "Used circuit boards", "Working and non-working boards for parts",
                "PCB, copper", "Various", 35, Unit.PIECES, ConditionGrade.FAIR, "Guntur", "By appointment", "electronics1");
        listing(asha, Category.ELECTRONICS, "LED strip leftovers", "Unused LED strips from an event setup",
                "LED, PVC", "5m per strip", 25, Unit.PIECES, ConditionGrade.GOOD, "Vijayawada", "Any weekday", "electronics2");

        // GLASS
        listing(asha, Category.GLASS, "Glass bottles (clear)", "Washed clear glass bottles",
                "Soda-lime glass", "750ml", 300, Unit.PIECES, ConditionGrade.GOOD, "Mangalagiri", "Mornings only", "glass1");
        listing(ravi, Category.GLASS, "Window glass panes", "Cut panes from a renovation",
                "Float glass", "60cm x 90cm x 4mm", 14, Unit.PIECES, ConditionGrade.FAIR, "Guntur", "Handle with care, weekends", "glass2");

        // CONSTRUCTION
        listing(ravi, Category.CONSTRUCTION, "Red clay bricks", "Leftover bricks from a boundary wall",
                "Clay", "23cm x 11cm x 7cm", 500, Unit.PIECES, ConditionGrade.GOOD, "Tenali", "Bring your own vehicle", "construction1");
        listing(asha, Category.CONSTRUCTION, "Ceramic floor tiles", "Unopened boxes, one design",
                "Ceramic", "40cm x 40cm", 90, Unit.SQUARE_METRES, ConditionGrade.NEW, "Vijayawada", "Weekdays 10am to 5pm", "construction2");

        // OTHER
        listing(asha, Category.OTHER, "Wooden pallets", "Used pallets in good shape",
                "Pine", "120cm x 100cm", 40, Unit.PIECES, ConditionGrade.GOOD, "Guntur", "Any weekday", "other1");
        listing(ravi, Category.OTHER, "Rubber conveyor belt pieces", "Cut belt pieces, useful as mats or liners",
                "Rubber", "1m x 0.5m", 18, Unit.PIECES, ConditionGrade.FAIR, "Mangalagiri", "Call before visiting", "other2");

        log.info("Demo data created: 4 users and 18 listings");
    }

    private User user(String name, String email, Role role) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode("Password123"));
            u.setRole(role);
            return userRepository.save(u);
        });
    }

    private void listing(User supplier, Category category, String title, String description,
                         String composition, String dimensions, int qty, Unit unit,
                         ConditionGrade grade, String location, String pickup, String image) {
        MaterialListing l = new MaterialListing();
        l.setSupplier(supplier);
        l.setCategory(category);
        l.setTitle(title);
        l.setDescription(description);
        l.setComposition(composition);
        l.setDimensions(dimensions);
        l.setTotalQuantity(new BigDecimal(qty));
        l.setAvailableQuantity(new BigDecimal(qty));
        l.setUnit(unit);
        l.setConditionGrade(grade);
        l.setLocation(location);
        l.setPickupTerms(pickup);
        l.setImageUrl("/images/categories/" + image + ".jpg");
        l.setStatus(ListingStatus.ACTIVE);
        listingRepository.save(l);
    }
}