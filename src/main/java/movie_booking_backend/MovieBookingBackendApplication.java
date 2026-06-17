package movie_booking_backend;

import movie_booking_backend.entity.User;
import movie_booking_backend.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class MovieBookingBackendApplication implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public static void main(String[] args) {
		SpringApplication.run(MovieBookingBackendApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// Check if admin exists
		if (userRepository.findByEmail("admin@movieapp.com").isEmpty()) {
			User admin = new User();
			admin.setEmail("admin@movieapp.com");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setName("System Administrator");
			admin.setPhoneNumber("9999999999");
			admin.setRole(User.Role.ADMIN);
			admin.setIsActive(true);
			userRepository.save(admin);
			System.out.println("Admin user created successfully!");
		} else {
			System.out.println("Admin user already exists");
		}
	}
}