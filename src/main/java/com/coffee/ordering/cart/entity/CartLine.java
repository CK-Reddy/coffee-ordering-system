package com.coffee.ordering.cart.entity;

import com.coffee.ordering.menu.entity.*;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cart_lines")
@Getter
@Setter
@NoArgsConstructor

public class CartLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "cart_line_options", joinColumns = @JoinColumn(name = "cart_line_id"), inverseJoinColumns =
    @JoinColumn(name = "item_option_id"))
    private Set<ItemOption> options = new HashSet<>();

    @Column(nullable = false)
    private int quantity;

}
