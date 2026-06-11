import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getMe, clearToken } from "../api/auth";

function HomePage() {
  const [user, setUser] = useState(null);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  // On load, ask the backend who we are (proves the token works).
  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setError("Could not load your profile."));
  }, []);

  function handleLogout() {
    clearToken();
    navigate("/login");
  }

  return (
    <div className="container">
      <h1>Athena</h1>
      <p className="tagline">Your personal Learning Management System</p>

      <section className="card">
        {error && <p className="error">{error}</p>}
        {user ? (
          <p className="ok">
            ✅ Logged in as <strong>{user.name}</strong> ({user.email})
          </p>
        ) : (
          !error && <p>Loading your profile…</p>
        )}
        <button type="button" onClick={handleLogout}>
          Log out
        </button>
      </section>

      <p>
        <small>Content and quizzes arrive in Phase 4 and Phase 5.</small>
      </p>
    </div>
  );
}

export default HomePage;
