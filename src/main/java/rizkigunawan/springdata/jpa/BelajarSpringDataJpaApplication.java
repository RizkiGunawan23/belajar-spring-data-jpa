package rizkigunawan.springdata.jpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
// Annotation agar fitur JPA auditing berjalan, yaitu
// bagian yang mengatur created at dan updated at pada jpa entity.
@EnableJpaAuditing
public class BelajarSpringDataJpaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BelajarSpringDataJpaApplication.class, args);
	}

}
