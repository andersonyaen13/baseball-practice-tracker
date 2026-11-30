# Baseball Practice Tracker

A Java command-line app that saves baseball practice sessions and summarizes practice time.

## The Problem

Keeping practice notes in different places makes it difficult to review consistency. This tracker puts dates, skills, minutes, and notes together so a player can review a week of practice. It measures time spent practicing, not athletic ability or improvement in performance.

## How It Works

The app loads saved sessions, displays a menu, and lets you add or review records. Each record has a date, one practice type, positive whole minutes, and optional notes. Progress shows total sessions, total minutes, and minutes by type. The seven-day summary includes the chosen end date and the six preceding dates.

The added Schedule feature deletes a selected session after confirmation. New records and deletions are saved before the in-memory list changes. A malformed file stops startup with an error instead of silently overwriting it.

![Current system diagram](docs/current-system.svg)

[Original student-drawn MVP flowchart](docs/BaseballPracticeTracker.png) · [Editable original](docs/BaseballPracticeTracker.drawio.xml) · [Original proposal](docs/design-proposal.md)

## Tech Stack

- Java 17 or newer, standard library only; no external dependencies.
- Scanner and ArrayList for the console menu and records.
- LocalDate for date validation and inclusive date ranges.
- Java buffered UTF-8 file I/O and a temporary file for safe replacement.
- Git/GitHub for version history; IntelliJ IDEA or a terminal for development.
- Local storage: data/sessions.txt (ignored by Git).

## Setup and Run

1. Install a **JDK 17 or newer**. Verify both `java -version` and `javac -version`.
2. Clone this repository and enter it:

   ```sh
   git clone https://github.com/andersonyaen13/baseball-practice-tracker.git
   cd baseball-practice-tracker
   ```

3. Compile from the repository root (macOS, Linux, or Windows terminal):

   ```sh
   mkdir out
   javac -d out src/PracticeSession.java src/PracticeTracker.java src/SessionFile.java src/Main.java
   ```

   If out already exists, skip mkdir out.

4. Run:

   ```sh
   java -cp out Main
   ```

The first run starts empty. Adding a record creates the data folder and file. Exit with 0; changes are saved immediately, so there is no separate save command. Run from the repository root to use the same default file each time.

### Example Input and Output

Choose 1 and enter these values at the prompts:

```text
Date (YYYY-MM-DD): 2026-11-29
Type (hitting/pitching/fielding/conditioning): hitting
Minutes: 30
Notes (optional): Tee work
Session saved.
```

Choose 3 to see:

```text
Sessions: 1
Total minutes: 30
hitting: 30 min
pitching: 0 min
fielding: 0 min
conditioning: 0 min
```

Choose 2 to view numbered sessions, 4 for a seven-day summary, or 5 to delete a numbered session. Deletion requires yes; 0 or any other confirmation cancels. Listing and deletion use the same chronological order.

### Try Sample Data Without Changing Your Records

```sh
java -cp out Main examples/demo-sessions.txt
```

The example file is editable fictional sample data; the app saves changes to whichever path you pass. For a clean demonstration, make a copy first or use a new path such as data/demo.txt. The default personal file is not uploaded to GitHub.

## Tests

After compiling the app:

```sh
javac -cp out -d out tests/TrackerTests.java
java -cp out TrackerTests
```

Expected output: `Passed 23 checks.` Tests use temporary files rather than your records. They cover validation, totals, ordering, both weekly boundaries, persistence, deleting the final record, malformed records, and failed writes. Interactive checks also exercised restart persistence, invalid menu input, and cancelled/confirmed deletion.

## Files

```text
src/Main.java              Menu, prompts, and save-before-update workflow
src/PracticeSession.java   Validated record and text representation
src/PracticeTracker.java   Ordered records, totals, and weekly filtering
src/SessionFile.java       Loading and safe file replacement
tests/TrackerTests.java    Dependency-free regression checks
examples/                 Fictional demonstration records
docs/                     Proposal, diagrams, and walkthrough preparation
data/                     Your local records (ignored by Git)
```

Storage format: date|type|minutes|notes, one record per line. Notes cannot contain | or line breaks. A missing file means a new tracker. An invalid record reports its line number and stops startup; repair or back up the file before restarting. Run only one instance per data file: simultaneous writers are not supported.

## Roadmap

- [x] Plan the MVP and draw the original flowchart.
- [x] Validate practice dates, types, minutes, and notes.
- [x] Add and list sessions.
- [x] Save and load sessions between runs.
- [x] Show totals and minutes by skill.
- [x] Add the inclusive seven-day summary.
- [x] Test invalid input, date boundaries, and storage errors.
- [x] **Schedule feature:** delete a session, developed on feature/delete-session and merged after testing.
- [ ] Edit an existing session.
- [ ] Set weekly practice goals.
- [ ] Add optional performance measures such as hits and at-bats.
- [x] Record and link the student video walkthrough.

## Demo

[Watch/download the student video walkthrough](https://github.com/andersonyaen13/baseball-practice-tracker/releases/tag/v1.0.0) (3 minutes 21 seconds). Open the release and select **CS_193_proj.mov** under Assets to download and watch the original recording.

[Direct video download](https://github.com/andersonyaen13/baseball-practice-tracker/releases/download/v1.0.0/CS_193_proj.mov). The full-quality recording is 161 MB and is hosted as a release asset to keep it out of the source history.

## Development and AI Assistance

The original planning and diagram commits are retained. The implementation and regression checks were added with substantial OpenAI Codex assistance on November 29, 2026, including code generation, testing, documentation, and the deletion feature branch. The new commits reflect work performed that day; they do not represent several weeks of implementation. The student recorded the linked video walkthrough. The student remains responsible for understanding and explaining the implementation. No final assignment submission was made by the assistant.
