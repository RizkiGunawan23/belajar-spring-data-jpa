package rizkigunawan.springdata.jpa.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.support.TransactionOperations;

import rizkigunawan.springdata.jpa.entity.Category;
import rizkigunawan.springdata.jpa.entity.Product;
import rizkigunawan.springdata.jpa.model.ProductPrice;
import rizkigunawan.springdata.jpa.model.SimpleProduct;

@SpringBootTest
public class ProductRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionOperations transactionOperations;

    @Test
    void createProduct() {
        Category category = categoryRepository.findById(1L).orElse(null);
        assertNotNull(category);

        {
            Product product = Product.builder()
                    .name("Product Gadget Murah 1")
                    .price(4_750_000L)
                    .category(category)
                    .build();
                
            Product savedProduct = productRepository.save(product);
            assertNotNull(savedProduct);
        }

        {
            Product product = Product.builder()
                    .name("Product Gadget Murah 2")
                    .price(4_525_000L)
                    .category(category)
                    .build();
            
            Product savedProduct = productRepository.save(product);
            assertNotNull(savedProduct);
        }
    }

    @Test
    void findProductsByCategoryName() {
        List<Product> products = productRepository
                .findAllByCategory_Name("GADGET MURAH");

        assertNotNull(products);
        assertEquals(2, products.size());
        assertEquals("Product Gadget Murah 1", products.get(0).getName());
        assertEquals("Product Gadget Murah 2", products.get(1).getName());
    }
    
    @Test
    void findProductsByCategoryNameSort() {
        Sort sort = Sort.by(Sort.Order.desc("id"));

        List<Product> products = productRepository
                .findAllByCategory_Name("GADGET MURAH", sort);

        assertNotNull(products);
        assertEquals(2, products.size());
        assertEquals("Product Gadget Murah 2", products.get(0).getName());
        assertEquals("Product Gadget Murah 1", products.get(1).getName());
    }

    @Test
    void testFindProductsByCategoryNameWithPagable() {
        Pageable pageable = PageRequest.of(0, 1, Sort.by(Sort.Order.desc("id")));
        Page<Product> products = productRepository
                .findAllByCategory_Name("GADGET MURAH", pageable);

        assertEquals(1, products.getContent().size());
        assertEquals(0, products.getNumber());
        assertEquals(2, products.getTotalElements());
        assertEquals(2, products.getTotalPages());
        assertEquals("Product Gadget Murah 2", products.getContent().get(0).getName());
        
        pageable = PageRequest.of(1, 1, Sort.by(Sort.Order.desc("id")));
        products = productRepository.findAllByCategory_Name("GADGET MURAH", pageable);
        
        assertEquals(1, products.getContent().size());
        assertEquals(1, products.getNumber());
        assertEquals(2, products.getTotalElements());
        assertEquals(2, products.getTotalPages());
        assertEquals("Product Gadget Murah 1", products.getContent().get(0).getName());
    }

    @Test
    void testCount() {
        Long count = productRepository.count();
        assertEquals(2L, count);

        count = productRepository.countByCategory_Name("GADGET MURAH");
        assertEquals(2L, count);

        count = productRepository.countByCategory_Name("NOT EXIST");
        assertEquals(0L, count);
    }

    @Test
    void testExists() {
        boolean isExists = productRepository.existsByName("Product Gadget Murah 1");
        assertTrue(isExists);

        isExists = productRepository.existsByName("NOT EXIST");
        assertFalse(isExists);
    }

    @Test
    void testDeleteOld() {
        // Operasi delete dari jpa repository harus dibungkus oleh transaction.
        // Jika tidak dibungkus, maka spring akan menolak dan akan terjadi error.
        transactionOperations.executeWithoutResult((transactionStatus) -> {
            Category category = categoryRepository.findById(1L).orElse(null);
            assertNotNull(category);

            Product product = Product.builder()
                    .name("Redmi Note 12 Pro 5G")
                    .price(5_500_000L)
                    .category(category)
                    .build();

            productRepository.save(product);

            int productsDeleted = productRepository.deleteByName("Redmi Note 12 Pro 5G");
            assertEquals(1, productsDeleted);

            productsDeleted = productRepository.deleteByName("Redmi Note 12 Pro 5G");
            assertEquals(0, productsDeleted);
        });
    }

    @Test
    void testDeleteNew() {
        Category category = categoryRepository.findById(1L).orElse(null);
        assertNotNull(category);

        Product product = Product.builder()
                .name("Redmi Note 12 Pro 5G")
                .price(5_500_000L)
                .category(category)
                .build();

        productRepository.save(product);

        int productsDeleted = productRepository.deleteByName("Redmi Note 12 Pro 5G");
        assertEquals(1, productsDeleted);

        productsDeleted = productRepository.deleteByName("Redmi Note 12 Pro 5G");
        assertEquals(0, productsDeleted);
    }

    @Test
    void searchProductsUsingName() {
        List<Product> products = productRepository
                .searchProductsUsingName("Product Gadget Murah 1");

        assertNotNull(products);
        assertEquals(1, products.size());
        assertEquals("Product Gadget Murah 1", products.get(0).getName());
    }

    @Test
    void searchProductsUsingNameWithPagable() {
        // Named query tidak bisa ditambahkan Sort.
        // Kalaupun dipaksa, nanti spring akan menghiraukannya.
        // Oleh karena itu, jika ingin ada sort, maka tambahkan langsung di query
        // pada bagian named query-nya secara langsung.
        Pageable pageable = PageRequest.of(0, 1);

        List<Product> products = productRepository
                .searchProductsUsingName("Product Gadget Murah 1", pageable);

        assertNotNull(products);
        assertEquals(1, products.size());
        assertEquals("Product Gadget Murah 1", products.get(0).getName());
    }
    
    @Test
    void searchProductsUsingNameOnProductNameOrCategoryName() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Order.desc("id")));

        Page<Product> products = productRepository
               .searchProductsUsingNameOnProductNameOrCategoryName("%Gadget%", pageable);
        
        assertNotNull(products);
        assertEquals(2, products.getContent().size());
        assertEquals("Product Gadget Murah 2", products.getContent().get(0).getName());
        assertEquals("Product Gadget Murah 1", products.getContent().get(1).getName());
        assertEquals(0, products.getNumber());
        assertEquals(2, products.getNumberOfElements());
        assertEquals(1, products.getTotalPages());
        
        products = productRepository
                .searchProductsUsingNameOnProductNameOrCategoryName("%GADGET%", pageable);
        assertNotNull(products);
        assertEquals(2, products.getContent().size());
        assertEquals("Product Gadget Murah 2", products.getContent().get(0).getName());
        assertEquals("Product Gadget Murah 1", products.getContent().get(1).getName());
        assertEquals(0, products.getNumber());
        assertEquals(2, products.getNumberOfElements());
        assertEquals(1, products.getTotalPages());
    }

    @Test
    void modifying() {
        transactionOperations.executeWithoutResult((transactionStatus) -> {
            int deletedProducts = productRepository
                    .deleteProductsUsingName("Product Gadget Murah 3");
            assertEquals(1, deletedProducts);

            int updatedProduct = productRepository.updateProductPriceToZeroById(6L);
            assertEquals(1, updatedProduct);
        });
    }

    @Test
    void stream() {
        // return type Stream<> wajib di-wrap dengan transaction.
        // Hal ini bisa dicapai dengan annotation @Transaction
        // atau seperti di bawah ini.
        transactionOperations.executeWithoutResult((transactionStatus) -> {
            Category category = categoryRepository
                    .findById(1L)
                    .orElse(null);
            assertNotNull(category);

            Stream<Product> productsStream = productRepository.streamAllByCategory(category);
            productsStream.forEach((product) -> {
                System.out.println(product.getId() + " : " + product.getName());
            });
        });
    }

    @Test
    void lock1() {
        transactionOperations.executeWithoutResult((transactionStatus) -> {
            try {
                Product product = productRepository.findFirstByIdEquals(6L).orElse(null);
                assertNotNull(product);

                product.setPrice(5_000_000L);
                
                Thread.sleep(Duration.ofSeconds(10L));
                
                productRepository.save(product);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void lock2() {
        transactionOperations.executeWithoutResult((transactionStatus) -> {
            Product product = productRepository.findFirstByIdEquals(6L).orElse(null);
            assertNotNull(product);

            product.setPrice(10_000_000L);

            productRepository.save(product);
        });
    }

    @Test
    void specification() {
        Specification<Product> specification = (root, criteriaQuery, criteriaBuilder) -> {
            return criteriaQuery.where(
                criteriaBuilder.or(
                    criteriaBuilder.equal(root.get("name"), "Product Gadget Murah 1"),
                    criteriaBuilder.equal(root.get("name"), "Product Gadget Murah 2")
                )
            ).getRestriction();
        };

        List<Product> products = productRepository.findAll(specification);
        assertEquals(2, products.size());
    }

    // Ini implementasi dari dynamic projection.
    @Test
    void projection() {
        List<SimpleProduct> simpleProducts = productRepository.findAllByNameLike("%Murah%", SimpleProduct.class);
        
        assertEquals(2, simpleProducts.size());
        assertNotNull(simpleProducts.get(0).id());
        assertNotNull(simpleProducts.get(1).id());
        assertNotNull(simpleProducts.get(0).name());
        assertNotNull(simpleProducts.get(1).name());

        List<ProductPrice> productPrices = productRepository.findAllByNameLike("%Murah%", ProductPrice.class);

        assertEquals(2, productPrices.size());
        assertNotNull(productPrices.get(0).id());
        assertNotNull(productPrices.get(1).id());
        assertNotNull(productPrices.get(0).price());
        assertNotNull(productPrices.get(1).price());
    }

}
