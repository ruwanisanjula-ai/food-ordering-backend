package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.UserResponse;
import com.cmjd.food_ordering.entity.User;
import com.cmjd.food_ordering.exception.BadRequestException;
import com.cmjd.food_ordering.exception.ResourceNotFoundException;
import com.cmjd.food_ordering.repository.CartRepository;
import com.cmjd.food_ordering.repository.OrderRepository;
import com.cmjd.food_ordering.repository.UserRepository;
import com.cmjd.food_ordering.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public UserResponse getMe() {
        return toResponse(userRepository.findByEmail(SecurityUtil.currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    public void delete(Long id) {
        User user = find(id);
        if (user.getEmail().equals(SecurityUtil.currentEmail())) {
            throw new BadRequestException("You cannot delete your own account");
        }
        if (!orderRepository.findByUserIdOrderByCreatedAtDesc(id).isEmpty()) {
            throw new BadRequestException("Cannot delete a user who has orders");
        }
        cartRepository.findByUserId(id).ifPresent(cartRepository::delete);
        userRepository.delete(user);
        log.info("User deleted: id={}, email={}", id, user.getEmail());
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }
}
