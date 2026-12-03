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
    void unfinishedChaptersKeepTheirRows() {
        assertFalse(ChapterRows.showsCheckMark(0));
        assertFalse(ChapterRows.showsCheckMark(ChapterRows.PENDING_CLAIM));
        assertFalse(ChapterRows.showsCheckMark(NOTHING_SHOWN));
    }
}
