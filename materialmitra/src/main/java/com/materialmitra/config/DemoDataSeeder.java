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

        listing(ravi, Category.WOOD, "Pine wood offcuts", "Clean pine offcuts from furniture production",
                "Pine", "30cm x 10cm x 2cm", 100, Unit.KG, ConditionGrade.GOOD, "Guntur", "Weekdays 10am to 5pm");
        listing(ravi, Category.METAL, "Steel pipe offcuts", "Mild steel pipe offcuts from workshop",
                "Mild steel", "1m length, 50mm diameter", 40, Unit.KG, ConditionGrade.FAIR, "Guntur", "Weekends only");
        listing(asha, Category.PACKAGING, "Corrugated cardboard sheets", "Unused sheets from product packaging",
                "Cardboard", "1m x 1m", 250, Unit.PIECES, ConditionGrade.NEW, "Vijayawada", "Any weekday");
        listing(asha, Category.TEXTILE, "Cotton fabric rolls", "Leftover cotton rolls from a tailoring unit",
                "100% cotton", "20m per roll", 12, Unit.PIECES, ConditionGrade.GOOD, "Vijayawada", "Call before visiting");
        listing(asha, Category.PLASTIC, "HDPE crates", "Used crates, cleaned",
                "HDPE", "60cm x 40cm x 30cm", 30, Unit.PIECES, ConditionGrade.FAIR, "Guntur", "Mornings only");

        log.info("Demo data created: 4 users and 5 listings");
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
                         ConditionGrade grade, String location, String pickup) {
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
        l.setStatus(ListingStatus.ACTIVE);
        listingRepository.save(l);
    }
}