package com.example.finialprojectcode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.ArrayList;

// Run this class to test ClaimDao with the real TiDB database.
// It creates one temporary found item and one temporary claim,
// then removes only those two test records at the end.
public class ClaimDaoTest {

    private static int failed = 0;

    private static void check(String description, boolean condition) {
        System.out.println((condition ? "PASS  " : "FAIL  ") + description);
        if (!condition) {
            failed++;
        }
    }

    public static void main(String[] args) {
        ItemDao itemDao = new ItemDao();
        ClaimDao claimDao = new ClaimDao();

        int testItemId = 0;
        int testClaimId = 0;
        String testRegNo = "T" + (System.currentTimeMillis() % 1_000_000_000L);

        try {
            // Make sure the database and all three tables exist.
            DatabaseManager.initialize();

            // A claim must refer to an existing found item for this test.
            String[] questions = {
                    "What is its colour?",
                    "What mark is on it?",
                    "What is written inside?"
            };
            String[] correctAnswers = {"Black", "Star", "Ali"};

            FoundItem found = new FoundItem(
                    "ZZ ClaimDao Test Item", "Other", "Temporary DAO test item",
                    "ZZ Test Location", LocalDate.now(), "TEST-FINDER",
                    "Security Office", questions, correctAnswers
            );
            testItemId = itemDao.insert(found);
            check("temporary found item inserted", testItemId > 0);

            // 1. INSERT: save a claim containing all three answers.
            String[] givenAnswers = {" black ", "Wrong", "ALI"};
            Claim claim = new Claim(
                    testItemId, testRegNo, givenAnswers,
                    Claim.STATUS_PENDING, LocalDate.now()
            );
            testClaimId = claimDao.insert(claim);
            check("insert returns generated claim ID", testClaimId > 0
                    && claim.getId() == testClaimId);

            // 2. SELECT by ID: also checks the JOIN that gets item_name.
            Claim readClaim = claimDao.findById(testClaimId);
            check("findById reads the correct claim", readClaim != null
                    && readClaim.getId() == testClaimId
                    && readClaim.getItemId() == testItemId
                    && readClaim.getClaimerRegNo().equals(testRegNo)
                    && readClaim.getStatus().equals(Claim.STATUS_PENDING)
                    && readClaim.getClaimDate().equals(LocalDate.now()));

            check("all three answers are saved and read correctly",
                    readClaim != null
                            && readClaim.getAnswersGiven()[0].equals(" black ")
                            && readClaim.getAnswersGiven()[1].equals("Wrong")
                            && readClaim.getAnswersGiven()[2].equals("ALI"));

            check("item name is loaded through the JOIN", readClaim != null
                    && readClaim.getItemName().equals("ZZ ClaimDao Test Item"));

            // 3. SELECT lists.
            ArrayList<Claim> pending = claimDao.findPending();
            check("findPending includes the new pending claim",
                    containsClaim(pending, testClaimId));

            ArrayList<Claim> byClaimer = claimDao.findByClaimer(testRegNo);
            check("findByClaimer returns this student's claim",
                    containsClaim(byClaimer, testClaimId));

            ArrayList<Claim> all = claimDao.findAll();
            check("findAll includes the new claim", containsClaim(all, testClaimId));

            check("findById returns null for an unknown ID",
                    claimDao.findById(-999999) == null);

            // 4. UPDATE: change the claim status and read it again.
            claimDao.updateStatus(testClaimId, Claim.STATUS_REJECTED);
            Claim updated = claimDao.findById(testClaimId);
            check("updateStatus changes the claim status",
                    updated != null && updated.getStatus().equals(Claim.STATUS_REJECTED));

        } catch (Exception e) {
            System.out.println("TEST ERROR: " + e.getMessage());
            failed++;
        } finally {
            // Delete only the temporary claim created by this test.
            if (testClaimId > 0) {
                try (Connection con = DatabaseManager.getConnection();
                     PreparedStatement ps = con.prepareStatement(
                             "DELETE FROM claims WHERE id = ?")) {
                    ps.setInt(1, testClaimId);
                    ps.executeUpdate();
                } catch (Exception e) {
                    System.out.println("Claim cleanup failed: " + e.getMessage());
                    failed++;
                }
            }

            // Delete only the temporary item created by this test.
            if (testItemId > 0) {
                try {
                    itemDao.delete(testItemId);
                    check("temporary test item cleaned up",
                            itemDao.findById(testItemId) == null);
                } catch (Exception e) {
                    System.out.println("Item cleanup failed: " + e.getMessage());
                    failed++;
                }
            }
        }

        System.out.println(failed == 0
                ? "ALL CLAIM DAO TESTS PASSED"
                : failed + " CLAIM DAO TEST(S) FAILED");
    }

    private static boolean containsClaim(ArrayList<Claim> claims, int id) {
        for (Claim claim : claims) {
            if (claim.getId() == id) {
                return true;
            }
        }
        return false;
    }
}
