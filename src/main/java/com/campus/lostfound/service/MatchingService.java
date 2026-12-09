package com.campus.lostfound.service;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.util.TextUtil;

import java.sql.Date;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Rule-based, explainable matching engine scoring LOST vs FOUND items on a 0-100 scale.
 * Breakdown: Category (30) + Location/Zone (25) + Text Similarity & Keywords (30) + Date Proximity (15).
 */
public class MatchingService {

    public static final int MATCH_THRESHOLD = 40;

    private static final Map<String, String> LOCATION_ZONES = new HashMap<>();
    private static final Set<String> COLOR_BRAND_KEYWORDS = Set.of(
            "black", "blue", "red", "silver", "brown", "green", "white", "navy",
            "grey", "gray", "yellow", "orange", "pink", "gold",
            "boat", "casio", "hp", "dell", "lenovo", "apple", "samsung", "sony",
            "hero", "fossil", "titan", "wildcraft", "milton", "puma", "nike",
            "cormen", "airdopes", "classwiz", "thermosteel"
    );

    static {
        // Academic Zone
        LOCATION_ZONES.put("Block A", "ACADEMIC");
        LOCATION_ZONES.put("Block B", "ACADEMIC");
        LOCATION_ZONES.put("Block C", "ACADEMIC");
        LOCATION_ZONES.put("Library", "ACADEMIC");
        LOCATION_ZONES.put("Lab Complex", "ACADEMIC");
        LOCATION_ZONES.put("Auditorium", "ACADEMIC");
        // Student Life Zone
        LOCATION_ZONES.put("Canteen", "STUDENT_LIFE");
        LOCATION_ZONES.put("Hostel", "STUDENT_LIFE");
        LOCATION_ZONES.put("Sports Ground", "STUDENT_LIFE");
        // Perimeter Zone
        LOCATION_ZONES.put("Main Gate", "PERIMETER");
        LOCATION_ZONES.put("Parking", "PERIMETER");
        LOCATION_ZONES.put("Admin Block", "PERIMETER");
    }

    private final ItemDAO itemDAO;
    private final HistoryDAO historyDAO;

    public MatchingService() {
        this.itemDAO = new ItemDAO();
        this.historyDAO = new HistoryDAO();
    }

    public MatchingService(ItemDAO itemDAO, HistoryDAO historyDAO) {
        this.itemDAO = itemDAO;
        this.historyDAO = historyDAO;
    }

    /**
     * Scores a single LOST item against a single FOUND item (0-100).
     */
    public MatchResult scorePair(Item lost, Item found) {
        int categoryScore = computeCategoryScore(lost.getCategory(), found.getCategory());
        int locationScore = computeLocationScore(lost.getLocation(), found.getLocation());

        List<String> matchedKeywords = new ArrayList<>();
        int textScore = computeTextScore(
                lost.getTitle() + " " + lost.getDescription(),
                found.getTitle() + " " + found.getDescription(),
                matchedKeywords
        );
        int dateScore = computeDateScore(lost.getItemDate(), found.getItemDate());

        int totalScore = Math.min(100, categoryScore + locationScore + textScore + dateScore);

        String locNote = locationScore == 25 ? "Exact" : (locationScore == 12 ? "Same Zone" : "Different Zone");
        String kwNote = matchedKeywords.isEmpty() ? "" : " (" + String.join(", ", matchedKeywords) + ")";
        String explanation = String.format(
                "Category: %d/30 | Location: %d/25 (%s) | Text: %d/30%s | Date: %d/15",
                categoryScore, locationScore, locNote, textScore, kwNote, dateScore
        );

        MatchResult result = new MatchResult();
        result.setLostItemId(lost.getId());
        result.setFoundItemId(found.getId());
        result.setLostItem(lost);
        result.setFoundItem(found);
        result.setCategoryScore(categoryScore);
        result.setLocationScore(locationScore);
        result.setTextScore(textScore);
        result.setDateScore(dateScore);
        result.setTotalScore(totalScore);
        result.setExplanation(explanation);
        return result;
    }

    /**
     * Returns all FOUND candidates scoring >= 40 for a given LOST item, sorted descending.
     */
    public List<MatchResult> findMatchesForLostItem(Item lostItem, List<Item> foundCandidates) {
        List<MatchResult> results = new ArrayList<>();
        for (Item found : foundCandidates) {
            if (!Item.TYPE_FOUND.equals(found.getType())) {
                continue;
            }
            MatchResult mr = scorePair(lostItem, found);
            if (mr.getTotalScore() >= MATCH_THRESHOLD) {
                results.add(mr);
            }
        }
        results.sort(Comparator.comparingInt(MatchResult::getTotalScore).reversed()
                .thenComparingInt(MatchResult::getTextScore).reversed());
        return results;
    }

