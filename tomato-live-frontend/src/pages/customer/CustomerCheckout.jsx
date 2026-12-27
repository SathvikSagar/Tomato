
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowLeft, MapPin } from "lucide-react";

function CustomerCheckout() {
  const navigate = useNavigate();

  const [address, setAddress] = useState("");
  const [latitude, setLatitude] = useState("");
  const [longitude, setLongitude] = useState("");

  const [error, setError] = useState("");

  const handleContinue = (e) => {
    e.preventDefault();
    setError("");

    if (!address.trim()) {
      setError("Please enter your delivery address.");
      return;
    }

    const lat = Number(latitude);
    const lng = Number(longitude);

    if (
      latitude.trim() === "" ||
      longitude.trim() === "" ||
      !Number.isFinite(lat) ||
      !Number.isFinite(lng) ||
      lat < -90 || lat > 90 ||
      lng < -180 || lng > 180
    ) {
      setError("Please enter valid latitude and longitude.");
      return;
    }

    sessionStorage.setItem(
      "deliveryDetails",
      JSON.stringify({
        deliveryAddress: address.trim(),
        deliveryLatitude: lat,
        deliveryLongitude: lng
      })
    );

    navigate("/customer/confirm-order");
  };

  return (
    <div className="customer-dashboard">
      <main className="customer-main">
        <button onClick={() => navigate("/customer/cart")}>
          <ArrowLeft size={17} /> Back to cart
        </button>

        <h1>
          <MapPin size={25} /> Delivery Details
        </h1>

        <p>Where should we deliver your order?</p>

        <form onSubmit={handleContinue} className="cart-section">
          <label>Delivery Address</label>

          <textarea
            value={address}
            onChange={(e) => setAddress(e.target.value)}
            placeholder="Enter your complete delivery address"
            required
            rows={4}
          />

          <label>Latitude</label>

          <input
            type="number"
            step="any"
            value={latitude}
            onChange={(e) => setLatitude(e.target.value)}
            placeholder="Example: 17.3850"
            required
          />

          <label>Longitude</label>

          <input
            type="number"
            step="any"
            value={longitude}
            onChange={(e) => setLongitude(e.target.value)}
            placeholder="Example: 78.4867"
            required
          />

          {error && (
            <p className="dashboard-error">{error}</p>
          )}

          <button type="submit" className="checkout-button">
            Continue
          </button>
        </form>
      </main>
    </div>
  );
}

export default CustomerCheckout;
