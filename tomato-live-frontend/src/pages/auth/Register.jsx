
import { useState } from "react";
import { Link } from "react-router-dom";
import { useNavigate } from "react-router-dom";
import api from "../../services/api";

function Register() {
  const navigate = useNavigate();

  const [role, setRole] = useState("customer");
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    phone: "",
    restaurantName: "",
    latitude: "",
    longitude: "",
  });

  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    setLoading(true);

    const endpoints = {
      customer: "/auth/register/customer",
      rider: "/auth/register/rider",
      restaurant: "/auth/register/restaurant",
    };

    let payload = {
      name: form.name,
      email: form.email,
      password: form.password,
      phone: form.phone,
    };

    if (role === "restaurant") {
      payload = {
        ...payload,
        restaurantName: form.restaurantName,
        latitude: Number(form.latitude),
        longitude: Number(form.longitude),
      };
    }

    try {
      await api.post(endpoints[role], payload);

      if (role === "customer") {
        setMessage("Registration successful! You can now log in.");
        setTimeout(() => navigate("/login"), 1200);
      } else {
        setMessage(
          "Registration submitted! Your account is pending admin approval."
        );
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Registration failed. Please check your details."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-card register-card" onSubmit={handleSubmit}>
        <Link to="/" className="auth-logo">🍅 Tomato Live</Link>

        <h1>Create account</h1>
        <p>Join Tomato Live today.</p>

        <label>Account Type</label>
        <select value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="customer">Customer</option>
          <option value="rider">Delivery Rider</option>
          <option value="restaurant">Restaurant</option>
        </select>

        <label>Full Name</label>
        <input
          name="name"
          value={form.name}
          onChange={handleChange}
          placeholder="Your full name"
          required
        />

        <label>Email</label>
        <input
          type="email"
          name="email"
          value={form.email}
          onChange={handleChange}
          placeholder="Your email"
          required
        />

        <label>Phone Number</label>
        <input
          type="tel"
          name="phone"
          value={form.phone}
          onChange={handleChange}
          placeholder="e.g. +919876543210"
          required
        />

        <label>Password</label>
        <input
          type="password"
          name="password"
          value={form.password}
          onChange={handleChange}
          placeholder="Minimum 8 characters"
          minLength={8}
          maxLength={role === "customer" ? 72 : 100}
          required
        />

        {role === "restaurant" && (
          <>
            <label>Restaurant Name</label>
            <input
              name="restaurantName"
              value={form.restaurantName}
              onChange={handleChange}
              placeholder="Restaurant name"
              required
            />

            <label>Latitude</label>
            <input
              type="number"
              name="latitude"
              value={form.latitude}
              onChange={handleChange}
              step="any"
              min="-90"
              max="90"
              placeholder="Restaurant latitude"
              required
            />

            <label>Longitude</label>
            <input
              type="number"
              name="longitude"
              value={form.longitude}
              onChange={handleChange}
              step="any"
              min="-180"
              max="180"
              placeholder="Restaurant longitude"
              required
            />
          </>
        )}

        {error && <div className="auth-error">{error}</div>}
        {message && <div className="auth-success">{message}</div>}

        <button className="auth-submit" disabled={loading}>
          {loading ? "Creating account..." : "Create Account"}
        </button>

        <div className="auth-footer">
          Already registered? <Link to="/login">Login</Link>
        </div>
      </form>
    </div>
  );
}

export default Register;
