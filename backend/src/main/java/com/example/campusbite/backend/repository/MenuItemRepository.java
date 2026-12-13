package com.example.campusbite.backend.repository;

import com.example.campusbite.backend.model.MenuItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, String> {
    List<MenuItem> findByAvailableTrueOrderByCategoryAscNameAsc();
}
