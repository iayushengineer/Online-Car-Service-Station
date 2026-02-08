package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.UserDao;
import com.app.pojos.User;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service(value = "userService")
@Transactional
public class UserService implements IUserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    @Lazy // ADD THIS to break circular dependency
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
        Optional<User> user = userDao.findByEmail(userEmail);
        if (user.isPresent()) {
            User validateUser = user.get();

            return new org.springframework.security.core.userdetails.User(
                    validateUser.getEmail(),
                    validateUser.getPassword(),
                    validateUser.getActive() == 1,
                    true, true, true,
                    getAuthorities(validateUser.getRole()));
        }
        throw new UsernameNotFoundException("Invalid Credentials");
    }

    private List<SimpleGrantedAuthority> getAuthorities(User.Role role) {
        return Arrays.asList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public User addUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userDao.save(user);
    }

    @Override
    public User findByEmail(String userEmail) {
        Optional<User> user = userDao.findByEmail(userEmail);
        return user.orElse(null);
    }

    @Override
    public User deactivateUser(String userEmail) {
        Optional<User> user_ = userDao.findByEmail(userEmail);
        if (user_.isPresent()) {
            User user = user_.get();
            user.setActive(0);
            return userDao.save(user);
        } else
            return null;
    }

    @Override
    public User activateUser(String userEmail) {
        Optional<User> user_ = userDao.findByEmail(userEmail);
        if (user_.isPresent()) {
            User user = user_.get();
            user.setActive(1);
            return userDao.save(user);
        } else
            return null;
    }

    @Override
    public void deleteUser(String userEmail) {
        User user = findByEmail(userEmail);
        if (user != null) {
            userDao.deleteById(user.getId());
        }
    }

    // ADDED: Method called by AuthController
    public boolean existsByEmail(String email) {
        return userDao.findByEmail(email).isPresent();
    }

    // ADDED: Method called by AuthController
    public User saveUser(User user) {
        return userDao.saveAndFlush(user);
    }

    // Refresh token methods
    public void saveRefreshToken(String email, String refreshToken, LocalDateTime expiry) {
        User user = findByEmail(email);
        if (user != null) {
            user.setRefreshToken(refreshToken);
            user.setRefreshTokenExpiry(expiry);
            userDao.save(user);
        }
    }

    public boolean validateRefreshToken(String email, String refreshToken) {
        User user = findByEmail(email);
        if (user != null) {
            String storedToken = user.getRefreshToken();
            LocalDateTime expiry = user.getRefreshTokenExpiry();

            return storedToken != null &&
                    storedToken.equals(refreshToken) &&
                    (expiry == null || expiry.isAfter(LocalDateTime.now()));
        }
        return false;
    }

    public void clearRefreshToken(String email) {
        User user = findByEmail(email);
        if (user != null) {
            user.setRefreshToken(null);
            user.setRefreshTokenExpiry(null);
            userDao.save(user);
        }
    }
}