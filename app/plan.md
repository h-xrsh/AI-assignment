# Quiz Web App Implementation Plan

The app will be built from plain HTML, CSS, and JavaScript. No libraries or frameworks will be used. Each step below must leave the app runnable by opening `index.html` in a browser.

## Step 1: Create the page structure and start screen

Create the HTML layout and basic CSS for the quiz page.

### Includes

- A page title.
- A start screen.
- A quiz heading.
- A short description.
- Text showing that the quiz has 10 questions.
- A Start button.
- A results section that is not visible yet.

### Browser test

Open `index.html` and confirm that a readable start screen appears, the page fits a normal browser window and a small phone-sized window, and no application code errors appear.

## Step 2: Add the 10-question quiz data

Define 10 quiz questions in JavaScript and store the answer choices and correct answer for each question.

### Includes

- Exactly 10 questions.
- Both multiple-choice and true/false questions.
- Four answer choices for each multiple-choice question.
- True and False choices for each true/false question.
- A correct answer for every question.

### Browser test

Open `index.html` and use the browser developer tools to confirm that the question data exists, contains exactly 10 entries, and includes at least one multiple-choice question and at least one true/false question.

## Step 3: Start the quiz and display question 1

Connect the Start button to a quiz state and display the first question.

### Includes

- Showing the quiz view after selecting Start.
- Hiding the start screen.
- Displaying "Question 1 of 10."
- Displaying the first question text and answer choices.
- A current-question counter.

### Browser test

Open `index.html`, select Start, and confirm that question 1 appears with the correct question number and answer choices.

## Step 4: Add answer selection and state

Allow the user to select one answer per question and remember that answer.

### Includes

- One selectable answer choice per question.
- A visible selected state.
- Replacement of the previous answer when a different choice is selected.
- Preservation of each answer when the user moves to another question.

### Browser test

Open `index.html`, start the quiz, select an answer, select a different answer, and confirm that only the latest choice is marked. Move away and back to the question, then confirm the selected answer remains marked.

## Step 5: Add Previous and Next navigation

Add navigation between the 10 questions.

### Includes

- A Previous button on questions 2 through 10.
- A Next button on questions 1 through 9.
- Hiding or disabling Previous on question 1.
- Hiding or disabling Next on question 10.
- Preservation of answers while navigating.

### Browser test

Open `index.html`, start the quiz, and move through every question using Next. Confirm that the question number and text change for all 10 questions. Then use Previous from question 10 and confirm navigation back to earlier questions works.

## Step 6: Add final submission and unanswered-question validation

Replace Next on question 10 with a Submit or Finish button and validate that every question has an answer.

### Includes

- A Submit or Finish button on question 10.
- A count of unanswered questions.
- A visible validation message when submission is attempted with unanswered questions.
- No results screen until all 10 questions are answered.

### Browser test

Open `index.html`, start the quiz, navigate to question 10 without answering every question, and select Submit. Confirm that results do not appear and the app displays the number of unanswered questions. Add every missing answer and submit again.

## Step 7: Calculate and display the score

Compare the saved answers with the correct answers and display a results view.

### Includes

- 1 point for each correct answer.
- 0 points for each incorrect answer.
- A score out of 10.
- A percentage rounded to the nearest whole number.
- A short result message.
- A Restart button.

### Browser test

Open `index.html`, answer all 10 questions correctly, and submit. Confirm the score is 10/10 and the percentage is 100%. Repeat with a mix of correct and incorrect answers and confirm that the score and percentage match the answers.

## Step 8: Add restart behavior and finish accessibility and visual checks

Clear the quiz state and return to the start or first question, then perform final usability checks.

### Includes

- Clearing all saved answers.
- Restoring question 1 as the current question.
- Starting a clean attempt.
- A clear focus and selected state for keyboard users.
- Readable colors and text.
- A responsive layout.
- No external libraries or assets.

### Browser test

Open `index.html`, complete the quiz, select Restart, and confirm all answers are cleared and question 1 appears or the app returns to the start screen as designed. Test with keyboard selection and resize the browser to a phone-sized width. Confirm no timer, external dependency, or layout problem appears.

## Final Verification

The implementation is complete when all 8 steps pass their browser tests and the app meets the acceptance criteria in `spec.md`.
