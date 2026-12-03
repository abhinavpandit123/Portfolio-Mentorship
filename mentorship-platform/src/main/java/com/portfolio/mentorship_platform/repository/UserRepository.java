//package com.portfolio.mentorship_platform.repository;
//
//import com.portfolio.mentorship_platform.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//public interface UserRepository extends JpaRepository<User, Long> {
//
//    boolean existsByEmail(String email);
//}
package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}