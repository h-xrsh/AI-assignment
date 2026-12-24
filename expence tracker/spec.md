# Expense Tracker Web App — Specification

> **Document Purpose:** This blueprint describes what the Expense Tracker web app will do, what goes in and comes out, the rules it must follow, and how to test it—all in plain English before any code is written.

---

## 1. Overview & Goals

The **Expense Tracker** is a simple, beginner-friendly web app that runs directly in a web browser. It helps a user record daily spending, filter expenses by month, see where their money goes using a bar chart, and export a month's records as a spreadsheet-ready CSV file.

### Technology Constraints
- Built using **HTML, CSS, and JavaScript only**.
- No external libraries, frameworks, chart packages, or backend servers required.
- All data stays inside the user's browser on their own device.

### What the App Does (In Scope)
1. **Add** a new expense with a date, description, category, and amount (in US Dollars).
2. **View** saved expenses in a clear, sorted list with a total for the chosen month.
3. **Delete** an expense (with a confirmation step to prevent accidents).
4. **Filter** the expense list, total, bar chart, and CSV export by month (with an option to view all months).
5. **Visualize** total spending per category for the selected month using a bar chart.
6. **Export** the currently filtered expenses to a downloadable CSV file.
7. **Remember** expenses automatically in the browser so they are still there after refreshing the page.

### Not Included in Version 1 (Out of Scope)
To keep this first version simple and manageable, the following features are intentionally left out:
- Editing an existing expense (for now, a user can delete and re-add it)
- Custom or user-created categories
- Multiple currencies
- User accounts, login, or syncing data across different devices
- Importing expenses from a CSV file
- Monthly budgets, alerts, or recurring expenses

---

## 2. Currency & Fixed Categories

- **Currency:** US Dollars (`$`), always shown with two decimal places (for example, `$0.00`, `$12.50`, `$1,200.00` or `$1200.00` in CSV).
- **Fixed Categories:** Every expense must belong to one of these six categories:
  1. Food
  2. Transport
  3. Bills
  4. Shopping
  5. Entertainment
  6. Other

---

## 3. Inputs

These are all the controls and information the user provides to the app:

| Input | Control Type | Required? | Allowed Values / Default |
| :--- | :--- | :--- | :--- |
| **Date** | Date picker | Yes | Any valid calendar date. Defaults to today's date when the app opens. |
| **Description** | Single-line text box | Yes | Short label for the purchase (1 to 100 characters after trimming extra spaces). |
| **Category** | Dropdown menu | Yes | Must be one of the 6 fixed categories listed above. |
| **Amount** | Number input | Yes | A valid positive number greater than `0`, with up to 2 decimal places (in USD). |
| **Add Expense** | Button | Action | Checks all four fields above and adds the expense if everything is valid. |
| **Month Filter** | Month picker / dropdown | No | Any year and month (for example, December 2026), or an **All Months** option. Defaults to the current calendar month. |
| **Delete** | Button on each row | Action | Removes that specific expense after the user confirms. |
| **Export CSV** | Button | Action | Downloads a CSV file containing only the expenses currently shown by the month filter. |

---

## 4. Outputs

These are all the things the app displays, updates, or generates:

1. **Validation & Feedback Messages**
   - Clear, friendly error message explaining what needs to be fixed when an input is missing or invalid.
   - Brief confirmation message (or clear visual cue) when an expense is added, deleted, or exported.
   - Friendly notice if the user tries to export CSV while the current view has no expenses.
2. **Summary Area**
   - Total spent for the currently filtered month (or all months), formatted in USD with two decimal places.
   - Total count of expenses shown in the current view (for example, `4 expenses`).
3. **Bar Chart (Spending by Category)**
   - Displays one bar for each of the 6 categories for the **currently selected month** (or all months if selected).
   - Each bar's length/height is proportional to the total spent in that category.
   - Displays each category name and its exact total dollar amount formatted to two decimal places.
   - Updates immediately when an expense is added, deleted, or when the month filter changes.
   - When the current view has no expenses, all categories show `$0.00` (with zero-height bars) and a clear "No spending to display" message.
4. **Expense List / Table**
   - Shows one row per expense matching the current month filter.
   - Columns: **Date**, **Description**, **Category**, **Amount** (USD with 2 decimal places), and **Action** (Delete button).
   - Sorted newest date first.
   - Shows a friendly empty-state message when no expenses match the selected month (for example, "No expenses found for this month.").
5. **Downloaded CSV File**
   - File name reflects the active filter:
     - Specific month: `expenses-YYYY-MM.csv` (for example, `expenses-2026-12.csv`).
     - All months: `expenses-all.csv`.
   - First row is a header containing these four columns, in order:
     1. Date
     2. Description
     3. Category
     4. Amount
   - Contains **only** the expenses currently matched by the month filter, in the same newest-first order shown on screen.
   - Amounts are exported as plain numbers with two decimal places (no `$` sign or thousands commas) so spreadsheet programs like Excel and Google Sheets recognize them as numbers.
