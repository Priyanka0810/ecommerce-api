package com.priyanka.ecommerce_api.repository;

import com.priyanka.ecommerce_api.model.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist,Long> {



    Optional<Wishlist> findByUserId(Long aLong);


}