    /**
     * Returns all LOST candidates scoring >= 40 for a given FOUND item, sorted descending.
     */
    public List<MatchResult> findMatchesForFoundItem(Item foundItem, List<Item> lostCandidates) {
        List<MatchResult> results = new ArrayList<>();
        for (Item lost : lostCandidates) {
            if (!Item.TYPE_LOST.equals(lost.getType())) {
                continue;
            }
            MatchResult mr = scorePair(lost, foundItem);
            if (mr.getTotalScore() >= MATCH_THRESHOLD) {
                results.add(mr);
            }
        }
        results.sort(Comparator.comparingInt(MatchResult::getTotalScore).reversed()
                .thenComparingInt(MatchResult::getTextScore).reversed());
        return results;
    }

    /**
     * Runs matching when a LOST report is submitted/updated and caches scores >= 40.
     */
    public List<MatchResult> matchAndCacheForLostItem(Item lostItem) throws SQLException {
        List<Item> foundCandidates = itemDAO.findMatchableFoundItems();
        List<MatchResult> matches = findMatchesForLostItem(lostItem, foundCandidates);
        for (MatchResult mr : matches) {
            historyDAO.upsertMatchCache(mr);
        }
        if (!matches.isEmpty() && Item.STATUS_OPEN.equals(lostItem.getStatus())) {
            itemDAO.updateStatus(lostItem.getId(), Item.STATUS_MATCHED);
            lostItem.setStatus(Item.STATUS_MATCHED);
        }
        return matches;
    }

    /**
     * Runs matching when a FOUND report is submitted/updated and caches scores >= 40.
     */
    public List<MatchResult> matchAndCacheForFoundItem(Item foundItem) throws SQLException {
        List<Item> lostCandidates = itemDAO.findMatchableLostItems();
        List<MatchResult> matches = findMatchesForFoundItem(foundItem, lostCandidates);
        for (MatchResult mr : matches) {
            historyDAO.upsertMatchCache(mr);
            if (Item.STATUS_OPEN.equals(mr.getLostItem().getStatus())) {
                itemDAO.updateStatus(mr.getLostItemId(), Item.STATUS_MATCHED);
            }
        }
        return matches;
    }

    int computeCategoryScore(String lostCategory, String foundCategory) {
        if (lostCategory != null && lostCategory.equalsIgnoreCase(foundCategory)) {
            return 30;
        }
        return 0;
    }

    int computeLocationScore(String lostLoc, String foundLoc) {
        if (lostLoc == null || foundLoc == null) {
            return 0;
        }
        if (lostLoc.equalsIgnoreCase(foundLoc)) {
            return 25;
        }
        String zoneA = LOCATION_ZONES.get(lostLoc);
        String zoneB = LOCATION_ZONES.get(foundLoc);
        if (zoneA != null && zoneA.equals(zoneB)) {
            return 12;
        }
        return 0;
    }

    int computeTextScore(String lostText, String foundText, List<String> matchedKeywordsOut) {
        Set<String> tokensA = new HashSet<>(TextUtil.tokenize(lostText));
        Set<String> tokensB = new HashSet<>(TextUtil.tokenize(foundText));
        if (tokensA.isEmpty() || tokensB.isEmpty()) {
            return 0;
        }

        Set<String> intersection = new HashSet<>(tokensA);
        intersection.retainAll(tokensB);

        Set<String> union = new HashSet<>(tokensA);
        union.addAll(tokensB);

        double jaccard = union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
        int jaccardPoints = (int) Math.round(24.0 * jaccard);

        int bonus = 0;
        for (String token : intersection) {
            if (COLOR_BRAND_KEYWORDS.contains(token)) {
                matchedKeywordsOut.add(token);
                bonus += 3;
            }
        }
        bonus = Math.min(6, bonus);
        if (matchedKeywordsOut.isEmpty()) {
            int count = 0;
            for (String token : intersection) {
                if (count++ >= 3) break;
                matchedKeywordsOut.add(token);
            }
        }

        return Math.min(30, jaccardPoints + bonus);
    }

    int computeDateScore(Date lostDate, Date foundDate) {
        if (lostDate == null || foundDate == null) {
            return 0;
        }
        long daysDiff = ChronoUnit.DAYS.between(lostDate.toLocalDate(), foundDate.toLocalDate());
        if (daysDiff >= 0 && daysDiff <= 7) {
            return 15;
        }
        if (daysDiff > 7 && daysDiff <= 14) {
            return 10;
        }
        if (daysDiff > 14 && daysDiff <= 30) {
            return 5;
        }
        // Small grace if found 1-2 days before reported lost date
        if (daysDiff >= -2 && daysDiff < 0) {
            return 8;
        }
        return 0;
    }
}
