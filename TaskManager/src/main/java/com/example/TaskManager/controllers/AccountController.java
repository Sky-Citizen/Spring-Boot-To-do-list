package com.example.TaskManager.controllers;


import com.example.TaskManager.models.AppUser;
import com.example.TaskManager.models.SignUpDto;
import com.example.TaskManager.repository.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping()
public class AccountController {

    @Autowired
    private AppUserRepository repo;

    @GetMapping("/signup")
    public String signup(Model model){
        model.addAttribute("signUpDto", new SignUpDto());
        model.addAttribute("success", false);
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(Model model,
                         @Valid @ModelAttribute SignUpDto signUpDto,
                         BindingResult result
                         ){
        if (!signUpDto.getPassword().equals(signUpDto.getConfirmPassword())){
            result.addError(
                    new FieldError("signupDto", "confirmPassword",
                            "Password and Confirm Password do not match")

            );
        }

        AppUser appUser = repo.findByEmail(signUpDto.getEmail());
        if (appUser != null){
            result.addError(
                    new FieldError("signupDto", "email"
                            , "Email address is already used")
            );
        }

        if (result.hasErrors()){
            return "signup";
        }
        try{
            var bCryptEncoder = new BCryptPasswordEncoder();

            AppUser newUser = new AppUser();
            newUser.setFirstName(signUpDto.getFirstName());
            newUser.setLastName(signUpDto.getLastName());
            newUser.setEmail(signUpDto.getEmail());
            newUser.setPassword(bCryptEncoder.encode(signUpDto.getPassword()));

            repo.save(newUser);

            model.addAttribute("signupDto", new SignUpDto());
            model.addAttribute("success", true);

            return "redirect:/login";
        }
        catch (Exception ex){
            result.addError(
                    new FieldError("signupDto", "signupDto"
                            , ex.getMessage())
            );
        }
        return "signup";
    }
}
