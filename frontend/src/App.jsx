import { useEffect, useState } from "react";
import { getHealth } from "./api/client";
import "./App.css";

function App() {
  // Three possible states: still checking, connected, or failed.
  const [status, setStatus] = useState("checking");
  const [details, setDetails] = useState(null);

  // useEffect with an empty dependency array runs once when the page loads.
  // We use it to call the backend health endpoint.
  useEffect(() => {
    getHealth()
      .then((data) => {
        setDetails(data);
        setStatus("connected");
      })
      .catch((err) => {
        setDetails({ error: err.message });
        setStatus("failed");
      });
  }, []);

  return (
    <main className="container">
      <h1>Athena</h1>
      <p className="tagline">Your personal Learning Management System</p>

      <section className="card">
        <h2>Backend connection</h2>
        {status === "checking" && <p>Checking connection to the API…</p>}
        {status === "connected" && (
          <p className="ok">
            ✅ Connected — app <strong>{details.app}</strong> is{" "}
            <strong>{details.status}</strong>
            <br />
            <small>server time: {details.time}</small>
          </p>
        )}
        {status === "failed" && (
          <p className="error">
            ❌ Could not reach the backend.
            <br />
            <small>{details.error}</small>
            <br />
            <small>Is the Spring Boot app running on port 8080?</small>
          </p>
        )}
      </section>
    </main>
  );
}

export default App;