6. **Saved Browser Data**
   - Automatically saved inside the user's browser storage whenever an expense is added or deleted.
   - Restored automatically the next time the page is opened or refreshed in the same browser.

---

## 5. Rules & Edge Cases

### Validation Rules
1. **All fields are required:** An expense cannot be added if Date, Description, Category, or Amount is empty.
2. **Description trimming & length:** Extra spaces at the start and end of a description are removed automatically. A description containing only spaces is rejected. Descriptions longer than 100 characters are rejected (or capped with a clear message).
3. **Amount must be positive:** The amount must be a valid number strictly greater than `0`. Zero (`0`), negative numbers (for example, `-15`), and non-numeric text are rejected with a clear message.
4. **Decimal handling:** Amounts are formatted and stored to two decimal places (for example, typing `12.5` displays as `$12.50`, and typing `20` displays as `$20.00`). If the user enters more than two decimal places (for example, `12.349`), the app either rejects it with a helpful message or consistently rounds it to two decimal places (`$12.35`). For Version 1, rounding to two decimal places after validating the number is acceptable and clearly shown in the list, **or** rejecting more than two decimal places—pick one behavior and apply it consistently across the list, total, chart, and CSV. *(Recommended for beginners: allow up to 2 decimal places in the input and display a clear message if more than 2 are typed.)*
5. **Valid date required:** Empty or invalid dates are rejected. Past dates are allowed so users can record forgotten receipts from earlier days or months.

### Form Behavior Rules
6. **On successful add:** The new expense appears immediately in the list (if it matches the active filter), totals and the bar chart update, data is saved to the browser, and the Description and Amount inputs clear so the user can enter another expense easily. The Date stays ready on the chosen date (or resets to today).
7. **On failed add:** Nothing is added or saved, a clear error message explains what went wrong, and the user's previously typed values remain in the form so they can fix the mistake without retyping everything.

