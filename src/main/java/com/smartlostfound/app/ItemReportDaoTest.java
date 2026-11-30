
package com.smartlostfound.app;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ItemStatus;

public class ItemReportDaoTest {

    public static void main(String[] args) {

        try {

            ItemReportDAO reportDAO = new ItemReportDAO();

            // Get an existing user
            UserDAOTestHelper userHelper = new UserDAOTestHelper();

            User user = userHelper.getTestUser();

            // Category ID 1 = Electronics
            Category category = new Category(
                    1,
                    "Electronics",
                    "Electronic devices"
            );

            // Create a test lost report
            ItemReport report = new LostReport(
                    0,
                    user,
                    "Test iPhone",
                    "Black iPhone with a cracked screen",
                    category,
                    "Black",
                    "Apple",
                    LocalDate.now(),
                    "University Library",
                    "Cracked screen on the upper corner",
                    null,
                    ItemStatus.OPEN,
                    LocalDateTime.now()
            );

            // Insert
            int id = reportDAO.insert(report);

            System.out.println("Report inserted! ID: " + id);

            // Retrieve
            var result = reportDAO.findById(id);

            if (result.isPresent()) {

                ItemReport retrieved = result.get();

                System.out.println("Title: " + retrieved.getTitle());

                System.out.println(
                        "Type: " + retrieved.getReportType()
                );

                System.out.println(
                        "Reporter: " +
                        retrieved.getReporter().getFullName()
                );

                System.out.println(
                        "Category: " +
                        retrieved.getCategory().getName()
                );
            }

            // Find all lost reports
            System.out.println(
                    "Lost reports: " +
                    reportDAO.findByType(
                            com.smartlostfound.model.enums.ReportType.LOST
                    ).size()
            );

            // Delete test report
            reportDAO.delete(id);

            System.out.println("Test report deleted.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
