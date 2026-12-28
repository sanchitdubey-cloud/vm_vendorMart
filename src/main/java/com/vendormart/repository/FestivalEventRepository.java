package com.vendormart.repository;

import com.vendormart.model.EventStatus;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FestivalEventRepository extends JpaRepository<FestivalEvent, Long> {
    List<FestivalEvent> findAllByOrderByStartDateAsc();
    List<FestivalEvent> findByOrganizerOrderByStartDateAsc(User organizer);
    List<FestivalEvent> findByStatusOrderByStartDateAsc(EventStatus status);
    Optional<FestivalEvent> findByEventCode(String eventCode);

    @Query("""
           SELECT e FROM FestivalEvent e
           WHERE (:q IS NULL OR :q = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.city) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.state) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.themeState) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.description) LIKE LOWER(CONCAT('%', :q, '%')))
             AND (:category IS NULL OR :category = '' OR e.category = :category)
             AND (:state IS NULL OR :state = '' OR e.state = :state OR e.themeState = :state)
           ORDER BY e.startDate ASC
           """)
    List<FestivalEvent> searchEvents(@Param("q") String q,
                                     @Param("category") String category,
                                     @Param("state") String state);

    @Query("""
           SELECT e FROM FestivalEvent e
           WHERE (:q IS NULL OR :q = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.city) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.state) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.themeState) LIKE LOWER(CONCAT('%', :q, '%'))
                  OR LOWER(e.description) LIKE LOWER(CONCAT('%', :q, '%')))
             AND (:category IS NULL OR :category = '' OR e.category = :category)
             AND (:state IS NULL OR :state = '' OR e.state = :state OR e.themeState = :state)
           """)
    Page<FestivalEvent> searchEventsPaged(@Param("q") String q,
                                          @Param("category") String category,
                                          @Param("state") String state,
                                          Pageable pageable);

    @Query("SELECT DISTINCT e.category FROM FestivalEvent e ORDER BY e.category")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT e.state FROM FestivalEvent e ORDER BY e.state")
    List<String> findDistinctStates();
}
