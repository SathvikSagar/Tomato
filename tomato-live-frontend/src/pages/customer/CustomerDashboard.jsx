
import { useEffect, useState } from "react";
import { Utensils, Search, MapPin, LoaderCircle } from "lucide-react";
import { useNavigate } from "react-router-dom";


import api from "../../services/api";
import "./CustomerDashboard.css";

function CustomerDashboard() {
	const navigate = useNavigate();
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchRestaurants = async () => {
      try {
        const response = await api.get("/restaurants");
        setRestaurants(response.data);
      } catch (err) {
        setError("Unable to load restaurants. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchRestaurants();
  }, []);

  return (
    <div className="customer-dashboard">
      <header className="customer-header">
        <div className="customer-logo">
          <Utensils size={24} />
          <span>Tomato Live</span>
        </div>

        <div className="customer-location">
          <MapPin size={17} />
          <span>Discover restaurants</span>
        </div>
      </header>

      <main className="customer-main">
        <section className="customer-welcome">
          <div>
            <p className="welcome-label">GOOD FOOD, GOOD MOOD</p>
            <h1>What are you craving today?</h1>
            <p>Discover restaurants and get your food delivered live.</p>
          </div>
        </section>

        <section className="restaurant-section">
          <h2>Restaurants near you</h2>

          {loading ? (
            <LoaderCircle className="loading-icon" />
          ) : error ? (
            <p className="dashboard-error">{error}</p>
          ) : restaurants.length === 0 ? (
            <p>No active restaurants available yet.</p>
          ) : (
            <div className="restaurant-grid">
              {restaurants.map((restaurant) => (
                <div className="restaurant-card" key={restaurant.id}>
                  <div className="restaurant-placeholder">
                    <Utensils size={35} />
                  </div>
                  <div className="restaurant-info">
                    <h3>{restaurant.name}</h3>
                    <p>
                      <MapPin size={14} />
                      Restaurant #{restaurant.id}
                    </p>
                    <button
                      onClick={() =>
                        window.location.href = `/customer/restaurant/${restaurant.id}`
                      }
					  onClick={() =>
					    navigate(`/customer/restaurant/${restaurant.id}`)
					  }
                    >
                      View Menu
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

export default CustomerDashboard;
