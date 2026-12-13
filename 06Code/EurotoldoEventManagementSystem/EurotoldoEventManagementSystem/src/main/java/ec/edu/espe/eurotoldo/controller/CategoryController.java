package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.Category;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class CategoryController {

    private final CategoryApiClient apiClient = new CategoryApiClient();
    private final List<Category> categories = new ArrayList<>();

    public List<Category> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public void loadCategories() {
        List<Category> loaded = apiClient.getCategories();
        categories.clear();
        categories.addAll(loaded);
    }

    public Category getCategory(int id) {
        return remember(apiClient.getCategory(id));
    }

    public Category createCategory(String name, String description) {
        return remember(apiClient.createCategory(name, description));
    }

    public Category updateCategory(int id, String name, String description) {
        return remember(apiClient.updateCategory(id, name, description));
    }

    public void deleteCategory(int id) {
        apiClient.deleteCategory(id);
        categories.removeIf(category -> category.getId() == id);
    }

    public Category resolveEquipmentCategory(Category storedCategory) {
        if (storedCategory == null) {
            return null;
        }
        return categories.stream()
                .filter(category -> category.getId() == storedCategory.getId())
                .findFirst()
                .orElse(storedCategory);
    }

    private Category remember(Category saved) {
        categories.removeIf(category -> category.getId() == saved.getId());
        categories.add(saved);
        categories.sort(Comparator.comparingInt(Category::getId));
        return saved;
    }
}
