package com.example.TaskManager.repository;

import com.example.TaskManager.models.AppUser;
import com.example.TaskManager.models.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository  extends JpaRepository<Task, Long> { ;
    List<Task> findByAppUser(AppUser appUser);

}
