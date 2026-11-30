
package com.smartlostfound.model;

import java.time.LocalDateTime;

public class DashboardActivity {

    private String activity;
    private String item;
    private LocalDateTime time;

    public DashboardActivity() {
    }

    public DashboardActivity(
            String activity,
            String item,
            LocalDateTime time
    ) {
        this.activity = activity;
        this.item = item;
        this.time = time;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
