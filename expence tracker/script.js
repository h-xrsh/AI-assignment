const CATEGORIES = [
  { name: "Food", color: "#2563eb" },
  { name: "Transport", color: "#16a34a" },
  { name: "Bills", color: "#dc2626" },
  { name: "Shopping", color: "#9333ea" },
  { name: "Entertainment", color: "#ea580c" },
  { name: "Other", color: "#6b7280" }
];

const expenseForm = document.getElementById("expense-form");
const descriptionInput = document.getElementById("description");
const amountInput = document.getElementById("amount");
const categorySelect = document.getElementById("category");
const dateInput = document.getElementById("date");
const errorMessage = document.getElementById("error-message");
const summaryTotal = document.getElementById("summary-total");
const summaryCount = document.getElementById("summary-count");
const summaryTopCategory = document.getElementById("summary-top-category");
const monthFilter = document.getElementById("month-filter");
const exportCsvButton = document.getElementById("export-csv");
const chartCanvas = document.getElementById("expense-chart");
const expenseList = document.getElementById("expense-list");
const emptyMessage = document.getElementById("empty-message");

// Let our own validation show friendly messages in #error-message
expenseForm.noValidate = true;

const STORAGE_KEY = "expense-tracker-expenses";
const NEXT_ID_KEY = "expense-tracker-next-id";

function getTodayDate() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function isValidDate(dateText) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(dateText)) {
    return false;
  }
  const [year, month, day] = dateText.split("-").map(Number);
  const parsed = new Date(year, month - 1, day);
  return (
    parsed.getFullYear() === year &&
    parsed.getMonth() === month - 1 &&
    parsed.getDate() === day
  );
}

function isValidCategoryName(name) {
  return CATEGORIES.some((item) => item.name === name);
}

function loadExpenses() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return [];
    }

    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) {
      return [];
    }

    const validExpenses = [];
    const seenIds = new Set();

    for (const item of parsed) {
      if (!item || typeof item !== "object") {
        continue;
      }

      const id = item.id;
      const desc = typeof item.description === "string" ? item.description.trim() : "";
      const amount = item.amount;
      const category = typeof item.category === "string" ? item.category.trim() : "";
      const date = typeof item.date === "string" ? item.date.trim() : "";

      if (
        !Number.isSafeInteger(id) ||
        id <= 0 ||
        seenIds.has(id) ||
        !desc ||
        desc.length > 100 ||
        !Number.isSafeInteger(amount) ||
        amount <= 0 ||
        !isValidCategoryName(category) ||
        !isValidDate(date)
      ) {
        continue;
      }

      seenIds.add(id);
      validExpenses.push({ id, description: desc, amount, category, date });
    }

    return validExpenses;
  } catch {
    return [];
  }
}

function loadNextId(loadedExpenses) {
  const maxLoadedId = loadedExpenses.reduce(
    (max, item) => Math.max(max, item.id),
    0
  );

  let storedNextId = 1;
  try {
    const raw = Number(localStorage.getItem(NEXT_ID_KEY));
    if (Number.isSafeInteger(raw) && raw > 0) {
      storedNextId = raw;
    }
  } catch {
    // Ignore storage read errors and fall back to maxLoadedId + 1
  }

  return Math.max(storedNextId, maxLoadedId + 1);
}

function saveExpenses() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(expenses));
    localStorage.setItem(NEXT_ID_KEY, String(nextId));
  } catch {
    // Ignore storage write errors so the app keeps working
  }
}

const expenses = loadExpenses();
let nextId = loadNextId(expenses);
let selectedMonth = "all";

function getMonthKey(dateText) {
  return dateText.slice(0, 7);
}

function formatMonthLabel(monthKey) {
  const [year, month] = monthKey.split("-").map(Number);
  const date = new Date(year, month - 1, 1);
  return date.toLocaleDateString(undefined, { month: "long", year: "numeric" });
}

function updateMonthFilter() {
  const months = [...new Set(expenses.map((item) => getMonthKey(item.date)))].sort(
    (a, b) => b.localeCompare(a)
  );

  if (selectedMonth !== "all" && !months.includes(selectedMonth)) {
    selectedMonth = "all";
  }

  monthFilter.textContent = "";

  const allOption = document.createElement("option");
  allOption.value = "all";
  allOption.textContent = "All months";
  monthFilter.appendChild(allOption);

  for (const monthKey of months) {
    const option = document.createElement("option");
    option.value = monthKey;
    option.textContent = formatMonthLabel(monthKey);
    monthFilter.appendChild(option);
  }

  monthFilter.value = selectedMonth;
}

function getFilteredExpenses() {
  if (selectedMonth === "all") {
    return [...expenses];
  }
  return expenses.filter((item) => getMonthKey(item.date) === selectedMonth);
}

