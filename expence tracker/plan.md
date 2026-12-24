# Expense Tracker Web App — Build Plan

> **How this plan works:** We will build the Expense Tracker described in `spec.md` in **10 small, safe steps**. After each step, you can simply open `index.html` in your web browser, see what changed, and test it before moving to the next step.
>
> **Planned files (inside `expense-tracker/`):**
> - `index.html` — the page structure and controls
> - `style.css` — the look, layout, colors, and responsive sizing
> - `app.js` — all interactive behavior, calculations, saving, chart updates, and CSV export

---

## Step 1: Basic Page Structure & Empty Screen
- **What we'll build:** Create `index.html` with the full skeleton of the app: title, the Add Expense form (Date, Description, Category dropdown with the 6 fixed categories, Amount, and Add Expense button), the Month Filter control (including an **All Months** option), the Export CSV button, a Summary area (`$0.00` and `0 expenses`), a Bar Chart area, and an Expense List section with a friendly empty-state message.
- **Files changed:** `index.html`
- **How to test in the browser:** Open `index.html`. Confirm you can see the title, all form fields, all 6 categories in the dropdown (`Food`, `Transport`, `Bills`, `Shopping`, `Entertainment`, `Other`), the Month Filter, the Export CSV button, `$0.00` / `0 expenses`, the chart area placeholder, and the empty-list message.

---

## Step 2: Clean Styling & Responsive Layout
- **What we'll build:** Create `style.css` and connect it to `index.html` so every section looks clean, easy to read, and well-spaced—with clear button styles, good color contrast, tidy table/list columns, and a layout that adapts comfortably to smaller mobile screens.
- **Files changed:** `style.css`, `index.html` (to link the stylesheet)
- **How to test in the browser:** Open `index.html`. Check that text is easy to read, buttons stand out clearly, and sections are neatly aligned. Make the browser window narrow (like a phone screen) and verify nothing overlaps or gets cut off. *(Checks Rule 20)*

---

## Step 3: Default Dates & Adding a Valid Expense
- **What we'll build:** Create `app.js` and connect it to `index.html`. When the page opens, default the Date field to today and the Month Filter to the current calendar month. Make the **Add Expense** button add a valid expense to the list formatted in USD with two decimal places (for example, `$12.50`, `$20.00`, `$7.50`), then clear Description and Amount so you're ready to type the next one.
- **Files changed:** `app.js`, `index.html` (to link the script)
- **How to test in the browser:** Open `index.html`. Confirm Date shows today and Month Filter shows the current month. Add `Lunch` (`Food`, `12.50`), plus two more expenses with amounts `20` and `7.5`. Verify they appear as `$12.50`, `$20.00`, and `$7.50`, and that Description and Amount clear after each add. *(Checks TC-01 core & TC-06)*

---

## Step 4: Input Validation & Friendly Messages
- **What we'll build:** Add clear validation checks before adding an expense: all fields required, trim extra leading/trailing spaces on Description, reject spaces-only descriptions, enforce the 100-character Description limit, require a valid positive number greater than `0` (with up to 2 decimal places), and require a valid date. Show friendly error and success messages, and keep what the user typed when validation fails.
- **Files changed:** `app.js`, `style.css` (styling for message area)
- **How to test in the browser:** Open `index.html`. Try submitting with empty fields, spaces-only description, `  Coffee  ` (should save cleanly as `Coffee`), amounts `0`, `-5`, and `abc`, a description over 100 characters, and an amount with more than 2 decimal places. Confirm invalid entries are blocked with clear messages and your valid typed text stays in the form. *(Checks TC-02, TC-03, TC-04, TC-05, TC-07)*

---

## Step 5: Sorting & Live Summary Totals
- **What we'll build:** Sort the displayed expense list from newest date to oldest date, putting the most recently added expense at the top when two share the same date. Automatically update the Summary Area with the exact count (`1 expense` vs. `2 expenses`) and exact total spent in USD to two decimal places.
- **Files changed:** `app.js`
- **How to test in the browser:** Open `index.html`. Add Expense A dated `2026-12-01`, Expense B dated `2026-12-15`, and Expense C dated `2026-12-15` (after B). Verify the list shows **C, B, A** from top to bottom, the count says `3 expenses`, and the total matches their exact sum. *(Checks TC-17 & summary totals)*

---

## Step 6: Delete Expense with Confirmation
- **What we'll build:** Add a working **Delete** button on every expense row. Clicking it asks the user to confirm before removing the item. Canceling leaves everything untouched; confirming removes only that expense, updates the count and total right away, and shows brief feedback.
- **Files changed:** `app.js`
- **How to test in the browser:** Open `index.html` and add two expenses (`$10.00` and `$25.00`). Click **Delete** on the `$10.00` row and choose **Cancel**—verify both remain and total is `$35.00`. Click **Delete** again and confirm—verify only `$25.00` remains and summary updates to `1 expense` and `$25.00`. *(Checks TC-08)*

