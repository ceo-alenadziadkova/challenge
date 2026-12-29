package com.alena.hotelsearch.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface HotelSearchJpaRepository extends JpaRepository<HotelSearchEntity, String> {

    @Query("""
            select count(entity) from HotelSearchEntity entity
            where entity.hotelId = :hotelId
              and entity.checkIn = :checkIn
              and entity.checkOut = :checkOut
              and entity.ages = :ages
            """)
    long countIdentical(
            @Param("hotelId") String hotelId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("ages") String ages
    );
}
