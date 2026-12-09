package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Periodically checks for FOUND items unclaimed for > 30 days and archives them as UNCLAIMED.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final int STALE_DAYS = 30;
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "stale-item-archiver");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::archiveStaleItems, 1, 1440, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    private void archiveStaleItems() {
        try {
            ItemDAO itemDAO = new ItemDAO();
            HistoryDAO historyDAO = new HistoryDAO();
            List<Integer> staleIds = itemDAO.findStaleAvailableFoundItemIds(STALE_DAYS);
            if (!staleIds.isEmpty()) {
                itemDAO.archiveStaleFoundItems(STALE_DAYS);
                for (Integer id : staleIds) {
                    historyDAO.logAction(id, null, null, "ITEM_MARKED_UNCLAIMED",
                            "Automatically archived as UNCLAIMED after " + STALE_DAYS + " days.");
                }
            }
        } catch (Exception e) {
            System.err.println("[AppStartupListener] Stale item check skipped: " + e.getMessage());
        }
    }
}
