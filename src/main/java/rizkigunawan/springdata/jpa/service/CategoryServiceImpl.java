package rizkigunawan.springdata.jpa.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import lombok.AllArgsConstructor;
import rizkigunawan.springdata.jpa.entity.Category;
import rizkigunawan.springdata.jpa.repository.CategoryRepository;

@Service
@AllArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    private final TransactionOperations transactionOperations;
    
    private void error() {
        throw new RuntimeException("Error Execution");
    }

    @Override
    public void createCategories() {
        transactionOperations.executeWithoutResult(transactionStatus -> {
            for (int i = 1; i <= 5; i++) {
                Category category = Category.builder()
                        .name("Category-" + i)
                        .build();
                
                categoryRepository.save(category);
            }

            error();
        });
    }
        
    @Transactional
    @Override
    public void create() {
        for (int i = 1; i <= 5; i++) {
            Category category = Category.builder()
                    .name("Category-" + i)
                    .build();
            
            categoryRepository.save(category);
        }

        error();
    }

    // Jangan pernah panggil method lain yang memiliki anotasi @Transactional
    // pada method yang berada di class yang sama.
    // Hal ini karena AOP dari @Transactional tidak akan bekerja 
    // ketika memanggil dari object-nya sendiri.
    // Akibatnya, fitur rollback tidak akan berjalan.
    @Override
    public void test() {
        create();
    }

}
