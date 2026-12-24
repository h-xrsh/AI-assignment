const questions = [
  {
    text: "What does HTML stand for?",
    options: [
      "HyperText Markup Language",
      "HighText Machine Language",
      "Home Tool Markup Language",
      "Hyperlink and Text Markup Language"
    ],
    ans: 0
  },
  {
    text: "Which CSS property is used to change text color?",
    options: [
      "font-style",
      "text-align",
      "color",
      "background"
    ],
    ans: 2
  },
  {
    text: "Which HTML element is used to create a link?",
    options: [
      "<link>",
      "<a>",
      "<href>",
      "<url>"
    ],
    ans: 1
  },
  {
    text: "Which keyword declares a constant variable in JavaScript?",
    options: [
      "let",
      "var",
      "static",
      "const"
    ],
    ans: 3
  },
  {
    text: "Which CSS property controls the space outside an element's border?",
    options: [
      "padding",
      "margin",
      "border",
      "width"
    ],
    ans: 1
  }
];

let current = 0;
let score = 0;
const answered = Array(questions.length).fill(null);

const progressElement = document.getElementById("progress");
const questionElement = document.getElementById("question");
const optionsElement = document.getElementById("options");
const feedbackElement = document.getElementById("feedback");
const nextButton = document.getElementById("next-button");
const quizSection = document.getElementById("quiz");
const resultSection = document.getElementById("result");
const scoreElement = document.getElementById("score");
const messageElement = document.getElementById("message");
const restartButton = document.getElementById("restart-button");

function showQuestion() {
  const question = questions[current];
  progressElement.textContent = `Question ${current + 1} of ${questions.length}`;
  questionElement.textContent = question.text;
  feedbackElement.textContent = "";
  optionsElement.textContent = "";
  nextButton.hidden = true;
  nextButton.textContent = current === questions.length - 1 ? "See result" : "Next";

  question.options.forEach((option, index) => {
    const optionButton = document.createElement("button");
    optionButton.type = "button";
    optionButton.textContent = `${String.fromCharCode(65 + index)}. ${option}`;
    optionButton.addEventListener("click", () => selectAnswer(index));
    optionsElement.appendChild(optionButton);
  });
}

function selectAnswer(index) {
  if (answered[current] !== null) {
    return;
  }

  answered[current] = index;

  const optionButtons = optionsElement.querySelectorAll("button");
  optionButtons.forEach((button) => {
    button.disabled = true;
  });

  const correctIndex = questions[current].ans;
  const correctAnswer = String.fromCharCode(65 + correctIndex);

  if (index === correctIndex) {
    score += 1;
    optionButtons[index].classList.add("correct");
    feedbackElement.textContent = `correct! The correct answer is ${correctAnswer}.`;
  } else {
    optionButtons[index].classList.add("wrong");
    optionButtons[correctIndex].classList.add("correct");
    feedbackElement.textContent = `wrong. The correct answer is ${correctAnswer}.`;
  }

  nextButton.hidden = false;
}

nextButton.addEventListener("click", () => {
  if (current < questions.length - 1) {
    current += 1;
    showQuestion();
  } else {
    showResult();
  }
});

function resultMessage(points) {
  if (points >= 4) {
    return "Excellent";
  }

  if (points >= 2) {
    return "Good";
  }

  return "Try again";
}

function showResult() {
  quizSection.hidden = true;
  resultSection.hidden = false;
  scoreElement.textContent = `${score}/${questions.length}`;
  messageElement.textContent = resultMessage(score);
}

function restartQuiz() {
  current = 0;
  score = 0;
  answered.fill(null);
  resultSection.hidden = true;
  quizSection.hidden = false;
  showQuestion();
}

restartButton.addEventListener("click", restartQuiz);

const themeToggle = document.getElementById("theme-toggle");
const themeIcon = document.getElementById("theme-icon");
const savedTheme = localStorage.getItem("quiz-theme");
const systemPrefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
let theme = savedTheme || (systemPrefersDark ? "dark" : "light");

function applyTheme() {
  document.documentElement.dataset.theme = theme;
  const isDark = theme === "dark";
  themeIcon.textContent = isDark ? "☀" : "☾";
  themeToggle.setAttribute(
    "aria-label",
    isDark ? "Switch to light theme" : "Switch to dark theme"
  );
}

themeToggle.addEventListener("click", () => {
  theme = theme === "dark" ? "light" : "dark";
  localStorage.setItem("quiz-theme", theme);
  applyTheme();
});

applyTheme();
showQuestion();