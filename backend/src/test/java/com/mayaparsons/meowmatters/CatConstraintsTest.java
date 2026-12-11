package com.mayaparsons.meowmatters;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class CatConstraintsTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private void insertCat(long id, String name, int age, String status) {
        String sql = "INSERT INTO cats (id, name, age, breed, image, summary, alt, adoption_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, id, name, age, "Domestic Shorthair",
                "/images/test.jpeg", "Test summary", "Test alt text", status);
    }

    private int countCats() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cats", Integer.class);
    }

    @Test
    void rejectsNegativeAge() {
        assertThrows(DataIntegrityViolationException.class,
                () -> insertCat(100, "Biscuit", -1, "available"));
    }

    @Test
    void acceptsMinimumAge() {
        insertCat(100,"Biscuit", 0, "available");
        assertEquals(7, countCats());
    }

    @Test
    void acceptsMaximumAge() {
        insertCat(100, "Biscuit", 30, "available");
        assertEquals(7, countCats());
    }

    @Test
    void rejectsAgeAboveMaximum() {
        assertThrows(DataIntegrityViolationException.class, () -> insertCat(100,"Biscuit", 31, "available"));
        assertEquals(6, countCats());
    }

    @Test
    void rejectsUnknownStatus() {
        assertThrows(DataIntegrityViolationException.class, () -> insertCat(100,"Biscuit", 30, "sold"));
        assertEquals(6, countCats());
    }

    @Test
    void rejectsDuplicateName() {
        assertThrows(DataIntegrityViolationException.class, () -> insertCat(100, "Lily", 30, "available"));
        assertEquals(6, countCats());
    }

    @Test
    void rejectsMissingName() {
        assertThrows(DataIntegrityViolationException.class, () -> insertCat(100,null, 30, "available"));
        assertEquals(6, countCats());
    }

    @Test
    void rejectsDuplicateId() {
        assertThrows(DataIntegrityViolationException.class, () -> insertCat(1,"Biscuit", 30, "available"));
        assertEquals(6, countCats());
    }
}
