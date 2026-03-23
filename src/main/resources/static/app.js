const subjectsBody = document.getElementById("subjectsBody");
const studentForm = document.getElementById("studentForm");
const addSubjectBtn = document.getElementById("addSubjectBtn");
const errorBox = document.getElementById("errorBox");
const resultArea = document.getElementById("resultArea");

const rollLookup = document.getElementById("rollLookup");
const loadResultBtn = document.getElementById("loadResultBtn");

const MAX_MARK = 100;

document.addEventListener("DOMContentLoaded", () => {
  // Start with one subject row for beginner-friendly UX.
  if (subjectsBody.children.length === 0) {
    addSubjectRow();
  }
});

addSubjectBtn.addEventListener("click", () => addSubjectRow());

studentForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  clearError();

  const payload = buildStudentPayloadFromForm();
  if (!payload) return; // validation failed (error already shown)

  try {
    setBusy(true);
    // Backend expects application/x-www-form-urlencoded for easy parsing in Java.
    const params = new URLSearchParams();
    params.set("name", payload.name);
    params.set("rollNumber", payload.rollNumber);
    params.set("studentClass", payload.studentClass);
    params.set("subjectCount", String(payload.subjects.length));
    payload.subjects.forEach((s, idx) => {
      params.set(`subject${idx}`, s.subject);
      params.set(`mark${idx}`, String(s.mark));
    });

    const res = await fetch("/api/students", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
      body: params.toString()
    });

    const data = await res.json();
    if (!res.ok) {
      showError(data.error || "Failed to save result.");
      return;
    }

    renderStudent(data.student);
  } catch (err) {
    showError("Network error while saving result.");
  } finally {
    setBusy(false);
  }
});

loadResultBtn.addEventListener("click", async () => {
  clearError();
  const roll = (rollLookup.value || "").trim();
  if (!roll) {
    showError("Please enter a roll number.");
    return;
  }

  try {
    setBusy(true);
    const res = await fetch("/api/students/" + encodeURIComponent(roll), { method: "GET" });
    const data = await res.json();
    if (!res.ok) {
      showError(data.error || "Student not found.");
      return;
    }

    renderStudent(data);
  } catch (err) {
    showError("Network error while loading result.");
  } finally {
    setBusy(false);
  }
});

function addSubjectRow(subject = "", mark = "") {
  const tr = document.createElement("tr");

  const tdSubject = document.createElement("td");
  const subjectInput = document.createElement("input");
  subjectInput.type = "text";
  subjectInput.placeholder = "e.g., Mathematics";
  subjectInput.value = subject;
  subjectInput.className = "subject-name";
  tdSubject.appendChild(subjectInput);

  const tdMark = document.createElement("td");
  const markInput = document.createElement("input");
  markInput.type = "number";
  markInput.min = "0";
  markInput.max = String(MAX_MARK);
  markInput.placeholder = "0-100";
  markInput.value = mark;
  markInput.className = "subject-mark";
  tdMark.appendChild(markInput);

  const tdRemove = document.createElement("td");
  const btnRemove = document.createElement("button");
  btnRemove.type = "button";
  btnRemove.textContent = "Remove";
  btnRemove.className = "remove-btn";
  btnRemove.addEventListener("click", () => {
    tr.remove();
  });
  tdRemove.appendChild(btnRemove);

  tr.appendChild(tdSubject);
  tr.appendChild(tdMark);
  tr.appendChild(tdRemove);

  subjectsBody.appendChild(tr);
}

function buildStudentPayloadFromForm() {
  const name = (document.getElementById("name").value || "").trim();
  const rollNumber = (document.getElementById("rollNumber").value || "").trim();
  const studentClass = (document.getElementById("studentClass").value || "").trim();

  if (!name) {
    showError("Student name cannot be empty.");
    return null;
  }
  if (!rollNumber) {
    showError("Roll number cannot be empty.");
    return null;
  }
  if (!studentClass) {
    showError("Class cannot be empty.");
    return null;
  }

  const subjectRows = subjectsBody.querySelectorAll("tr");
  if (subjectRows.length === 0) {
    showError("Please add at least one subject.");
    return null;
  }

  const subjects = [];
  for (const row of subjectRows) {
    const subject = (row.querySelector(".subject-name").value || "").trim();
    const markRaw = (row.querySelector(".subject-mark").value || "").trim();

    if (!subject) {
      showError("Each subject name is required.");
      return null;
    }

    if (markRaw === "") {
      showError(`Mark for "${subject}" cannot be empty.`);
      return null;
    }

    const mark = Number(markRaw);
    if (!Number.isFinite(mark)) {
      showError(`Mark for "${subject}" must be a number.`);
      return null;
    }

    if (mark < 0 || mark > MAX_MARK) {
      showError(`Mark for "${subject}" must be between 0 and ${MAX_MARK}.`);
      return null;
    }

    subjects.push({ subject, mark: Math.trunc(mark) });
  }

  return { name, rollNumber, studentClass, subjects };
}

function renderStudent(student) {
  if (!student) return;

  const grade = student.grade || "N/A";
  const safeName = escapeHtml(student.name || "");
  const safeRoll = escapeHtml(student.rollNumber || "");
  const safeClass = escapeHtml(student.studentClass || "");

  const subjects = Array.isArray(student.subjects) ? student.subjects : [];
  const rowsHtml = subjects
    .map(s => {
      const subj = escapeHtml(s.subject || "");
      const mark = Number.isFinite(s.mark) ? s.mark : "";
      return `<tr><td>${subj}</td><td>${mark}</td></tr>`;
    })
    .join("");

  resultArea.innerHTML = `
    <div class="result-card">
      <div class="result-title"><strong>Student Result</strong></div>

      <div style="color:#334155; font-weight:700; margin-bottom:8px;">
        ${safeName} • Roll: ${safeRoll} • Class: ${safeClass}
      </div>

      <div class="kpis">
        <div class="kpi">
          <div class="label">Total</div>
          <div class="value">${student.total}</div>
        </div>
        <div class="kpi">
          <div class="label">Average</div>
          <div class="value">${formatNumber(student.average)}</div>
        </div>
        <div class="kpi">
          <div class="label">Percentage</div>
          <div class="value">${formatNumber(student.percentage)}%</div>
        </div>
        <div class="kpi">
          <div class="label">Grade</div>
          <div class="value">
            <span class="grade-badge">${escapeHtml(grade)}</span>
          </div>
        </div>
      </div>

      <div class="table-wrap" style="margin-top:14px;">
        <table class="table">
          <thead>
            <tr>
              <th>Subject</th>
              <th>Mark</th>
            </tr>
          </thead>
          <tbody>
            ${rowsHtml}
          </tbody>
        </table>
      </div>
    </div>
  `;
}

function showError(message) {
  errorBox.textContent = message || "Something went wrong.";
  return false;
}

function clearError() {
  errorBox.textContent = "";
}

function setBusy(isBusy) {
  const btnText = isBusy ? "Please wait..." : "Save Result";
  // If user is saving, disable the submit button to prevent duplicates.
  const submitBtn = studentForm.querySelector('button[type="submit"]');
  if (submitBtn) {
    submitBtn.disabled = isBusy;
    submitBtn.textContent = isBusy ? btnText : "Save Result";
  }
}

function formatNumber(value) {
  const n = Number(value);
  if (!Number.isFinite(n)) return "0.00";
  return n.toFixed(2);
}

function escapeHtml(str) {
  return String(str)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll("\"", "&quot;")
    .replaceAll("'", "&#039;");
}

