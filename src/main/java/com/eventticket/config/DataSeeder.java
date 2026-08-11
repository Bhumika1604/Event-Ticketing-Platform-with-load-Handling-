package com.eventticket.config;

import com.eventticket.entity.*;
import com.eventticket.repository.CategoryRepository;
import com.eventticket.repository.EventRepository;
import com.eventticket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        List<Category> categories = seedCategories();
        seedEvents(categories);
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@eventticket.com")) {
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@eventticket.com")
                    .password(passwordEncoder.encode("admin123"))
                    .phone("9999999999")
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
        }
        if (!userRepository.existsByEmail("user@eventticket.com")) {
            User user = User.builder()
                    .name("Demo User")
                    .email("user@eventticket.com")
                    .password(passwordEncoder.encode("user123"))
                    .phone("8888888888")
                    .role(Role.USER)
                    .enabled(true)
                    .build();
            userRepository.save(user);
        }
    }

    private List<Category> seedCategories() {
        if (categoryRepository.count() > 0) {
            return categoryRepository.findAll();
        }
        List<Category> categories = List.of(
                Category.builder().name("Music").description("Live concerts and music festivals").icon("bi-music-note-beamed").build(),
                Category.builder().name("Sports").description("Sporting events and tournaments").icon("bi-trophy").build(),
                Category.builder().name("Technology").description("Tech conferences and hackathons").icon("bi-cpu").build(),
                Category.builder().name("Theatre").description("Drama, plays and stage performances").icon("bi-masks").build(),
                Category.builder().name("Comedy").description("Stand-up comedy shows").icon("bi-emoji-laughing").build(),
                Category.builder().name("Food & Drink").description("Food festivals and tasting events").icon("bi-cup-straw").build()
        );
        return categoryRepository.saveAll(categories);
    }

    private void seedEvents(List<Category> categories) {
        if (eventRepository.count() > 0) {
            return;
        }

        Category music = findCat(categories, "Music");
        Category sports = findCat(categories, "Sports");
        Category tech = findCat(categories, "Technology");
        Category theatre = findCat(categories, "Theatre");
        Category comedy = findCat(categories, "Comedy");
        Category food = findCat(categories, "Food & Drink");

        List<Event> events = List.of(
                Event.builder().title("Sunburn Music Festival")
                        .description("India's biggest electronic dance music festival featuring top international DJs, stunning stage design and an unforgettable night of music.")
                        .category(music).venue("DY Patil Stadium").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(30)).eventTime(LocalTime.of(18, 0))
                        .price(new BigDecimal("2499.00")).totalTickets(500).availableTickets(500)
                        .imageUrl("https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800").build(),

                Event.builder().title("Coldplay World Tour")
                        .description("Experience Coldplay live in concert with breathtaking visuals, pyrotechnics and their greatest hits performed live.")
                        .category(music).venue("Narendra Modi Stadium").city("Ahmedabad")
                        .eventDate(LocalDate.now().plusDays(45)).eventTime(LocalTime.of(19, 30))
                        .price(new BigDecimal("4999.00")).totalTickets(300).availableTickets(300)
                        .imageUrl("https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?w=800").build(),

                Event.builder().title("IPL T20 Championship Final")
                        .description("Watch the biggest cricket final of the season live with electrifying atmosphere and world-class cricketing action.")
                        .category(sports).venue("Wankhede Stadium").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(20)).eventTime(LocalTime.of(19, 0))
                        .price(new BigDecimal("3499.00")).totalTickets(400).availableTickets(400)
                        .imageUrl("https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=800").build(),

                Event.builder().title("National Marathon 2026")
                        .description("Join thousands of runners in the city's biggest marathon event with categories for all skill levels.")
                        .category(sports).venue("Marine Drive").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(15)).eventTime(LocalTime.of(6, 0))
                        .price(new BigDecimal("799.00")).totalTickets(1000).availableTickets(1000)
                        .imageUrl("https://images.unsplash.com/photo-1552674605-db6ffd4facb5?w=800").build(),

                Event.builder().title("TechCrunch Disrupt Summit")
                        .description("A gathering of the brightest minds in technology featuring keynotes, startup pitches and networking opportunities.")
                        .category(tech).venue("Bombay Exhibition Centre").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(25)).eventTime(LocalTime.of(9, 0))
                        .price(new BigDecimal("5999.00")).totalTickets(200).availableTickets(200)
                        .imageUrl("https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800").build(),

                Event.builder().title("AI & Future Tech Hackathon")
                        .description("48-hour hackathon bringing together developers, designers and innovators to build the next big AI product.")
                        .category(tech).venue("IIT Campus").city("Delhi")
                        .eventDate(LocalDate.now().plusDays(35)).eventTime(LocalTime.of(8, 0))
                        .price(new BigDecimal("999.00")).totalTickets(150).availableTickets(150)
                        .imageUrl("https://images.unsplash.com/photo-1504384308090-c894fdcc538d?w=800").build(),

                Event.builder().title("Hamlet - A Modern Retelling")
                        .description("A gripping modern adaptation of Shakespeare's classic tragedy performed by an award-winning theatre troupe.")
                        .category(theatre).venue("Prithvi Theatre").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(10)).eventTime(LocalTime.of(19, 0))
                        .price(new BigDecimal("1299.00")).totalTickets(120).availableTickets(120)
                        .imageUrl("https://images.unsplash.com/photo-1503095396549-807759245b35?w=800").build(),

                Event.builder().title("Stand-Up Comedy Night with Zakir Khan")
                        .description("An evening full of laughter with one of India's most loved stand-up comedians performing his latest material.")
                        .category(comedy).venue("Comedy Store").city("Bengaluru")
                        .eventDate(LocalDate.now().plusDays(12)).eventTime(LocalTime.of(20, 0))
                        .price(new BigDecimal("899.00")).totalTickets(250).availableTickets(250)
                        .imageUrl("https://images.unsplash.com/photo-1585699324551-f6c309eedeca?w=800").build(),

                Event.builder().title("Great Indian Food Festival")
                        .description("A culinary journey through India's diverse regional cuisines with live cooking stations and celebrity chefs.")
                        .category(food).venue("Jio Garden").city("Mumbai")
                        .eventDate(LocalDate.now().plusDays(18)).eventTime(LocalTime.of(12, 0))
                        .price(new BigDecimal("599.00")).totalTickets(600).availableTickets(600)
                        .imageUrl("https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800").build(),

                Event.builder().title("Craft Beer & Wine Expo")
                        .description("Sample the finest craft beers and wines from across the country paired with gourmet food trucks.")
                        .category(food).venue("Palace Grounds").city("Bengaluru")
                        .eventDate(LocalDate.now().plusDays(22)).eventTime(LocalTime.of(17, 0))
                        .price(new BigDecimal("1499.00")).totalTickets(350).availableTickets(350)
                        .imageUrl("https://images.unsplash.com/photo-1600788886242-5c96aabe3757?w=800").build()
        );

        eventRepository.saveAll(events);
    }

    private Category findCat(List<Category> categories, String name) {
        return categories.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Category not found: " + name));
    }
}
