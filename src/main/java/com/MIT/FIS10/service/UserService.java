package com.MIT.FIS10.service;

import com.MIT.FIS10.entity.User;
import com.MIT.FIS10.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // PAGINATION
    public Page<User> getPaginatedUsers(int page, int pageSize) {
        return userRepository.findAll(PageRequest.of(page, pageSize));
    }

    // GET ALL
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // SAVE
    public void saveUser(@Valid User user) {
        userRepository.save(user);
    }

    // FIND BY ID
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // DELETE
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }

    // DELETE ALL
    @Transactional
    public long deleteAllUsers() {
        long count = userRepository.count();
        userRepository.deleteAll();
        userRepository.resetAutoIncrement();
        return count;
    }

    // BULK DELETE
    @Transactional
    public Map<String, Object> bulkDelete(List<Long> ids) {
        List<Long> deleted = new ArrayList<>();
        List<String> errors  = new ArrayList<>();

        for (Long id : ids) {
            if (userRepository.existsById(id)) {
                userRepository.deleteById(id);
                deleted.add(id);
            } else {
                errors.add("ID " + id + " not found");
            }
        }

        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("deleted_count", deleted.size());
        result.put("deleted_ids",   deleted);
        result.put("errors",        errors);
        return result;
    }

    // UPDATE
    public void updateUser(Long id, User user) {
        User existingUser = userRepository.findById(id).orElse(null);

        if (existingUser != null) {
            existingUser.setName(user.getName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            existingUser.setGender(user.getGender());
            existingUser.setAddress(user.getAddress());
            existingUser.setProof(user.getProof());
            existingUser.setProofNumber(user.getProofNumber());

            userRepository.save(existingUser);
        }
    }

    // ✅ BULK INSERT (LAB 9)
    @Transactional
    public List<String> bulkInsert(List<User> users) {
        List<String> errors = new ArrayList<>();

        int batchSize = 50;
        List<User> batch = new ArrayList<>();

        for (int i = 0; i < users.size(); i++) {
            try {
                User user = users.get(i);

                // ✅ Validation
                if (user.getName() == null || user.getName().isEmpty() ||
                    user.getEmail() == null || user.getEmail().isEmpty()) {

                    errors.add("Invalid data at index " + i);
                    continue;
                }

                batch.add(user);

                if (batch.size() == batchSize) {
                    userRepository.saveAll(batch);
                    batch.clear();
                }

            } catch (Exception e) {
                errors.add("Error at index " + i + ": " + e.getMessage());
            }
        }

        if (!batch.isEmpty()) {
            userRepository.saveAll(batch);
        }

        return errors;
    }

    // ✅ GENERATE USERS (LAB 9)
    public List<User> generateUsers(int count) {
        List<User> users = new ArrayList<>();
        String[] genders = {"Male", "Female", "Other"};

        for (int i = 1; i <= count; i++) {
            User user = new User();
            user.setName("User" + i);
            user.setEmail("user" + i + "@example.com");
            user.setPhone("99999999" + String.format("%02d", i % 100));
            user.setAddress("Address " + i);
            user.setProof("Aadhar");
            user.setProofNumber("0000 0000 " + String.format("%04d", i));
            user.setGender(genders[i % 3]);
            users.add(user);
        }

        return users;
    }
}