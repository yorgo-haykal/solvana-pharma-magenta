package magenta.solvanapharma.repository;


import magenta.solvanapharma.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> { }
