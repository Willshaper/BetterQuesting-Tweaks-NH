# BetterQuesting Tweaks

Small additions to the BetterQuesting quest book, for Minecraft 1.7.10 / GT New Horizons:

- **Chapter order:** drag the quest book's chapters into your own order.
- **Hide chapters:** hide the chapters you don't want in the chapter list, and show them again whenever you like.
- **Hide completed chapters:** a button that leaves chapters you've finished out of the chapter list.
- **Hide locked chapters in View Mode:** BetterQuesting's Hide Locked Quest Lines works while View Mode is on, so
  you see only the chapters you've reached, with every quest in them.
- **NEI in quest slots:** quest item slots that cycle through several items, like "any planks", skip the items NEI
  hides and show your NEI favorites. Both can be turned off in the mod's options.

**Client-side only.** Everything is saved on your PC and only changes what your own quest book shows. The server,
its quest files and other players are never touched, so it works on any server, and the server doesn't need the mod.

Made for GTNH 2.9.2 (BetterQuesting 3.8.94-GTNH). This mod used to be called Chapter Order.

## Installing

Get the jar from the [Releases](../../releases) page and put it in your client's `mods` folder. Use the plain
`bqtweaks-<version>.jar`; the `-dev` and `-sources` jars are for developers. It needs BetterQuesting and GTNHLib,
which GTNH already has. NEI is only needed for the NEI options.

Coming from Chapter Order: remove the `chapterorder` jar. Your saved chapter orders move to the new place by
themselves on the first start. While the old jar is still there, this mod leaves the chapter list alone.

## Chapter order

- Open the quest book's chapter list, make sure its **Lock Tray** padlock (top right of the list) is **unlocked**,
  and **drag a chapter** up or down. A yellow line shows where it will go. Drag to the top or bottom edge of the
  list to scroll it.
- While the tray is locked, chapters can't be dragged, so the order is safe from stray drags.
- A plain click still opens the chapter. A drag only starts once the mouse moves a few pixels.
- Let go outside the list to cancel.
- `/chapterorder reset` goes back to the server's order on the server (or world) you're in.

Each server and single player world keeps its own order. It is saved in `config/bqtweaks/chapterorder/`, one file
per server (`mp_<address>.txt`) or single player world (`sp_<save folder>.txt`). Each line is
`<chapter id>: <name>`, the same layout as BetterQuesting's own `QuestLinesOrder.txt`. Only the id counts, the name
is just there to make the file readable. You can edit the file by hand while the game is closed.

If the server adds a chapter later, it shows up right after the chapter it follows in the server's order. Chapters
the server removes are dropped. Chapters you can't see yet keep their place among the others.

## Hide chapters

- Unlock the chapter list's **Lock Tray** padlock. Every row gets an **eye** button at its right end. Click it to
  hide that chapter; the eye gets crossed out and the row is dimmed.
- Lock the tray again and the hidden chapters are gone from the list.
- To bring one back, unlock the tray: hidden chapters are listed again, dimmed. Click the crossed-out eye to show it.
- `/chapterorder unhide` shows every hidden chapter again on the server (or world) you're in.

So while the tray is unlocked you see every chapter and can drag them and hide or show them; while it's locked you
see only the ones you kept. If you keep the tray unlocked all the time, hidden chapters stay listed (dimmed): lock it
to tidy them away.

A hidden chapter still opens from everything else that leads to it: quest search, pins, links in quest descriptions,
and a quest's dependencies and dependants. Hiding the chapter you have open doesn't close it. Hidden chapters keep
their place in your chapter order, still count towards the quest book's **Total**, and stay hidden when they have a
reward to claim.

Each server and single player world keeps its own hidden chapters, in `config/bqtweaks/hiddenchapters/`, in the same
layout as the order files. Chapters the server adds later are shown.

## Hide completed chapters

The check mark button in the quest book's left column, right under BetterQuesting's **Hide Locked Quest Lines**
button, hides the chapters with a green check mark: every quest done and nothing left to claim. A chapter with a
reward still to claim keeps its row until you claim it. The button looks like BetterQuesting's own toggles in your
quest book theme, and is greyed out while completed chapters are hidden.

A hidden chapter still opens from everything else that leads to it: quest search, pins, links in quest descriptions,
and a quest's dependencies and dependants. The chapter you have open stays open when you hide it.

## Hide locked chapters in View Mode

BetterQuesting's **View Mode** shows every quest, including ones you haven't unlocked yet. That also makes every
chapter count as unlocked, so **Hide Locked Quest Lines** hides nothing while View Mode is on.

With both turned on, this mod has the chapter list hide the chapters you couldn't see without View Mode: the ones
where no quest is done, unlocked or next up. Inside the chapters you can see, View Mode still shows every quest
(apart from hidden ones and secret ones you haven't unlocked, as always). Search, NEI's quest tab, quest links and
the dependency menus keep following View Mode, so a quest in a hidden chapter can still be found and opened.

It only changes that combination: with View Mode or Hide Locked Quest Lines off, the quest book works as before.
It's on by default; the option is **Hide Locked Quest Lines in View Mode** in the mod's Config screen. The View Mode
button only shows when BetterQuesting's own config has "View mode button" turned on.

## NEI in quest slots

Both options are on by default. Turn them off in **Mods → BetterQuesting Tweaks → Config**, or in
`config/bqtweaks.cfg`:

- **Skip NEI Hidden Items:** quest item slots skip the items NEI hides (hidden items and enabled Hide presets), the
  same way NEI's recipe screen does. A slot never ends up empty.
- **Prefer NEI Favorites:** when a slot can take one of your NEI favorites, it shows only the favorites. NEI's
  **Toggle Favorite** key (Shift + F) works on quest slots, and the Shift + click list of valid items puts favorites
  first.

Quest editors always show every item, so editing a quest still shows what it really accepts. What a task accepts
never changes; only what the slot shows.

## How it works

BetterQuesting's own data is never changed. Client mixins on the quest book screen (`GuiQuestLines`) swap in your
chapter order where its chapter list reads the order, judge locked chapters without View Mode when asked to, leave
hidden and completed chapters out while the list is laid out, and add the drag panel, the eye buttons and the
button. The quest line editor for
operators still shows and edits the server's real order. The NEI options hook BetterQuesting's item slots and cycling
icons, and only load when NEI is installed.

## Building

The GTNH buildscript needs JDK 25 to run Gradle (the mod itself targets Java 8):

```
./gradlew build
```

The jar version comes from the git tag.

## License

LGPL-3.0, see [LICENSE](LICENSE).
