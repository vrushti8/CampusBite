package com.example.campusbite.backend.config;

import com.example.campusbite.backend.model.MenuItem;
import com.example.campusbite.backend.repository.MenuItemRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MenuSeedData {
    @Bean
    CommandLineRunner seedMenu(MenuItemRepository menu) {
        return args -> {
            if (menu.count() > 0) return;
            menu.saveAll(List.of(
                    new MenuItem("masala_dosa", "Masala Dosa", "Crisp dosa with spiced potato masala", "South Indian", "🥞", new BigDecimal("85.00")),
                    new MenuItem("idli_vada", "Idli & Vada", "Soft idlis, medu vada, sambar and chutneys", "South Indian", "🍘", new BigDecimal("70.00")),
                    new MenuItem("medu_vada", "Medu Vada", "Golden lentil fritters with coconut chutney", "South Indian", "🍩", new BigDecimal("45.00")),
                    new MenuItem("samosa", "Punjabi Samosa", "Crispy pastry filled with potato and peas", "Snacks", "🥟", new BigDecimal("25.00")),
                    new MenuItem("vada_pav", "Mumbai Vada Pav", "Spiced potato vada, chutneys and soft pav", "Snacks", "🍔", new BigDecimal("40.00")),
                    new MenuItem("veg_fried_rice", "Veg Fried Rice", "Wok-tossed rice with fresh garden vegetables", "Meals", "🍚", new BigDecimal("110.00")),
                    new MenuItem("hakka_noodles", "Hakka Noodles", "Street-style noodles with crunchy vegetables", "Meals", "🍜", new BigDecimal("105.00")),
                    new MenuItem("uttapam", "Onion Uttapam", "Soft, savoury rice pancake topped with onion", "South Indian", "🫓", new BigDecimal("75.00")),
                    new MenuItem("pav_bhaji", "Pav Bhaji", "Mumbai-style buttery bhaji with toasted pav", "Meals", "🥘", new BigDecimal("95.00")),
                    new MenuItem("filter_coffee", "Filter Coffee", "Fresh South Indian filter kaapi", "Snacks", "☕", new BigDecimal("30.00"))
            ));
        };
    }
}
