package com.example.civic.repository;

import com.example.civic.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByDepartmentName(String departmentName);
    List<Post> findByLocation(String location);
}
