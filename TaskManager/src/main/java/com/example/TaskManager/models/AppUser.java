package com.example.TaskManager.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name="app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "firstname", nullable = false)
    @NotBlank(message = "First name is required")
    private String firstName;

    @Column(name = "lastname", nullable = false)
    @NotBlank(message = "First name is required")
    private String lastName;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    private String password;

    @OneToMany(mappedBy = "appUser" , cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Task> tasks = new ArrayList<>();

    public AppUser(){}

    public AppUser(String firstName, String password, String email){
        this.firstName = firstName;
        this.password = password;
        this.email = email;
    }


}
