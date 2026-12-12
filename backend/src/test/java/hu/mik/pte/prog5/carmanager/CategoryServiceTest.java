package hu.mik.pte.prog5.carmanager;

import hu.mik.pte.prog5.carmanager.model.Category;
import hu.mik.pte.prog5.carmanager.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Test
    void testListCategories() {
        List<Category> categories = categoryService.list();
        assertNotNull(categories);
        assertFalse(categories.isEmpty());
    }

    @Test
    void testCreateAndModifyCategoryPrice() {
        Category category = new Category("Teszt Kategória", new BigDecimal("15000.00"));
        Category saved = categoryService.save(category);
        assertNotNull(saved.getCategoryId());

        BigDecimal newFee = new BigDecimal("18500.00");
        categoryService.updateDailyFee(saved.getCategoryId(), newFee);

        Category updated = categoryService.findById(saved.getCategoryId());
        assertNotNull(updated);
        assertEquals(0, newFee.compareTo(updated.getDailyFee()));
    }
}
