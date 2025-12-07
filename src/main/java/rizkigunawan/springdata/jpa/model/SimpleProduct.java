package rizkigunawan.springdata.jpa.model;

// Ini terkait fitur projection di JPA.
// Bisa menyederhanakan field yang di-select dari database.
// Java >= 17 bisa menggunakan record untuk fitur ini agar lebih baik.
// public interface SimpleProduct {
    
//     Long getId();

//     String getName();

// }

public record SimpleProduct(

    Long id,

    String name

) {}
