
package com.tomato.tomato_live.menu.service;

import org.springframework.stereotype.Service;
import java.util.List;
import com.tomato.tomato_live.menu.dto.MenuItemResponse;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.menu.dto.MenuItemRequest;
import com.tomato.tomato_live.menu.entity.MenuItem;
import com.tomato.tomato_live.menu.repository.MenuItemRepository;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(
            MenuItemRepository menuItemRepository,
            RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public MenuItem addMenuItem(Long restaurantId, MenuItemRequest request) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() ->
                    new RuntimeException("Restaurant not found"));

        MenuItem item = new MenuItem();
        item.setRestaurant(restaurant);
        item.setName(request.name());
        item.setPrice(request.price());
        item.setAvailable(true);

        return menuItemRepository.save(item);
    }
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAvailableMenuItems(Long restaurantId) {

        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RuntimeException("Restaurant not found");
        }

        return menuItemRepository
                .findByRestaurantIdAndAvailableTrue(restaurantId)
                .stream()
                .map(item -> new MenuItemResponse(
                        item.getId(),
                        item.getName(),
                        item.getPrice(),
                        item.getAvailable()
                ))
                .toList();
    }
}
