package hu.mik.pte.prog5.carmanager.controller;

import hu.mik.pte.prog5.carmanager.dto.CategoryDto;
import hu.mik.pte.prog5.carmanager.dto.CategoryRequest;
import hu.mik.pte.prog5.carmanager.model.Category;
import hu.mik.pte.prog5.carmanager.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories")
public class CategoryRestController {

    private final CategoryService categoryService;

    public CategoryRestController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryDto> findAll() {
        return categoryService.list().stream()
                .map(CategoryDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    public CategoryDto findById(@PathVariable Long id) {
        Category category = categoryService.findById(id);
        if (category == null) {
            throw new NoSuchElementException("Category not found: " + id);
        }
        return CategoryDto.from(category);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> create(@Valid @RequestBody CategoryRequest request) {
        Category created = categoryService.save(new Category(request.name(), request.dailyFee()));
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoryDto.from(created));
    }

    @PutMapping("/{id}")
    public CategoryDto update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        Category existing = categoryService.findById(id);
        if (existing == null) {
            throw new NoSuchElementException("Category not found: " + id);
        }
        existing.setCategoryName(request.name());
        existing.setDailyFee(request.dailyFee());
        return CategoryDto.from(categoryService.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Category existing = categoryService.findById(id);
        if (existing == null) {
            throw new NoSuchElementException("Category not found: " + id);
        }
        categoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
