package com.example.campusbite.backend.repository;

import com.example.campusbite.backend.model.CampusOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CampusOrderRepository extends JpaRepository<CampusOrder, String> {
    @Query("select distinct o from CampusOrder o left join fetch o.items i left join fetch i.menuItem where o.id = :id")
    Optional<CampusOrder> findFullById(@Param("id") String id);

    @Query("select distinct o from CampusOrder o left join fetch o.items i left join fetch i.menuItem where o.studentId = :studentId order by o.createdAt desc")
    List<CampusOrder> findFullByStudentId(@Param("studentId") String studentId);

    @Query("select distinct o from CampusOrder o left join fetch o.items i left join fetch i.menuItem order by o.createdAt desc")
    List<CampusOrder> findAllFull();
}