function getSortedExpenses(items) {
  return [...items].sort((a, b) => {
    if (b.date !== a.date) {
      return b.date.localeCompare(a.date);
    }
    return b.id - a.id;
  });
}

function escapeCsvCell(value, neutralizeFormula = false) {
  let text = String(value);
  if (neutralizeFormula && /^[=+\-@]/.test(text)) {
    text = "'" + text;
  }
  if (/[",\r\n]/.test(text)) {
    return `"${text.replace(/"/g, '""')}"`;
  }
  return text;
}

function exportCsv() {
  const shownExpenses = getSortedExpenses(getFilteredExpenses());

  if (shownExpenses.length === 0) {
    errorMessage.textContent = "Nothing to export.";
    return;
  }

  errorMessage.textContent = "";

  const rows = ["Date,Description,Category,Amount"];

  for (const expense of shownExpenses) {
    const row = [
      escapeCsvCell(expense.date),
      escapeCsvCell(expense.description, true),
      escapeCsvCell(expense.category),
      (expense.amount / 100).toFixed(2)
    ].join(",");
    rows.push(row);
  }

  const csvContent = rows.join("\r\n");
  const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);

  const link = document.createElement("a");
  link.href = url;
  link.download = "expenses.csv";
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

function parseAmountToPaise(amountText) {
  const trimmed = String(amountText).trim();
  if (!trimmed) {
    return { error: "Please enter an amount." };
  }

  if (!/^-?\d+(\.\d+)?$/.test(trimmed)) {
    return { error: "Please enter a valid number for the amount." };
  }

  if (trimmed.startsWith("-")) {
    return { error: "Amount must be greater than 0." };
  }

  const [wholePart, decimalPart = ""] = trimmed.split(".");
  if (decimalPart.length > 2) {
    return { error: "Amount can have at most 2 decimal places." };
  }

  const paise = Number(wholePart) * 100 + Number(decimalPart.padEnd(2, "0"));
  if (!Number.isSafeInteger(paise) || paise <= 0) {
    return { error: "Amount must be greater than 0." };
  }

  return { paise };
}

function addExpense(desc, amountText, category, date) {
  const trimmedDesc = String(desc).trim();
  const trimmedCategory = String(category).trim();
  const trimmedDate = String(date).trim();

  // R1 & R2: Description required, trimmed, max 100 characters
  if (!trimmedDesc) {
    return "Please enter a description.";
  }
  if (trimmedDesc.length > 100) {
    return "Description must be 100 characters or fewer.";
  }

  // R1, R3 & R4: Amount required, positive number, up to 2 decimal places, stored as whole paise
  const parsedAmount = parseAmountToPaise(amountText);
  if (parsedAmount.error) {
    return parsedAmount.error;
  }

  // R1: Category must be one of the 6 fixed categories
  if (!trimmedCategory || !isValidCategoryName(trimmedCategory)) {
    return "Please choose a valid category.";
  }

  // R1 & R5: Valid calendar date required
  if (!trimmedDate) {
    return "Please choose a date.";
  }
  if (!isValidDate(trimmedDate)) {
    return "Please enter a valid date.";
  }

  expenses.push({
    id: nextId++,
    description: trimmedDesc,
    amount: parsedAmount.paise,
    category: trimmedCategory,
    date: trimmedDate
  });
  saveExpenses();

  return "";
}

function deleteExpense(id) {
  const index = expenses.findIndex((item) => item.id === id);
  if (index === -1) {
    return;
  }

  const confirmed = window.confirm(
    `Delete "${expenses[index].description}"?`
  );
  if (!confirmed) {
    return;
  }

  expenses.splice(index, 1);
  saveExpenses();
  render();
}

function populateCategories() {
  categorySelect.textContent = "";

  for (const category of CATEGORIES) {
    const option = document.createElement("option");
    option.value = category.name;
    option.textContent = category.name;
    categorySelect.appendChild(option);
  }
}

function formatAmount(amountInPaise) {
  return "$" + (amountInPaise / 100).toFixed(2);
}

function updateSummary(items) {
  let totalPaise = 0;
  const totalsByCategory = {};

  for (const expense of items) {
    totalPaise += expense.amount;
    totalsByCategory[expense.category] =
      (totalsByCategory[expense.category] || 0) + expense.amount;
  }

  summaryTotal.textContent = formatAmount(totalPaise);
  summaryCount.textContent = String(items.length);

  if (items.length === 0) {
    summaryTopCategory.textContent = "-";
    return;
  }

  let topCategory = "-";
  let highestTotal = 0;

  for (const [category, total] of Object.entries(totalsByCategory)) {
    if (total > highestTotal) {
      highestTotal = total;
      topCategory = category;
    }
  }

  summaryTopCategory.textContent = topCategory;
}

function calculateBarData(items) {
  const totalsByCategory = {};

  for (const category of CATEGORIES) {
    totalsByCategory[category.name] = 0;
  }

  for (const expense of items) {
    totalsByCategory[expense.category] =
      (totalsByCategory[expense.category] || 0) + expense.amount;
  }

  const maxTotal = Math.max(0, ...Object.values(totalsByCategory));

  return CATEGORIES.map((category) => {
    const total = totalsByCategory[category.name];
    return {
      name: category.name,
      color: category.color,
      total,
      ratio: maxTotal > 0 ? total / maxTotal : 0
    };
  });
}

function drawChart(items) {
  const ctx = chartCanvas.getContext("2d");
  if (!ctx) {
    return;
  }

  const width = chartCanvas.clientWidth || 680;
  const height = chartCanvas.clientHeight || 260;
  const dpr = window.devicePixelRatio || 1;

  chartCanvas.width = Math.round(width * dpr);
  chartCanvas.height = Math.round(height * dpr);
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  ctx.clearRect(0, 0, width, height);

  const bars = calculateBarData(items);
  const hasData = bars.some((bar) => bar.total > 0);

  if (!hasData) {
    ctx.fillStyle = "#6b7280";
    ctx.font = "15px system-ui, -apple-system, sans-serif";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText("No spending to display", width / 2, height / 2);
    return;
  }

  const paddingTop = 32;
  const paddingBottom = 38;
  const paddingLeft = 12;
  const paddingRight = 12;
  const plotWidth = width - paddingLeft - paddingRight;
  const maxBarHeight = height - paddingTop - paddingBottom;
  const baselineY = height - paddingBottom;

  const slotWidth = plotWidth / bars.length;
  const barWidth = Math.max(16, Math.min(64, slotWidth * 0.58));
  const labelFontSize = width < 480 ? 10 : 12;

  // Baseline axis
  ctx.strokeStyle = "#d1d5db";
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.moveTo(paddingLeft, baselineY + 0.5);
  ctx.lineTo(width - paddingRight, baselineY + 0.5);
  ctx.stroke();

  ctx.textAlign = "center";

  for (let i = 0; i < bars.length; i++) {
    const bar = bars[i];
    const centerX = paddingLeft + slotWidth * i + slotWidth / 2;
    const barHeight = bar.ratio * maxBarHeight;
    const barX = centerX - barWidth / 2;
    const barY = baselineY - barHeight;

    // Bar
    if (barHeight > 0) {
      ctx.fillStyle = bar.color;
      ctx.fillRect(barX, barY, barWidth, barHeight);
    }

    // Amount above bar
    ctx.fillStyle = "#111827";
    ctx.font = `600 ${labelFontSize}px system-ui, -apple-system, sans-serif`;
    ctx.textBaseline = "bottom";
    ctx.fillText(formatAmount(bar.total), centerX, barY - 6, slotWidth - 6);

    // Category name below bar
    ctx.fillStyle = "#4b5563";
    ctx.font = `${labelFontSize}px system-ui, -apple-system, sans-serif`;
    ctx.textBaseline = "top";
    ctx.fillText(bar.name, centerX, baselineY + 10, slotWidth - 6);
  }
}

function render() {
  updateMonthFilter();

  const filteredExpenses = getFilteredExpenses();

  expenseList.textContent = "";
  emptyMessage.hidden = filteredExpenses.length > 0;

  const sortedExpenses = getSortedExpenses(filteredExpenses);

  updateSummary(sortedExpenses);
  drawChart(sortedExpenses);

  for (const expense of sortedExpenses) {
    const item = document.createElement("li");

    const info = document.createElement("div");

    const description = document.createElement("strong");
    description.textContent = expense.description;

    const meta = document.createElement("div");
    meta.textContent = `${expense.date} · ${expense.category}`;

    info.appendChild(description);
    info.appendChild(meta);

    const actions = document.createElement("div");

    const amount = document.createElement("span");
    amount.textContent = formatAmount(expense.amount);

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.textContent = "Delete";
    deleteButton.addEventListener("click", () => deleteExpense(expense.id));

    actions.appendChild(amount);
    actions.appendChild(document.createTextNode(" "));
    actions.appendChild(deleteButton);

    item.appendChild(info);
    item.appendChild(actions);
    expenseList.appendChild(item);
  }
}

expenseForm.addEventListener("submit", (event) => {
  event.preventDefault();

  const error = addExpense(
    descriptionInput.value,
    amountInput.value,
    categorySelect.value,
    dateInput.value
  );

  errorMessage.textContent = error;

  if (error) {
    return;
  }

  descriptionInput.value = "";
  amountInput.value = "";
  render();
});

monthFilter.addEventListener("change", () => {
  selectedMonth = monthFilter.value;
  render();
});

exportCsvButton.addEventListener("click", exportCsv);

populateCategories();
dateInput.value = getTodayDate();
window.addEventListener("resize", render);
render();
