package com.ocms.app.data;

public class HistoryItem {
    public final String status, remarks;
    public final long time;

    public HistoryItem(String status, String remarks, long time) {
        this.status = status;
        this.remarks = remarks;
        this.time = time;
    }
}
