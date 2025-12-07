package rizkigunawan.springdata.jpa.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.LockModeType;
import rizkigunawan.springdata.jpa.entity.Product;
// import rizkigunawan.springdata.jpa.model.ProductPrice;
// import rizkigunawan.springdata.jpa.model.SimpleProduct;
import rizkigunawan.springdata.jpa.entity.Category;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    // where categories.name = ?
    List<Product> findAllByCategory_Name(String name);
    
    // untuk sorting.
    List<Product> findAllByCategory_Name(String name, Sort sort);

    // untuk pagination, di dalamnya ada sorting juga.
    Page<Product> findAllByCategory_Name(String name, Pageable pageable);

    Long countByCategory_Name(String name);

    boolean existsByName(String name);

    @Transactional
    int deleteByName(String name);

    List<Product> searchProductsUsingName(@Param("name") String name);

    List<Product> searchProductsUsingName(@Param("name") String name, Pageable pageable);

    @Query(
        value = "SELECT p FROM Product p WHERE p.name like :name or p.category.name like :name",
        // countQuery dibutuhkan jika return type adalah Page<>, karena
        // dalam Page nanti akan ada method untuk menghitung jumlah data,
        // yang di mana jumlah data dihitung oleh spring melalui count.
        countQuery = "SELECT count(p) FROM Product p WHERE p.name like :name or p.category.name like :name"
    )
    Page<Product> searchProductsUsingNameOnProductNameOrCategoryName(@Param("name") String name, Pageable pageable);

    // @Modifying akan memberitahukan ke spring bahwa query pada @Query
    // merupakan query yang mengubah data.
    @Modifying
    @Query("DELETE FROM Product p WHERE p.name = :name")
    int deleteProductsUsingName(@Param("name") String name);

    @Modifying
    @Query("UPDATE Product p SET p.price = 0 WHERE p.id = :id")
    int updateProductPriceToZeroById(@Param("id") Long id);

    Stream<Product> streamAllByCategory(Category category);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Product> findFirstByIdEquals(Long id);

    // Jika memakai dynamic projection, maka tidak perlu membuat banyak method
    // untuk setiap record.
    // List<SimpleProduct> findAllByNameLike(String name);
    
    // List<ProductPrice> findAllByNameLike(String name);

    <T> List<T> findAllByNameLike(String name, Class<T> tClass);

}
