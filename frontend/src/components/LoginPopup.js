import React, { useState } from "react";
import "./styles.css";

const LoginPopup = ({ title = "Login", role = "waiter", onClose, onLogin }) => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false); // Add loading state

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setIsLoading(true);

    try {
      const response = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          userName: username,
          password,
          requestedRole: role, // Include the role in the API request
        }),
      });

      const data = await response.json();

      if (response.ok) {
        onLogin(data); // Successful login, redirect to the appropriate page
      } else {
        setError(data.message || "Invalid username or password"); // Display error
      }
    } catch (err) {
      setError("Failed to connect to the server");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="popup-overlay">
      <div className="popup-content">
        <h2>{title}</h2> {/* Dynamic title */}
        {error && <p className="error-message">{error}</p>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="username">Username:</label>
            <input
              type="text"
              id="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label htmlFor="password">Password:</label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>
          <div className="form-actions">
            <button
              type="submit"
              className="button"
              disabled={isLoading}
            >
              {isLoading ? "Logging in..." : "Login"}
            </button>
            <button
              type="button"
              className="button cancel"
              onClick={onClose}
            >
              Cancel
            </button>
          </div>
          {role === "waiter" && (
            <div className="login-hint">
              <p>Hint: Use "testwaiter" / "password123" for testing</p>
            </div>
          )}
          {role === "kitchen" && (
            <div className="login-hint">
              <p>Hint: Use "testkitchen" / "password123" for testing</p>
            </div>
          )}
        </form>
      </div>
    </div>
  );
};

export default LoginPopup;