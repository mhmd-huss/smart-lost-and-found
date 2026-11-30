package com.smartlostfound.service;

import java.sql.SQLException;
import java.util.List;

import com.smartlostfound.dao.SavedSearchDAO;
import com.smartlostfound.model.SavedSearch;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

public class SavedSearchService {

    private final SavedSearchDAO savedSearchDAO;

    public SavedSearchService() {
        this.savedSearchDAO = new SavedSearchDAO();
    }

    // SAVE SEARCH

    public SavedSearch saveSearch(
            SavedSearch savedSearch,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        if (savedSearch == null) {
            throw new IllegalArgumentException(
                    "Saved search cannot be empty."
            );
        }

        if (savedSearch.getName() == null
                || savedSearch.getName().isBlank()
                || savedSearch.getName().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Search name is required and must not exceed 100 characters."
            );
        }

        if (savedSearch.getKeyword() != null
                && savedSearch.getKeyword().length() > 255) {

            throw new IllegalArgumentException(
                    "Search keyword must not exceed 255 characters."
            );
        }

        if (savedSearch.getCategoryId() != null
                && savedSearch.getCategoryId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid category."
            );
        }

        savedSearch.setUserId(currentUser.getId());
        savedSearch.setName(savedSearch.getName().trim());

        if (savedSearch.getKeyword() != null) {
            savedSearch.setKeyword(
                    savedSearch.getKeyword().trim()
            );
        }

        savedSearchDAO.insert(savedSearch);

        return savedSearch;
    }

    // GET USER SAVED SEARCHES

    public List<SavedSearch> getSavedSearches(
            User currentUser) throws SQLException {

        validateUser(currentUser);

        return savedSearchDAO.findByUserId(
                currentUser.getId()
        );
    }

    // DELETE SAVED SEARCH

    public boolean deleteSavedSearch(
            int searchId,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        if (searchId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid saved search ID."
            );
        }

        return savedSearchDAO.delete(
                searchId,
                currentUser.getId()
        );
    }

    // VALIDATION

    private void validateUser(User user) {

        if (user == null
                || user.getId() <= 0
                || !user.isActive()) {

            throw new SecurityException(
                    "A valid authenticated user is required."
            );
        }
    }
}