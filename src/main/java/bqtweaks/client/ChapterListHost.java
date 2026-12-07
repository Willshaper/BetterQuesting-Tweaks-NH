package bqtweaks.client;

/** Added to BetterQuesting's quest book screen by its mixin. */
public interface ChapterListHost {

    /** Reads the chapter order again and rebuilds the chapter list. */
    void bqtweaks$refreshChapters();

    /**
     * @return true while the chapter list's Lock Tray button is unlocked, the only time chapters can be dragged,
     *         hidden or shown again
     */
    boolean bqtweaks$canReorder();
}
