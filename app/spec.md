# Quiz Web App Specification

## 1. Purpose

This web app will let a student take a 10-question quiz made with plain HTML, CSS, and JavaScript. The quiz will contain both multiple-choice questions and true/false questions. It will show one question at a time, accept the student's answer, calculate a score, and display the result at the end.

The app must not use any libraries or frameworks.

## 2. What the App Does

1. Shows a start screen when the page opens.
2. Starts a quiz with 10 questions when the user selects the start button.
3. Displays one question, its question number, and its available answers.
4. Allows the user to choose one answer for each question.
5. Allows the user to move to the next or previous question.
6. Prevents unanswered questions from being submitted as the final result.
7. Calculates one point for each correct answer.
8. Displays the final score, percentage, and a brief result message.
9. Allows the user to restart the quiz.

## 3. Inputs

### 3.1 Quiz Data

The JavaScript data should contain exactly 10 questions. Each question should have:

- A question text.
- A question type: **multiple choice** or **true/false**.
- A list of possible answers.
- The one correct answer.

The quiz mix should include both question types.

### 3.2 User Actions

The user can:

- Select the start button.
- Select one answer for the displayed question.
- Select Next to go forward.
- Select Previous to go back.
- Select Finish or Submit to complete the quiz.
- Select Restart to begin a new attempt.

No text input is required.

## 4. Outputs

### 4.1 On the Start Screen

The app displays:

- The quiz title.
- A short quiz description.
- The number of questions.
- A start button.

### 4.2 During the Quiz

The app displays:

- The current question number, such as "Question 3 of 10."
- The question text.
- All answer choices.
- The selected answer, if one has already been chosen.
- Previous and Next buttons when appropriate.
- A Finish or Submit button on the final question.

### 4.3 On the Results Screen

The app displays:

- The final score out of 10.
- The percentage.
- A short message based on the percentage.
- A Restart button.

## 5. Rules

### 5.1 Quiz Flow

- The quiz starts with question 1.
- The user may answer a question only by selecting one of the displayed choices.
- Each question allows exactly one selected answer.
- Selecting a new answer replaces the previously selected answer for that question.
- The user may move between questions after an answer has been selected.
- The Previous button is disabled or hidden on question 1.
- The Next button is disabled or hidden on question 10.
- The quiz does not include a timer.

### 5.2 Answer Submission

- The answer for each question is saved when an answer choice is selected.
- An unanswered question does not receive a point.
- On question 10, the app should require all 10 questions to be answered before the final result can be submitted.
- If unanswered questions remain, the app should tell the user how many questions are unanswered and not display the results screen.
- If all questions are answered, the app should calculate the score and show the results.

### 5.3 Scoring

- One correct answer equals 1 point.
- One incorrect answer equals 0 points.
- There is no penalty for an incorrect answer.
- The maximum possible score is 10.
- Percentage is calculated by dividing the score by 10 and multiplying by 100.
- Percentages may be displayed as a whole number or rounded to the nearest whole number.

### 5.4 Restart Behavior

- Restart clears every selected answer.
- Restart returns the app to question 1.
- Restart does not use answers or points from the previous attempt.

### 5.5 Display and Accessibility

- Answer choices should be easy to select with a mouse or keyboard.
- The app should have a clear heading and readable text.
- The app should indicate which answer is selected.
- The interface should remain usable on small phone screens.
- No external images, fonts, libraries, or frameworks are required.

## 6. Test Cases

| Test Case | Setup | Steps | Expected Result |
|---|---|---|---|
| 1. Start the quiz | Load the app for the first time | Confirm the start screen, then select Start | The app shows question 1 of 10 and a set of answer choices |
| 2. Select and change an answer | Start the quiz and open question 1 | Select one answer, then select a different answer | Only the most recently selected answer is marked as selected |
| 3. Navigate between questions | Start the quiz and answer question 1 | Select Next, then select Previous | The app opens question 2, and then returns to question 1 with the first answer preserved |
| 4. Detect unanswered questions | Start the quiz | Do not answer every question, then attempt to submit on question 10 | The app does not show results and states how many questions remain unanswered |
| 5. Calculate a perfect score | Start the quiz | Answer all 10 questions correctly and submit | The app displays a score of 10/10 and 100% |
| 6. Restart after completion | Complete a quiz and open the results screen | Select Restart | All previous answers are cleared and the app returns to question 1 |

## 7. Acceptance Criteria

The app is complete when:

- It runs by opening the HTML file in a browser.
- It uses only HTML, CSS, and JavaScript.
- It contains exactly 10 questions.
- It includes both multiple-choice and true/false questions.
- It does not use a timer.
- It prevents submission until every question is answered.
- It gives exactly 1 point for each correct answer.
- It allows the user to restart with a clean attempt.