---

## Step 7: Save & Restore Data in the Browser
- **What we'll build:** Automatically save expenses inside browser storage whenever an expense is added or deleted, and load them automatically when the page opens. If there is no saved data yet—or if saved data cannot be read—start cleanly with an empty list.
- **Files changed:** `app.js`
- **How to test in the browser:** Open `index.html`, add 2 expenses (e.g., `$15.00` Food, `$40.00` Bills), and delete an earlier expense. Refresh the page (and also close and reopen the tab). Verify the exact remaining expenses, order, and `$55.00` total come back, and the deleted expense stays gone. *(Checks TC-09 & Rule 16)*

---

## Step 8: Month Filter (Including "All Months")
- **What we'll build:** Connect the Month Filter so the expense list and summary show only expenses matching the chosen year and month (keeping same months in different years separate), plus an **All Months** view. Display the empty-state message when a month has no expenses, and notify the user if they add an expense belonging to a different month than the one currently selected.
- **Files changed:** `app.js`
- **How to test in the browser:** Open `index.html`. Add expenses in `Dec 2025`, `Nov 2026`, and `Dec 2026`. Switch between each month and **All Months** to confirm each shows only matching expenses (`Dec 2025` is separate from `Dec 2026`). Select `Jan 2026` to confirm the empty message, `0 expenses`, and `$0.00`. While viewing `Dec 2026`, add an `Oct 2026` expense and verify you get a notice and can find it by switching to `Oct 2026`. *(Checks TC-10, TC-11, TC-12)*

---

## Step 9: Category Bar Chart
- **What we'll build:** Build the vertical bar chart using plain HTML, CSS, and JavaScript—one bar per category (all 6 categories) totaling only the currently filtered month (or all months). Scale the tallest bar to the chart's full height and all others proportionally. Display `$0.00` with zero height for unused categories, show a clear empty-state message when spending is `$0.00`, and update immediately on add, delete, or filter change.
- **Files changed:** `index.html`, `style.css`, `app.js`
- **How to test in the browser:** Open `index.html`. In `Dec 2026`, add two `Food` expenses (`$60.00` and `$40.00`) and one `Transport` expense (`$25.00`). Confirm `Food` is full height at `$100.00`, `Transport` is one-quarter that height at `$25.00`, and other categories show `$0.00`. Delete `$60.00` and verify `Food` drops to `$40.00` while `Transport` rescales to just over half its height. Switch to an empty month to verify zero-height bars and the empty-chart message. *(Checks TC-12 & TC-13)*

---

## Step 10: CSV Export & Final Full Check
- **What we'll build:** Connect the **Export CSV** button to download a spreadsheet-ready file containing **only** the currently filtered expenses in newest-first order. Name the file `expenses-YYYY-MM.csv` (or `expenses-all.csv`), include the header row (`Date`, `Description`, `Category`, `Amount`), export plain two-decimal numbers (no `$` symbol), safely handle commas and quotation marks inside descriptions, and show a friendly message instead of downloading an empty file when there are no expenses.
- **Files changed:** `app.js`
- **How to test in the browser:** Open `index.html`.
  1. With expenses in both `Nov 2026` and `Dec 2026`, filter to `Dec 2026` and click **Export CSV**. Verify the filename is `expenses-2026-12.csv`, only `Dec 2026` rows are included in newest-first order, and amounts have no `$` sign.
  2. Add an expense with description `Books, pens, and "sticky notes"`, export, and open in a spreadsheet app to verify the description stays cleanly in one column.
  3. Switch to an empty month and click **Export CSV**—verify no file downloads and a friendly notice appears.
  4. Walk through all 17 test cases (`TC-01`–`TC-17`) in `spec.md` one final time. *(Checks TC-14, TC-15, TC-16 & full spec)*

---

## Quick Test-Case Coverage Check

| Spec Test Cases | Covered By |
| :--- | :--- |
| TC-01, TC-06 | Step 3 (and completed with summary in Step 5 & chart in Step 9) |
| TC-02, TC-03, TC-04, TC-05, TC-07 | Step 4 |
| TC-17 | Step 5 (and CSV order in Step 10) |
| TC-08 | Step 6 |
| TC-09 | Step 7 |
| TC-10, TC-11, TC-12 | Step 8 (and empty chart in Step 9) |
| TC-13 | Step 9 |
| TC-14, TC-15, TC-16 | Step 10 |

---

*Ready whenever you say **go** — we'll start with **Step 1** only and check it together in the browser before moving on!*
