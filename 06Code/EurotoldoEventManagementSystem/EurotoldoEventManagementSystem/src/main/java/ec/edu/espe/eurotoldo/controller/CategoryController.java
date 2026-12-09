package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.Category;
import java.util.ArrayList;

/**
 * Coordinates category validation, persistence and the dashboard list.
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
public class CategoryController {

    private final ArrayList<Category> categories;
    private final CategoryApiClient apiClient;

    public CategoryController(ArrayList<Category> categories) {
        this.categories = categories;
        this.apiClient = new CategoryApiClient();
    }

    public boolean loadCategories() {
        ArrayList<Category> loaded = apiClient.getCategories();

        if (loaded == null) {
            return false;
        }

        for (Category category : loaded) {
            if (!isValid(category)) {
                return false;
            }
        }

        categories.clear();
        categories.addAll(loaded);
        return true;
    }

    public boolean addCategory(Category category) {
        if (!isValid(category)
                || findCategoryById(category.getId()) != null
                || findCategoryByName(category.getName()) != null) {
            return false;
        }

        if (!apiClient.addCategory(category)) {
            return false;
        }

        categories.add(category);
        return true;
    }

    public boolean updateCategory(Category replacement) {
        if (!isValid(replacement)) {
            return false;
        }

        Category current = findCategoryById(replacement.getId());
        Category sameName = findCategoryByName(replacement.getName());

        if (current == null
                || (sameName != null
                && sameName.getId() != replacement.getId())) {
            return false;
        }

        if (!apiClient.updateCategory(replacement)) {
            return false;
        }

        current.setName(replacement.getName());
        current.setDescription(replacement.getDescription());
        return true;
    }

    public boolean removeCategory(int id) {
        Category category = findCategoryById(id);

        if (category == null || !apiClient.deleteCategory(id)) {
            return false;
        }

        return categories.remove(category);
    }

    public Category findCategoryById(int id) {
        for (Category category : categories) {
            if (category.getId() == id) {
                return category;
            }
        }
        return null;
    }

    public Category findCategoryByName(String name) {
        if (name == null) {
            return null;
        }

        for (Category category : categories) {
            if (category.getName().equalsIgnoreCase(name.trim())) {
                return category;
            }
        }
        return null;
    }

    private boolean isValid(Category category) {
        return category != null
                && category.getId() > 0
                && category.getName() != null
                && category.getName().trim().length() >= 2
                && category.getDescription() != null
                && category.getDescription().trim().length() >= 3;
    }
}