### Display, Filtering & Sorting Rules
8. **Sorting order:** Expenses are sorted from **newest date to oldest date**. If two or more expenses share the exact same date, the most recently added expense appears at the top.
9. **Month filter precision:** Filtering checks both **year and month**. For example, December 2025 and December 2026 are treated as two separate months.
10. **Default filter:** When the app opens for the first time, the Month Filter defaults to the current calendar month. If a user adds an expense for a *different* month while a specific month is selected, the expense is still saved—and the app should clearly notify the user that it was saved under that other month (so they don't think it disappeared).
11. **Single source of truth:** The Summary Area, Expense List, Bar Chart, and CSV Export must **always** reflect the exact same filtered set of expenses. Adding or deleting an expense updates all four right away.

### Bar Chart Rules
12. **Category totals:** Each bar's value is the exact sum of all expenses in that category for the currently selected month (or all months).
13. **Proportional scaling:** The category with the highest spending fills the maximum height (or width) of the chart area, and every other bar scales proportionally to it. Categories with `$0.00` spent have no bar height and still display `$0.00`.

### Delete & Confirmation Rules
14. **Safe deletion:** Clicking **Delete** asks the user to confirm before removing the expense.
    - If the user confirms, the expense is removed permanently, saved storage updates, and the list, summary, and chart recalculate immediately.
    - If the user cancels, nothing changes.

### Persistence & Privacy Rules
15. **Local browser saving:** Expenses persist across page refreshes and browser restarts on the **same device and browser**. Clearing browser site data removes saved expenses.
16. **Resilient startup:** If no saved data exists yet—or if the saved browser data cannot be read—the app starts cleanly with an empty list instead of showing a broken screen.

### CSV Export Rules
17. **Filtered export only:** Clicking **Export CSV** exports only the expenses currently matched by the active Month Filter (or all expenses when **All Months** is selected).
18. **Spreadsheet safety:** If a description contains a comma, quotation mark, or special character, it must be safely quoted/escaped following standard CSV rules so it stays inside the Description column when opened in Excel or Google Sheets.
19. **Empty export guard:** If the current view has no expenses, clicking **Export CSV** does **not** download an empty file. Instead, it displays a friendly message telling the user there are no expenses to export for the selected month.

### Usability & Layout Rules
20. **Readable on all screens:** Labels are clearly associated with inputs, text has readable contrast, and the layout adapts smoothly to both desktop monitors and smaller mobile screens without hiding essential buttons or cutting off the chart.

---

## 6. Test Cases

Use these test cases after building the app to verify every feature works as specified.

| ID | Scenario | Starting State | Action | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Add a valid expense | App open on current month (e.g., Dec 2026); empty list. | Enter Date `2026-12-10`, Description `Lunch`, Category `Food`, Amount `12.50`. Click **Add Expense**. | Expense appears in list as `$12.50`; summary shows `1 expense` and `$12.50`; Food bar shows `$12.50`; Description and Amount fields clear; success feedback is shown. |
| **TC-02** | Reject empty required fields | App open; form fields blank (or Description/Amount blank). | Click **Add Expense**. | No expense is added; clear error message names what is missing; summary, list, and chart do not change. |
| **TC-03** | Reject spaces-only description & trim valid spaces | App open. | First enter Description `   ` (spaces only) with valid Date, Category, Amount and click **Add Expense**. Next enter `  Coffee  ` and click **Add Expense**. | Spaces-only attempt is rejected with an error message. `  Coffee  ` is accepted and saved cleanly as `Coffee` without extra leading/trailing spaces. |
| **TC-04** | Reject zero, negative, or non-numeric amount | App open with valid Date, Description, Category. | Try submitting Amount `0`, then `-5`, then `abc`. | All three attempts are rejected with a clear error message explaining the amount must be greater than `0`; nothing is added. |
| **TC-05** | Reject description longer than 100 characters | App open with valid Date, Category, Amount. | Paste a 120-character description and click **Add Expense**. | Submission is rejected (or blocked) with a clear message stating the 100-character limit; nothing is added. |
| **TC-06** | Format whole and one-decimal amounts to two decimal places | App open. | Add an expense with Amount `20`, and another with Amount `7.5`. | List displays `$20.00` and `$7.50`; summary displays `$27.50`. |
| **TC-07** | Keep typed inputs when validation fails | App open. | Enter valid Description `Groceries` and invalid Amount `-10`. Click **Add Expense**. | Error message appears, no expense is added, and `Groceries` remains in the Description field so the user doesn't have to retype it. |
| **TC-08** | Delete expense — cancel vs. confirm | List has 2 expenses (`$10.00` and `$25.00`; total `$35.00`). | Click **Delete** on the `$10.00` row and choose **Cancel**. Then click **Delete** again and choose **Confirm/OK**. | On Cancel: both expenses and `$35.00` total remain unchanged. On Confirm: the `$10.00` row disappears, total updates to `$25.00`, count updates to `1 expense`, and the bar chart updates immediately. |
| **TC-09** | Persistence after page refresh | User has added 2 expenses (e.g., `$15.00` Food, `$40.00` Bills) and deleted 1 earlier expense. | Refresh the browser page (or close and reopen the tab). | Only the 2 remaining expenses reappear with exact dates, descriptions, categories, amounts, total (`$55.00`), and bar chart. The deleted expense stays gone. |
| **TC-10** | Month filter separates months and years | Saved expenses exist in `Dec 2025`, `Nov 2026`, and `Dec 2026`. | Switch the Month Filter to `Dec 2026`, then `Nov 2026`, then `Dec 2025`, then `All Months`. | Each specific month displays **only** its own expenses (`Dec 2025` is not mixed with `Dec 2026`), and total/chart match the selected month. `All Months` displays all three together. |
| **TC-11** | Add an expense belonging to a different month | Month Filter is set to `Dec 2026`. | Add an expense dated `2026-10-05`. | Expense is saved (not lost); user receives a clear notice that it belongs to `Oct 2026` (different from the current view); switching the filter to `Oct 2026` shows the expense. |
| **TC-12** | Empty month state | Expenses exist in `Dec 2026`, none in `Jan 2026`. | Switch Month Filter to `Jan 2026`. | List shows a friendly empty-state message; summary shows `0 expenses` and `$0.00`; bar chart shows zero-height bars with `$0.00` labels and an empty-state message. |
| **TC-13** | Bar chart totals, scaling, and instant updates | Month `Dec 2026` has `Food: $100.00` (two expenses of `$60.00` and `$40.00`) and `Transport: $25.00`; other categories are `$0.00`. | View the chart, then delete the `$60.00` Food expense. | Initially, Food bar is tallest (full height) at `$100.00`, Transport bar is one-quarter that height at `$25.00`, and empty categories show `$0.00`. After deleting `$60.00`, Food immediately drops to `$40.00` (still tallest), and Transport rescales to slightly over half the Food bar height. |
| **TC-14** | Export CSV downloads filtered month only | Saved expenses exist in both `Nov 2026` and `Dec 2026`. Filter is set to `Dec 2026`. | Click **Export CSV** and open the downloaded file in a spreadsheet app or text viewer. | File is named `expenses-2026-12.csv`; header row reads `Date`, `Description`, `Category`, `Amount`; file contains **only** `Dec 2026` expenses in newest-first order; amounts are plain two-decimal numbers (no `$` symbol). |
| **TC-15** | Export CSV safely handles commas and quotes | Active month contains an expense with Description `Books, pens, and "sticky notes"`. | Click **Export CSV** and open the file in a spreadsheet app. | The entire description stays cleanly inside the single **Description** column without shifting Category or Amount into the wrong columns. |
| **TC-16** | Export CSV on an empty filtered month | Month Filter is set to a month with `0 expenses`. | Click **Export CSV**. | No empty file is downloaded; a friendly message informs the user there are no expenses to export for the selected month. |
| **TC-17** | Sorting order (newest first & same-day tie-breaker) | Active month is empty. | Add Expense A dated `2026-12-01`, Expense B dated `2026-12-15`, and Expense C also dated `2026-12-15` (added after B). | List displays top-to-bottom as: **Expense C**, **Expense B**, **Expense A**. Exported CSV follows the exact same order. |
