package rizkigunawan.springdata.jpa.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;

import lombok.extern.slf4j.Slf4j;
import rizkigunawan.springdata.jpa.entity.Category;

@SpringBootTest
@Slf4j
public class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void testInsert() {
        Category category = Category.builder()
                .name("GADGET")
                .build();
        
        Category savedCategory = categoryRepository.save(category);
        assertNotNull(savedCategory);
    }

    @Test
    void testUpdate() {
        Category category = categoryRepository.findById(1L).orElse(null);
        assertNotNull(category);

        category.setName("GADGET MURAH");
        Category updatedCategory = categoryRepository.save(category);

        assertNotNull(updatedCategory);
        assertEquals("GADGET MURAH", updatedCategory.getName());
    }

    @Test
    void queryMethod() {
        Category category = categoryRepository
                .findFirstByNameEquals("GADGET MURAH")
                .orElse(null);
 
        assertNotNull(category);
        assertEquals("GADGET MURAH", category.getName());

        List<Category> categories = categoryRepository.findAllByNameLike("%Category-%");
        categories.forEach((categoryItem) -> {
            log.debug("Category name: {}", categoryItem.getName());
        });
        assertFalse(categories.isEmpty());
    }

    @Test
    void audit() {
        Category category = Category.builder()
                .name("Sample Audit")
                .build();
        
        Category savedCategory = categoryRepository.save(category);

        assertNotNull(savedCategory);
        assertNotNull(savedCategory.getId());
        assertEquals("Sample Audit", savedCategory.getName());
        assertNotNull(savedCategory.getCreatedAt());
        assertNotNull(savedCategory.getUpdatedAt());
    }

    @Test
    void example1() {
        Category category = Category.builder()
                .name("GADGET MURAH")
                .build();
        
        Example<Category> categoryExample = Example.of(category);

        List<Category> categories = categoryRepository.findAll(categoryExample);
        assertEquals(1, categories.size());
    }

    @Test
    void example2() {
        Category category = Category.builder()
                .id(1L)
                .name("GADGET MURAH")
                .build();
        
        Example<Category> categoryExample = Example.of(category);

        List<Category> categories = categoryRepository.findAll(categoryExample);
        assertEquals(1, categories.size());
    }

    @Test
    void exampleMatcher() {
        Category category = Category.builder()
                .name("gaDget MuRah")
                .build();
            
        ExampleMatcher exampleMatcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                // bisa sebutkan property mana saja yang akan ignore case.
                // .withIgnoreCase("name", "description", "....");
                .withIgnoreCase();
        
        Example<Category> categoryExample = Example.of(category, exampleMatcher);

        List<Category> categories = categoryRepository.findAll(categoryExample);

        assertEquals(1, categories.size());
    }

}
