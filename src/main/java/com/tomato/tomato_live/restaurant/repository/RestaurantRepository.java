
package com.tomato.tomato_live.restaurant.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.restaurant.entity.Restaurant;

public interface RestaurantRepository
        extends JpaRepository<Restaurant, Long> {
	Optional<Restaurant> findByUserId(Long userId);

}
