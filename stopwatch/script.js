(() => {
  const RING_CIRCUMFERENCE = 2 * Math.PI * 124;

  const crystalCard = document.getElementById("crystalCard");
  const timeMainEl = document.getElementById("timeMain");
  const timeMsEl = document.getElementById("timeMs");
  const reflectionTimeEl = document.getElementById("reflectionTime");
  const ringProgress = document.getElementById("ringProgress");
  const statusPill = document.getElementById("statusPill");
  const statusText = document.getElementById("statusText");

  const startBtn = document.getElementById("startBtn");
  const stopBtn = document.getElementById("stopBtn");
  const resetBtn = document.getElementById("resetBtn");

  let isRunning = false;
  let startTimestamp = 0;
  let elapsedBeforePause = 0;
  let rafId = null;

  const pad = (value) => String(value).padStart(2, "0");

  function formatTime(totalMs) {
    const clampedMs = Math.max(0, Math.floor(totalMs));
    const hours = Math.floor(clampedMs / 3600000);
    const minutes = Math.floor((clampedMs % 3600000) / 60000);
    const seconds = Math.floor((clampedMs % 60000) / 1000);
    const centiseconds = Math.floor((clampedMs % 1000) / 10);

    return {
      main: `${pad(hours)}:${pad(minutes)}:${pad(seconds)}`,
      cs: pad(centiseconds),
    };
  }

  function render(totalMs) {
    const { main, cs } = formatTime(totalMs);
    timeMainEl.textContent = main;
    timeMsEl.textContent = cs;
    reflectionTimeEl.textContent = `${main}.${cs}`;

    // Smooth 60-second sweep along the crystal dial ring
    const secondsProgress = (totalMs % 60000) / 60000;
    const offset = RING_CIRCUMFERENCE * (1 - secondsProgress);
    ringProgress.style.strokeDashoffset = offset.toFixed(2);
  }

  function updateControls(state) {
    statusPill.dataset.state = state;

    if (state === "running") {
      statusText.textContent = "RUNNING";
      startBtn.disabled = true;
      stopBtn.disabled = false;
      resetBtn.disabled = false;
    } else if (state === "paused") {
      statusText.textContent = "PAUSED";
      startBtn.disabled = false;
      stopBtn.disabled = true;
      resetBtn.disabled = false;
    } else {
      statusText.textContent = "READY";
      startBtn.disabled = false;
      stopBtn.disabled = true;
      resetBtn.disabled = true;
    }
  }

  function tick() {
    if (!isRunning) return;
    const currentElapsed = elapsedBeforePause + (performance.now() - startTimestamp);
    render(currentElapsed);
    rafId = requestAnimationFrame(tick);
  }

  function start() {
    if (isRunning) return;
    isRunning = true;
    startTimestamp = performance.now();
    updateControls("running");
    rafId = requestAnimationFrame(tick);
  }

  function stop() {
    if (!isRunning) return;
    isRunning = false;
    if (rafId !== null) {
      cancelAnimationFrame(rafId);
      rafId = null;
    }
    elapsedBeforePause += performance.now() - startTimestamp;
    render(elapsedBeforePause);
    updateControls("paused");
  }

  function reset() {
    isRunning = false;
    if (rafId !== null) {
      cancelAnimationFrame(rafId);
      rafId = null;
    }
    elapsedBeforePause = 0;
    startTimestamp = 0;
    render(0);
    updateControls("idle");
  }

  startBtn.addEventListener("click", start);
  stopBtn.addEventListener("click", stop);
  resetBtn.addEventListener("click", reset);

  // Keyboard shortcuts: Space toggles Start/Stop, R resets
  document.addEventListener("keydown", (event) => {
    if (event.target instanceof HTMLInputElement || event.target instanceof HTMLTextAreaElement) {
      return;
    }

    if (event.code === "Space") {
      event.preventDefault();
      if (isRunning) {
        stop();
      } else {
        start();
      }
    } else if (event.key.toLowerCase() === "r" && (isRunning || elapsedBeforePause > 0)) {
      event.preventDefault();
      reset();
    }
  });

  // Subtle mirror glint tracking pointer across the crystal glass card
  crystalCard.addEventListener("pointermove", (event) => {
    const rect = crystalCard.getBoundingClientRect();
    const x = ((event.clientX - rect.left) / rect.width) * 100;
    const y = ((event.clientY - rect.top) / rect.height) * 100;
    crystalCard.style.setProperty("--glint-x", `${x.toFixed(1)}%`);
    crystalCard.style.setProperty("--glint-y", `${y.toFixed(1)}%`);
  });

  crystalCard.addEventListener("pointerleave", () => {
    crystalCard.style.setProperty("--glint-x", "50%");
    crystalCard.style.setProperty("--glint-y", "25%");
  });

  // Initial state render
  render(0);
  updateControls("idle");
})();
