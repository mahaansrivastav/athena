import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { register } from "../api/auth";

function RegisterPage() {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      await register(name, email, password);
      navigate("/"); // success -> logged in, go to home
    } catch (err) {
      const data = err.response?.data;
      // Validation errors come back as a field->message map; join them for display.
      if (data && typeof data === "object" && !data.error) {
        setError(Object.values(data).join(". "));
      } else {
        setError(data?.error || "Registration failed");
      }
    }
  }

  return (
    <div className="container">
      <h1>Create your Athena account</h1>
      <form onSubmit={handleSubmit} className="card form">
        {error && <p className="error">{error}</p>}
        <label>
          Name
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <label>
          Email
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>
          Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        <button type="submit">Register</button>
      </form>
      <p>
        Already have an account? <Link to="/login">Log in</Link>
      </p>
    </div>
  );
}

export default RegisterPage;
