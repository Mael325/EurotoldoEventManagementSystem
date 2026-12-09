package ec.edu.espe.eurotoldo.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import ec.edu.espe.eurotoldo.model.Category;
import java.util.ArrayList;

/**
 * Connects category operations with the Eurotoldo REST API.
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
public class CategoryApiClient extends ApiClient {

    private static final String CATEGORIES_URL
            = "http://localhost:3000/api/categories";

    private final Gson gson;

    public CategoryApiClient() {
        gson = GsonFactory.createGson();
    }

    public ArrayList<Category> getCategories() {
        ApiResponse response = sendRequest(
                "GET",
                CATEGORIES_URL,
                null
        );

        if (response == null || response.getStatusCode() != 200) {
            return null;
        }

        try {
            ArrayList<Category> categories = gson.fromJson(
                    response.getBody(),
                    new TypeToken<ArrayList<Category>>() {
                    }.getType()
            );
            return categories == null ? new ArrayList<>() : categories;
        } catch (JsonParseException exception) {
            return null;
        }
    }

    public boolean addCategory(Category category) {
        ApiResponse response = sendRequest(
                "POST",
                CATEGORIES_URL,
                gson.toJson(category)
        );
        return response != null && response.getStatusCode() == 201;
    }

    public boolean updateCategory(Category category) {
        ApiResponse response = sendRequest(
                "PUT",
                CATEGORIES_URL + "/" + category.getId(),
                gson.toJson(category)
        );
        return response != null && response.getStatusCode() == 200;
    }

    public boolean deleteCategory(int id) {
        ApiResponse response = sendRequest(
                "DELETE",
                CATEGORIES_URL + "/" + id,
                null
        );
        return response != null && response.getStatusCode() == 200;
    }
}
