package com.smartlostfound.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.dao.FavoriteReportDAO;
import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;

public class FavoriteReportService {

    private final FavoriteReportDAO favoriteDAO;
    private final ItemReportDAO reportDAO;

    public FavoriteReportService() {
        this.favoriteDAO = new FavoriteReportDAO();
        this.reportDAO = new ItemReportDAO();
    }

    // ADD FAVORITE

    public boolean addFavorite(
            int reportId,
            User currentUser) throws SQLException {

        validateUser(currentUser);
        validateReportId(reportId);

        if (reportDAO.findById(reportId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Report does not exist."
            );
        }

        return favoriteDAO.addFavorite(
                currentUser.getId(),
                reportId
        );
    }

    // REMOVE FAVORITE

    public boolean removeFavorite(
            int reportId,
            User currentUser) throws SQLException {

        validateUser(currentUser);
        validateReportId(reportId);

        return favoriteDAO.removeFavorite(
                currentUser.getId(),
                reportId
        );
    }

    // CHECK FAVORITE STATUS

    public boolean isFavorite(
            int reportId,
            User currentUser) throws SQLException {

        validateUser(currentUser);
        validateReportId(reportId);

        return favoriteDAO.isFavorite(
                currentUser.getId(),
                reportId
        );
    }

    // GET ALL FAVORITE REPORTS

    public List<ItemReport> getFavoriteReports(
            User currentUser) throws SQLException {

        validateUser(currentUser);

        List<Integer> reportIds =
                favoriteDAO.findFavoriteReportIds(
                        currentUser.getId()
                );

        List<ItemReport> reports = new ArrayList<>();

        for (int reportId : reportIds) {

            Optional<ItemReport> report =
                    reportDAO.findById(reportId);

            report.ifPresent(item -> {

                if (item.getReporter() != null) {
                    item.getReporter().setPasswordHash(null);
                }

                reports.add(item);
            });
        }

        return reports;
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

    private void validateReportId(int reportId) {

        if (reportId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid report ID."
            );
        }
    }
}