package com.campus.lostfound.service;

import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchingServiceTest {

    private final MatchingService matchingService = new MatchingService(null, null);

    private Item makeItem(int id, String type, String title, String category,
                          String description, String location, String date) {
        Item item = new Item();
        item.setId(id);
        item.setType(type);
        item.setTitle(title);
        item.setCategory(category);
        item.setDescription(description);
        item.setLocation(location);
        item.setItemDate(Date.valueOf(date));
        return item;
    }

    @Test
    void highScorePair_boatEarphonesExactLocationAndKeywords() {
        Item lost = makeItem(1, Item.TYPE_LOST,
                "Black boAt Airdopes 141 Earphones", "Electronics",
                "Black boAt Airdopes 141 wireless earbuds in matte black charging case with a small silver scratch near the USB-C port.",
                "Library", "2026-12-01");
        Item found = makeItem(8, Item.TYPE_FOUND,
                "Black boAt Wireless Earbuds Case", "Electronics",
                "Found black boAt Airdopes wireless earphones inside charging case near the 2nd floor reading table. Has a minor scratch near charging port.",
                "Library", "2026-12-01");

        MatchResult result = matchingService.scorePair(lost, found);

        assertEquals(30, result.getCategoryScore());
        assertEquals(25, result.getLocationScore());
        assertEquals(15, result.getDateScore());
        assertTrue(result.getTextScore() >= 15, "Expected strong text score, got " + result.getTextScore());
        assertTrue(result.getTotalScore() >= 85, "Expected total >= 85, got " + result.getTotalScore());
    }

    @Test
    void highScorePair_casioCalculatorSameZoneBlockAB() {
        Item lost = makeItem(2, Item.TYPE_LOST,
                "Blue Casio fx-991EX Scientific Calculator", "Electronics",
                "Blue Casio fx-991EX ClassWiz scientific calculator with protective slide cover and initials PN written inside the lid.",
                "Block A", "2026-12-02");
        Item found = makeItem(9, Item.TYPE_FOUND,
                "Blue Casio Scientific Calculator", "Electronics",
                "Blue Casio fx-991EX ClassWiz calculator found in room B-204 after afternoon lecture with slide cover.",
                "Block B", "2026-12-03");

        MatchResult result = matchingService.scorePair(lost, found);

        assertEquals(30, result.getCategoryScore());
        assertEquals(12, result.getLocationScore(), "Block A and Block B share the Academic zone");
        assertEquals(15, result.getDateScore());
        assertTrue(result.getTotalScore() >= 70, "Expected total >= 70, got " + result.getTotalScore());
    }

    @Test
    void highScorePair_hpLaptopChargerCanteen() {
        Item lost = makeItem(3, Item.TYPE_LOST,
                "HP 65W Black Laptop Charger", "Electronics",
                "Original black HP 65W laptop power adapter charger with blue-tip pin and velcro cable strap.",
                "Canteen", "2026-12-02");
        Item found = makeItem(10, Item.TYPE_FOUND,
                "HP Black Laptop Power Adapter", "Electronics",
                "Black HP 65W laptop charger with blue connector tip and velcro strap left near the coffee counter.",
                "Canteen", "2026-12-02");

        MatchResult result = matchingService.scorePair(lost, found);

        assertTrue(result.getTotalScore() >= 80, "Expected total >= 80, got " + result.getTotalScore());
    }

    @Test
    void nearMissPair_walletsDifferentColorZoneAndDateScoreBelowThreshold() {
        Item lost = makeItem(6, Item.TYPE_LOST,
                "Brown Leather Fossil Wallet", "Wallet",
                "Dark brown Fossil genuine leather bifold wallet containing metro smart card and student library pass.",
                "Hostel", "2026-12-04");
        Item found = makeItem(13, Item.TYPE_FOUND,
                "Black Canvas Zip Coin Wallet", "Wallet",
                "Small black canvas zipper pouch wallet with silver keyring found outside main entrance.",
                "Main Gate", "2026-11-10");

        MatchResult result = matchingService.scorePair(lost, found);

        assertEquals(30, result.getCategoryScore());
        assertEquals(0, result.getLocationScore());
        assertEquals(0, result.getDateScore());
        assertTrue(result.getTotalScore() < MatchingService.MATCH_THRESHOLD,
                "Near-miss pair should score < 40, got " + result.getTotalScore());
    }

    @Test
    void nearMissPair_booksDifferentTopicZoneAndDateScoreBelowThreshold() {
        Item lost = makeItem(7, Item.TYPE_LOST,
                "Introduction to Algorithms Textbook Cormen", "Books",
                "Hardcover Introduction to Algorithms 3rd edition textbook by Cormen with yellow sticky notes on chapter 15.",
                "Block A", "2026-12-04");
        Item found = makeItem(14, Item.TYPE_FOUND,
                "Green Spiral Engineering Drawing Notebook", "Books",
                "Green spiral bound A4 grid notebook with isometric sketches found in hostel common room.",
                "Hostel", "2026-11-12");

        MatchResult result = matchingService.scorePair(lost, found);

        assertTrue(result.getTotalScore() < MatchingService.MATCH_THRESHOLD,
                "Near-miss books pair should score < 40, got " + result.getTotalScore());
    }

    @Test
    void findMatchesForLostItem_filtersBelow40AndSortsDescending() {
        Item lost = makeItem(5, Item.TYPE_LOST,
                "Hero Cycle Key with Red Keychain", "Keys",
                "Single silver Hero bicycle lock key attached to a bright red rubber keychain with a small bell charm.",
                "Parking", "2026-12-03");

        Item exactFound = makeItem(12, Item.TYPE_FOUND,
                "Silver Hero Bicycle Key with Red Tag", "Keys",
                "Silver Hero cycle key on a red rubber keychain picked up near the west bicycle stand.",
                "Parking", "2026-12-03");

        Item weakSameCat = makeItem(99, Item.TYPE_FOUND,
                "Brass Hostel Room Key", "Keys",
                "Small brass locker key found near hostel stairs.",
                "Hostel", "2026-11-01");

        Item unrelated = makeItem(13, Item.TYPE_FOUND,
                "Black Canvas Zip Coin Wallet", "Wallet",
                "Small black canvas zipper pouch wallet.",
                "Main Gate", "2026-11-10");

        List<MatchResult> matches = matchingService.findMatchesForLostItem(
                lost, List.of(unrelated, weakSameCat, exactFound));

        assertEquals(1, matches.size());
        assertEquals(12, matches.get(0).getFoundItemId());
        assertTrue(matches.get(0).getTotalScore() >= 75);
    }
}
