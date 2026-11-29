# Chapter Order

Put the chapters of the BetterQuesting quest book in your own order, for Minecraft 1.7.10 / GT New Horizons.

**Client-side only.** The order is saved on your PC and only changes what your own quest book shows. The server,
its quest files and other players are never touched, so it works on any server, and the server doesn't need the mod.

Works with the BetterQuesting in GTNH 2.9.0 to 2.9.2 (3.8.92-GTNH and 3.8.94-GTNH).

## Installing

Get the jar from the [Releases](../../releases) page and put it in your client's `mods` folder. Use the plain
`chapterorder-<version>.jar`; the `-dev` and `-sources` jars are for developers. It only needs BetterQuesting, which
GTNH already has.

## Use

- Open the quest book's chapter list, make sure its **Lock Tray** padlock (top right of the list) is **unlocked**,
  and **drag a chapter** up or down. A yellow line shows where it will go. Drag to the top or bottom edge of the
  list to scroll it.
- While the tray is locked, chapters can't be dragged, so the order is safe from stray drags.
- A plain click still opens the chapter. A drag only starts once the mouse moves a few pixels.
- Let go outside the list to cancel.
- `/chapterorder reset` goes back to the server's order on the server (or world) you're in.

Each server and single player world keeps its own order.

## How the order is kept

The order is saved in `config/chapterorder/`, one file per server (`mp_<address>.txt`) or single player world
(`sp_<save folder>.txt`). Each line is `<chapter id>: <name>`, the same layout as BetterQuesting's own
`QuestLinesOrder.txt`. Only the id counts, the name is just there to make the file readable. You can edit the file
by hand while the game is closed.

If the server adds a chapter later, it shows up right after the chapter it follows in the server's order. Chapters
the server removes are dropped. Chapters you can't see yet keep their place among the others.

## How it works

BetterQuesting's own data is never changed. A client mixin on the quest book screen (`GuiQuestLines`) swaps in your
order where its chapter list reads the order from BetterQuesting, and adds a panel on top of the list that handles the
drag. The quest line editor for operators still shows and edits the server's real order.

## Building

The GTNH buildscript needs JDK 25 to run Gradle (the mod itself targets Java 8):

```
./gradlew build
```

The jar version comes from the git tag.

## License

LGPL-3.0, see [LICENSE](LICENSE).
