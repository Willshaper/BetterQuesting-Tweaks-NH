package bqtweaks.filter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChapterRowsTest {

    /** BetterQuesting's flag for a chapter with no quest the player can see yet. */
    private static final int NOTHING_SHOWN = 4;

    @Test
    void completedChapterShowsTheCheckMark() {
        assertTrue(ChapterRows.showsCheckMark(ChapterRows.ALL_COMPLETE));
        assertTrue(ChapterRows.showsCheckMark(ChapterRows.ALL_COMPLETE | NOTHING_SHOWN));
    }

    @Test
    void completedChapterWithRewardsToClaimKeepsItsRow() {
        assertFalse(ChapterRows.showsCheckMark(ChapterRows.ALL_COMPLETE | ChapterRows.PENDING_CLAIM));
    }

    @Test
    void hiddenChaptersAreLeftOutOnlyWhileTheTrayIsLocked() {
        assertTrue(ChapterRows.leftOut(0, true, false, false));
        assertFalse(ChapterRows.leftOut(0, true, false, true));
        assertFalse(ChapterRows.leftOut(0, false, false, false));
    }

    @Test
    void hideCompletedStillAppliesWhileTheTrayIsUnlocked() {
        assertTrue(ChapterRows.leftOut(ChapterRows.ALL_COMPLETE, false, true, true));
        assertTrue(ChapterRows.leftOut(ChapterRows.ALL_COMPLETE, true, true, true));
        assertFalse(ChapterRows.leftOut(ChapterRows.ALL_COMPLETE, false, false, false));
    }

    @Test
    void unfinishedChaptersKeepTheirRows() {
        assertFalse(ChapterRows.showsCheckMark(0));
        assertFalse(ChapterRows.showsCheckMark(ChapterRows.PENDING_CLAIM));
        assertFalse(ChapterRows.showsCheckMark(NOTHING_SHOWN));
    }
}
