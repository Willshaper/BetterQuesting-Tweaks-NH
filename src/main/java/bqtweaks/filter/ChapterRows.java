package bqtweaks.filter;

/**
 * The flags BetterQuesting keeps for each row of the quest book's chapter list ({@code GuiQuestLines}'s
 * {@code refreshChapterVisibility}), kept free of Minecraft classes so the rule can be tested on its own.
 */
public final class ChapterRows {

    /** A finished quest in the chapter still has a reward to claim; the row shows a yellow "!". */
    public static final int PENDING_CLAIM = 1;
    /** Every quest in the chapter is done (hidden, secret and non-counting quests count as done). */
    public static final int ALL_COMPLETE = 2;

    private ChapterRows() {}

    /**
     * @return true for the rows BetterQuesting draws with a green check mark: every quest done and nothing left to
     *         claim. These are the rows Hide Completed Quest Lines leaves out.
     */
    public static boolean showsCheckMark(int flags) {
        return (flags & ALL_COMPLETE) != 0 && (flags & PENDING_CLAIM) == 0;
    }

    /**
     * @param flags         the row's flags
     * @param hiddenByUser  the player hid the chapter
     * @param hideCompleted Hide Completed Quest Lines is on
     * @param arranging     the list's Lock Tray is unlocked, so hidden chapters are listed to be shown again
     * @return true for the rows the chapter list leaves out
     */
    public static boolean leftOut(int flags, boolean hiddenByUser, boolean hideCompleted, boolean arranging) {
        return (hideCompleted && showsCheckMark(flags)) || (hiddenByUser && !arranging);
    }
}
