package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item,Long> {
}
