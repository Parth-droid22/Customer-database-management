package com.MIT.FIS10.controller;

import com.MIT.FIS10.service.UserService;
import com.MIT.FIS10.entity.User;



import java.util.List;  


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // HOME
    @GetMapping("/")
    public String home() {
        return "home";
    }

    // USERS LIST + PAGINATION
    @GetMapping("/users")
    public String getUsers(@RequestParam(defaultValue = "1") int page, Model model) {

        Page<User> userPage = userService.getPaginatedUsers(page - 1, 500);

        model.addAttribute("users", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());

        return "users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        return "userform";
    }

    @PostMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return "redirect:/users";
    }

    @PostMapping("/users/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute User user) {
        userService.updateUser(id, user);
        return "redirect:/users";
    }

    // STEP 1
    @GetMapping("/customer/name")
    public String namePage(Model model) {
        model.addAttribute("user", new User());
        return "customer-name";
    }

    // STEP 2
    @PostMapping("/customer/details")
    public String details(@ModelAttribute User user, Model model) {
        model.addAttribute("user", user);
        return "customer-details";
    }

    // STEP 3
    @PostMapping("/customer/contact")
    public String contact(@ModelAttribute User user, Model model) {
        model.addAttribute("user", user);
        return "customer-contact";
    }

    // STEP 4
    @PostMapping("/customer/address")
    public String address(@ModelAttribute User user, Model model) {
        model.addAttribute("user", user);
        return "customer-address";
    }

    // STEP 5
    @PostMapping("/customer/proof")
    public String proof(@ModelAttribute User user, Model model) {
        model.addAttribute("user", user);
        return "customer-proof";
    }

    // FINAL SAVE
    @PostMapping("/customer/save")
    public String save(@ModelAttribute User user) {
        userService.saveUser(user);
        return "redirect:/users";
    }

    //  DELETE ALL USERS
    @DeleteMapping("/delete-all")
    public ResponseEntity<?> deleteAll() {
        long count = userService.deleteAllUsers();
        return ResponseEntity.ok("Deleted " + count + " users successfully");
    }

    // BULK DELETE API
    @DeleteMapping("/bulk-delete")
    public ResponseEntity<?> bulkDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().body("No IDs provided");
        }
        return ResponseEntity.ok(userService.bulkDelete(ids));
    }

    //  BULK GENERATION API
    @PostMapping("/bulk-generate")
    public ResponseEntity<?> generateBulk(@RequestParam int count) {

        List<User> users = userService.generateUsers(count);
        List<String> errors = userService.bulkInsert(users);

        if (errors.isEmpty()) {
            return ResponseEntity.ok("Bulk users generated successfully");
        } else {
            return ResponseEntity.status(207).body(errors);
        }
    }
}