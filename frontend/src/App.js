import React, { useEffect, useState } from "react";
import axios from "axios";
import "./App.css";

function App() {
  const [jobDesc, setJobDesc] = useState("");
  const [file, setFile] = useState(null);
  const [result, setResult] = useState(null);
  const [rawResult, setRawResult] = useState("");
  const [health, setHealth] = useState("checking...");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    const pollHealth = async () => {
      try {
        const res = await axios.get("http://localhost:8080/resume-screening/api/health");
        const mysql = res.data?.mysql || "unknown";
        const mysqlError = res.data?.mysql_error ? ` | reason: ${res.data.mysql_error}` : "";
        setHealth(`backend: online | mysql: ${mysql}${mysqlError}`);
      } catch (e) {
        setHealth("backend: offline");
      }
    };

    pollHealth();
    const id = setInterval(pollHealth, 5000);
    return () => clearInterval(id);
  }, []);

  const handleSubmit = async () => {
    if (!jobDesc || !file) {
      setErrorMessage("Enter job description and upload resume.");
      return;
    }

    setErrorMessage("");
    setIsSubmitting(true);

    const formData = new FormData();
    formData.append("resume", file);
    formData.append("jobDescription", jobDesc);

    try {
      const res = await axios.post(
        "http://localhost:8080/resume-screening/api/analyze",
        formData
      );
      setResult(res.data);
      setRawResult(JSON.stringify(res.data, null, 2));
    } catch (err) {
      console.error(err);
      const backendMessage = err.response?.data?.error;
      setErrorMessage(backendMessage || "Error connecting to backend.");
    } finally {
      setIsSubmitting(false);
    }
  };

  const healthClass = health.includes("offline")
    ? "health-badge health-offline"
    : health.includes("mysql: connected")
      ? "health-badge health-online"
      : "health-badge health-warn";

  return (
    <div className="page-shell">
      <div className="ambient-bg" />
      <main className="app-card">
        <header className="app-header">
          <h1>AI Resume Screener</h1>
          <p>Upload a resume, paste a role description, and get instant fit analysis.</p>
          <span className={healthClass}>{health}</span>
        </header>

        <section className="form-grid">
          <label className="field-label" htmlFor="jobDescription">Job Description</label>
          <textarea
            id="jobDescription"
            className="job-textarea"
            placeholder="Paste job description here..."
            value={jobDesc}
            onChange={(e) => setJobDesc(e.target.value)}
          />

          <div className="upload-row">
            <label className="file-input-wrap">
              <span>{file ? file.name : "Choose Resume (PDF)"}</span>
              <input
                type="file"
                accept=".pdf"
                onChange={(e) => setFile(e.target.files[0] || null)}
              />
            </label>

            <button
              className="analyze-btn"
              onClick={handleSubmit}
              disabled={isSubmitting}
            >
              {isSubmitting ? "Analyzing..." : "Analyze Resume"}
            </button>
          </div>

          {errorMessage && <p className="error-text">{errorMessage}</p>}
        </section>

        <section className="result-panel">
          <h2>Screening Result</h2>
          {result ? (
            <>
              <div className="score-row">
                <div className="score-pill">Score: {result.score ?? "-"}%</div>
                <div className="score-pill">Fit: {result.fit_level || "n/a"}</div>
                <div className="score-pill">Coverage: {result.keyword_coverage ?? "-"}%</div>
              </div>

              <div className="result-grid">
                <div className="result-box">
                  <h3>Matched Skills</h3>
                  <ul>
                    {(result.matched_skills || []).map((item) => (
                      <li key={`match-${item}`}>{item}</li>
                    ))}
                    {(!result.matched_skills || result.matched_skills.length === 0) && <li>None detected</li>}
                  </ul>
                </div>
                <div className="result-box">
                  <h3>Missing Skills</h3>
                  <ul>
                    {(result.missing_skills || []).map((item) => (
                      <li key={`missing-${item}`}>{item}</li>
                    ))}
                    {(!result.missing_skills || result.missing_skills.length === 0) && <li>No critical gaps</li>}
                  </ul>
                </div>
              </div>

              <div className="summary-box">
                <h3>Summary</h3>
                <p>{result.summary || "No summary provided."}</p>
                <h3>Recommendations</h3>
                <ul>
                  {(result.recommendations || []).map((item, idx) => (
                    <li key={`rec-${idx}`}>{item}</li>
                  ))}
                  {(!result.recommendations || result.recommendations.length === 0) && <li>No recommendations.</li>}
                </ul>
              </div>

              <details className="raw-json">
                <summary>View Raw JSON</summary>
                <pre>{rawResult}</pre>
              </details>
            </>
          ) : (
            <p className="placeholder-text">No result yet. Submit a resume to see analysis.</p>
          )}
        </section>
      </main>
    </div>
  );
}

export default App;