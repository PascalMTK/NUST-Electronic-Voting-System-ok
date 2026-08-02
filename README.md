# NUST Electronic Voting System

A JavaFX desktop app for running student elections at NUST (SRC, Class
Representative, or any other vote type an admin creates). Backed by MySQL
via XAMPP.

## Running it

1. Start MySQL (e.g. via XAMPP) and load the schema:
   ```
   mysql -u root < src/schema.sql
   ```
   This creates the `voting_system` database and its tables, and includes a
   commented-out `INSERT` you can uncomment to seed your first admin login
   (there is no admin sign-up screen by design).
2. Build and run `Implementation.App` with the JavaFX SDK on the module
   path (see `lib/javafx`) and `lib/mysql-connector-j-8.4.0.jar` on the
   classpath. The NetBeans project files (`build.xml`, `nbproject/`) do this
   automatically if opened in NetBeans.

## Code layout

```
src/Implementation/
├── App.java              Entry point — creates the Stage and shows HomeView
├── data/                  JDBC data-access layer (no JavaFX imports)
│   ├── DBConnection.java      Opens the MySQL connection
│   ├── PasswordUtil.java      SHA-256 password hashing
│   ├── PhotoStorage.java      Saves uploaded candidate photos to disk
│   ├── AdminDAO.java           admins table
│   ├── StudentDAO.java         students table + per-election vote status
│   ├── CandidateDAO.java       candidates table, scoped per election
│   ├── ElectionDAO.java        elections table (create / open / close)
│   ├── VoteDAO.java             votes table (transactional, one vote per
│   │                            student per election)
│   ├── Candidate.java          plain data holder
│   └── Election.java           plain data holder
├── ui/                    Shared JavaFX building blocks (no CSS — every
│   │                      style is applied via the Java/JavaFX API)
│   ├── Components.java         colour palette, buttons, cards, headers,
│   │                            styled inputs, the candidate photo card,
│   │                            background-photo wrapper, transparent
│   │                            scroll panes, etc. — the toolkit every
│   │                            view is built from
│   ├── Dialogs.java             themed replacement for Alert
│   └── Nav.java                  single-Scene navigation (Nav.show(root)
│                                  swaps the root node instead of opening
│                                  new windows)
└── views/                 One class per screen, grouped by who uses it
    ├── HomeView.java           shared landing page (links into all three
    │                            portals below)
    ├── admin/                  admin-only screens
    │   ├── AdminLoginView.java
    │   ├── AdminDashboardView.java
    │   ├── AdminElectionView.java        create/open/close elections
    │   ├── AdminCandidateApprovalView.java  approve/reject applications
    │   ├── CandidateManageView.java      remove candidates from the ballot
    │   ├── ResultsView.java              live vote tallies per election
    │   └── AdminElectionHistoryView.java  closed elections: candidates,
    │                                       total votes, turnout, winner
    ├── candidate/              candidate-only screens
    │   ├── CandidateLoginView.java
    │   ├── CandidateRegisterView.java    application form
    │   └── CandidateProfileView.java     edit profile after approval
    └── student/                student-only screens
        ├── StudentLoginView.java
        ├── StudentRegisterView.java
        ├── ElectionChooserView.java      picks/skips the election chooser
        │                                  depending on how many elections
        │                                  are active
        ├── VotingView.java                the ballot
        ├── VoteConfirmView.java           "are you sure" step
        └── VoteRecordedView.java          confirmation screen
```

`src/Prototype/` holds static assets: `nust_logo.png` (transparent, used in
the header) and `backgrounds/` (faded photo backgrounds, one per screen
category, applied via `Components.withBackground`).

## How a screen is built

Every view follows the same shape:

```java
public class SomeView {
    private final BorderPane root = new BorderPane();

    public SomeView() {
        root.setTop(Components.header("Title", "Subtitle"));
        root.setCenter(...);   // built with Components.* helpers
    }

    public Parent getRoot() {
        return Components.withBackground(root, "/Prototype/backgrounds/...png", 0.15);
    }
}
```

Navigation is a single `Nav.show(new SomeView().getRoot())` call, which
swaps the root of the app's one JavaFX `Scene` — there's only ever one
window.

## Multi-election model

Admins create named `elections` (e.g. "SRC Election", "Class
Representative") from `AdminElectionView`. Everything else is scoped to a
specific election: a candidate registers *for* one election
(`CandidateRegisterView`), a student's ballot and vote uniqueness are
checked *per election* (`VoteDAO`, `StudentDAO.hasVotedIn`), and results
(`ResultsView`) are filtered per election. `ElectionChooserView.enterVoting`
is the routing logic students hit right after logging in: straight to the
ballot if exactly one election is active, a chooser screen if several are,
or a friendly message if none are.

See `src/schema.sql` for the full table definitions this all relies on.
