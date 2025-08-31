package com.diu.bussystem.repository;

import com.diu.bussystem.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BusRepository extends JpaRepository<Bus, Long> {
    List<Bus> findByFromLocationAndToLocationAndJourneyDateAndJourneyTime(
            String fromLocation, String toLocation, LocalDate journeyDate, LocalTime journeyTime);

    // BusRepository.java

    @Query("SELECT DISTINCT b.fromLocation FROM Bus b")
    List<String> findDistinctFromLocations();

    @Query("SELECT DISTINCT b.toLocation FROM Bus b")
    List<String> findDistinctToLocations();


    Iterable<Bus> findByJourneyDate(LocalDate today);

}
