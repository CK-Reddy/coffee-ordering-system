package com.coffee.ordering.cart.service;

import com.coffee.ordering.cart.dto.AddToCartRequest;
import com.coffee.ordering.cart.dto.CartResponse;
import com.coffee.ordering.cart.entity.Cart;
import com.coffee.ordering.cart.entity.CartLine;
import com.coffee.ordering.cart.mapper.CartMapper;
import com.coffee.ordering.cart.repository.CartRepository;
import com.coffee.ordering.menu.entity.ItemOption;
import com.coffee.ordering.menu.entity.MenuItem;
import com.coffee.ordering.menu.repository.ItemOptionRepository;
import com.coffee.ordering.menu.repository.MenuItemRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.coffee.ordering.common.ResourceNotFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final MenuItemRepository menuItemRepository;
    private final ItemOptionRepository itemOptionRepository;
    private final CartMapper cartMapper;

    public CartService(CartRepository cartRepository, MenuItemRepository menuItemRepository, ItemOptionRepository itemOptionRepository, CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.menuItemRepository = menuItemRepository;
        this.itemOptionRepository = itemOptionRepository;
        this.cartMapper = cartMapper;
    }

    @Transactional
    public CartResponse addItem(Long cartId, AddToCartRequest request){
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart not found: " + cartId));

        MenuItem menuItem = menuItemRepository.findById(request.menuItemId())
                .orElseThrow(()-> new ResourceNotFoundException("Menu item not found: " + request.menuItemId()));

        Set<Long> optionIds = new HashSet<>(request.optionIds());
        List<ItemOption> foundOptions = itemOptionRepository.findAllById(optionIds);

        if(foundOptions.size() != optionIds.size()){
            throw new IllegalArgumentException("One or more options not found");
        }

        for(ItemOption option : foundOptions){
            if(!option.getMenuItem().getId().equals(menuItem.getId())){
                throw new IllegalArgumentException("Option " + option.getId() + " does not belong to menu item " + menuItem.getId());
            }
        }

        Set<ItemOption> options = new HashSet<>(foundOptions);

        CartLine matchingLine = null;
        for(CartLine line : cart.getLines()){
            if(line.getMenuItem().getId().equals(menuItem.getId()) && line.getOptions().equals(options)){
                matchingLine = line;
                break;
            }
        }
        if(matchingLine != null){
            matchingLine.setQuantity(matchingLine.getQuantity() + request.quantity());
        } else {
            CartLine newLine = new CartLine();
            newLine.setCart(cart);
            newLine.setMenuItem(menuItem);
            newLine.setOptions(options);
            newLine.setQuantity(request.quantity());
            cart.getLines().add(newLine);
        }

        Cart savedCart = cartRepository.save(cart);
        return  cartMapper.toResponse(savedCart);
     }

     @Transactional
     public CartResponse createCart(){
        Cart cart = new Cart();
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
     }

     @Transactional (readOnly = true)
        public CartResponse getCart(Long cartId) {
            Cart cart = cartRepository.findById(cartId)
                    .orElseThrow(()-> new ResourceNotFoundException("Cart not found: " + cartId));
            return cartMapper.toResponse(cart);
         }

         @Transactional
         public CartResponse removeLine(Long cartId, Long lineId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart not found: " + cartId));

        CartLine lineToRemove = null;
        for(CartLine line : cart.getLines()){
            if(line.getId().equals(lineId)){
                lineToRemove = line;
                break;
            }
        }
        if(lineToRemove == null){
            throw new ResourceNotFoundException("Cart line not found: " + lineId);
        }

        cart.getLines().remove(lineToRemove);
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

}
