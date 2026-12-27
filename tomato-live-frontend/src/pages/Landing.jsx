
import { Link } from "react-router-dom";
import {
  ShoppingBag,
  MapPin,
  Clock,
  Truck,
  ArrowRight
} from "lucide-react";

function Landing() {
  return (
    <div className="landing">
      <nav className="navbar">
        <h2 className="logo">🍅 Tomato Live</h2>

        <div className="nav-links">
          <a href="#features">Features</a>
          <a href="#about">About</a>
          <Link to="/login" className="login-btn">
            Login
          </Link>
        </div>
      </nav>

      <section className="hero">
        <div className="hero-content">
          <span className="tag">FOOD DELIVERY, REIMAGINED</span>

          <h1>
            Your favourite food,
            <span> delivered live.</span>
          </h1>

          <p>
            Order from your favourite restaurants and track
            every step until your food reaches your doorstep.
          </p>

          <div className="hero-actions">
            <Link to="/register" className="primary-btn">
              Order Now <ArrowRight size={18} />
            </Link>
            <a href="#features" className="secondary-btn">
              Explore
            </a>
          </div>

          <div className="hero-stats">
            <div>
              <h3>Live</h3>
              <p>Order tracking</p>
            </div>
            <div>
              <h3>Fast</h3>
              <p>Rider dispatch</p>
            </div>
            <div>
              <h3>AI</h3>
              <p>Smart support</p>
            </div>
          </div>
        </div>

        <div className="hero-visual">
          <div className="food-circle">🍕</div>
          <div className="floating-card">
            <Truck size={22} />
            <div>
              <strong>Order on the way!</strong>
              <p>Your delivery is being tracked live.</p>
            </div>
          </div>
        </div>
      </section>

      <section className="features" id="features">
        <div className="section-heading">
          <span>WHY TOMATO LIVE?</span>
          <h2>More than just food delivery.</h2>
        </div>

        <div className="feature-grid">
          <div className="feature-card">
            <MapPin />
            <h3>Live Tracking</h3>
            <p>Follow your rider and see real-time delivery updates.</p>
          </div>

          <div className="feature-card">
            <Clock />
            <h3>Smart Dispatch</h3>
            <p>Nearby available riders are matched with your order.</p>
          </div>

          <div className="feature-card">
            <ShoppingBag />
            <h3>Easy Ordering</h3>
            <p>Discover menus and order from your favourite restaurants.</p>
          </div>
        </div>
      </section>

      <footer>
        <h3>🍅 Tomato Live</h3>
        <p>Fresh food. Fast delivery. Live experience.</p>
      </footer>
    </div>
  );
}

export default Landing;
