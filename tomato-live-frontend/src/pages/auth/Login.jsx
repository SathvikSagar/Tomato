
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Mail, Lock } from "lucide-react";
import api from "../../services/api";

function Login() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    email: "",
    password: "",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await api.post("/auth/login", form);
      const data = response.data;

      sessionStorage.setItem("accessToken", data.accessToken);
      sessionStorage.setItem("user", JSON.stringify({
        userId: data.userId,
        email: data.email,
        role: data.role,
        accountStatus: data.accountStatus,
      }));

      if (data.accountStatus !== "ACTIVE") {
        sessionStorage.removeItem("accessToken");
        sessionStorage.removeItem("user");
        setError("Your account is awaiting admin approval.");
        return;
      }


	  switch (data.role) {
	    case "CUSTOMER":
	      navigate("/customer/dashboard");
	      break;

	    case "RESTAURANT":
	      navigate("/restaurant/dashboard");
	      break;

	    case "RIDER":
	      navigate("/rider/dashboard");
	      break;

	    case "ADMIN":
	      navigate("/admin");
	      break;

	    default:
	      setError("Unknown account role.");
	  }

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Login failed. Check your email and password."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-card" onSubmit={handleSubmit}>
        <Link to="/" className="auth-logo">🍅 Tomato Live</Link>

        <h1>Welcome back!</h1>
        <p>Login to continue your Tomato Live experience.</p>

        {error && <div className="auth-error">{error}</div>}

        <label>Email Address</label>
        <div className="auth-input">
          <Mail size={18} />
          <input
            type="email"
            name="email"
            placeholder="Enter your email"
            value={form.email}
            onChange={handleChange}
            required
          />
        </div>

        <label>Password</label>
        <div className="auth-input">
          <Lock size={18} />
          <input
            type="password"
            name="password"
            placeholder="Enter your password"
            value={form.password}
            onChange={handleChange}
            required
          />
        </div>

        <button className="auth-submit" disabled={loading}>
          {loading ? "Logging in..." : "Login"}
        </button>

        <div className="auth-footer">
          Don't have an account? <Link to="/register">Register</Link>
        </div>
      </form>
    </div>
  );
}

export default Login;
