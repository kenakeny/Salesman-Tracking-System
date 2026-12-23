# Salesman Tracking System

A Java Swing desktop app with an Apache Derby database. Admins manage salesmen, destinations, goals,
commissions and reports. Salesmen record sales and follow their commissions and goal.

Requires JDK 21 or newer. All libraries are in `lib/`.

## Screenshots

### Analytics & Leaderboard
![Analytics & Leaderboard](docs/screenshots/analytics-leaderboard.png)

### Goal Progress & Tiered Commission
![Total Sales & Goal Progress](docs/screenshots/total-sales-goal.png)

<details>
<summary>More screens (Destination Breakdown & Admin Dashboard)</summary>

![Destination Breakdown](docs/screenshots/analytics-destinations.png)
![Admin Dashboard](docs/screenshots/admin-dashboard.png)

</details>

## Structure

| Path | Contents |
| --- | --- |
| `src/GUIpackage/` | Swing frames with their NetBeans `.form` files |
| `src/Controller/` | `AdminInteraction` and `SalesmanInteraction`: login, and the calls the frames make |
| `src/salesmantrackingg22/` | Domain classes, JDBC access and `Main` |
| `test/SalesmanTrackingTest.java` | Self-contained test suite, no test framework needed |

## Features

- **Modernized Swing UI** (`UITheme`): pure Java Swing (JDK 21, zero extra dependencies) using Nimbus with a
  slate/navy + emerald palette, Segoe UI / SansSerif typography, rounded buttons with hover states, styled striped
  tables with right-aligned numeric columns, centered windows, and `DISPOSE_ON_CLOSE` on secondary frames.
  NetBeans `.form` layouts stay intact; `UITheme.styleFrame` runs after `initComponents()`.
- **Commission and goal progress** (`CommissionCalculator`, `GoalProgress`): a base rate on all sales, plus a
  bonus rate on all sales once the goal is met. Also gives the amount remaining and the completion percentage.
  The default is 5% + 2%; use `new CommissionCalculator(base, bonus)` for other rates. A goal of 0 means no goal.
  Salesmen see this under *Total Sales & Goal* (`TotalSalesFrame`) with a goal progress bar and tiered commission
  breakdown.
- **Analytics & Leaderboard screen** (`AnalyticsFrame`, `SalesAnalytics`): opened from the *Analytics & Leaderboard*
  button in `AdminDashboard`. Shows top KPI cards (Total Sales, Active Salesmen, Avg Goal Attainment %, Total
  Commission), a *Salesman Leaderboard* tab rankable by total sales, goal attainment, or average deal, a
  *Destination Breakdown* tab, and one-click *Export Sales CSV*, *Export Commissions CSV*, and *Refresh* actions
  backed by `JFileChooser` and `SalesAnalytics`.

- **Validation and schema setup** (`InputValidator`, `SchemaInitializer`): rejects negative or non-numeric
  amounts, goals and rates. Missing tables are created at startup and existing ones are left alone. If there is
  no admin, the app asks you to create one.

Each new sale gets a `PENDING` commission at the default base rate. The goal bonus depends on the running total,
so it appears in the goal and leaderboard figures, not in the individual commissions.

## Compile and run

Run these in PowerShell from the project root:

```powershell
$cp = "lib/derby.jar;lib/derbyclient.jar;lib/derbyshared.jar;lib/absolutelayout/AbsoluteLayout.jar"

javac -d out -cp $cp (Get-ChildItem src, test -Recurse -Filter *.java).FullName
```

Run with an embedded database, created in `salesdb/` on first use:

```powershell
java "-Dsalesman.db.url=jdbc:derby:salesdb;create=true" -cp "out;src;$cp" salesmantrackingg22.Main
```

`src` is on the classpath because the icons are loaded from there. Without `-Dsalesman.db.url`, the app connects
to a Derby network server at `jdbc:derby://localhost:1527/bue`, which must already be running.

## Test

```powershell
java -cp "out;$cp" SalesmanTrackingTest
```

The exit code is 0 if everything passes and 1 otherwise. The tests use an embedded database in a temp directory,
which is deleted afterwards. Use this command rather than NetBeans' *Test Project*, which expects JUnit.

## Known limitations

- Passwords are stored as plain text.
- The thresholds and percentages under *Update Commission Rules* are saved but not used in any calculation.
- Money is stored as `DOUBLE`, like in the original database; commissions are rounded to cents.

## License

Licensed under the [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE).
