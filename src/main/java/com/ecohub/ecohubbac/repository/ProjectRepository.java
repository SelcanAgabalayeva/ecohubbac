package com.ecohub.ecohubbac.repository;

import com.ecohub.ecohubbac.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT p
        FROM Project p
        WHERE p.category.name = :categoryName
        ORDER BY p.createdAt DESC
    """)
    List<Project> findByCategoryNameOrderByCreatedAtDesc(
            @Param("categoryName") String categoryName
    );
}
