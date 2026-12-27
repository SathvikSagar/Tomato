
import { useEffect, useState, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  Polyline,
  useMap
} from "react-leaflet";
import {
  Bike,
  MapPin,
  Navigation,
  Package,
  Clock,
  CheckCircle,
  LogOut,
  RefreshCw,
  User,
  Radio,
  Truck,
  IndianRupee,
  LocateFixed
} from "lucide-react";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import "./RiderDashboard.css";
import api from "../../services/api";

// Fix default Leaflet marker icons
delete L.Icon.Default.prototype._getIconUrl;

L.Icon.Default.mergeOptions({
  iconRetinaUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png",
  iconUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png"
});

// Automatically adjust map when rider or destination moves
function MapUpdater({ riderLocation, destination }) {
  const map = useMap();

  useEffect(() => {
    if (!riderLocation || !destination) return;

    const bounds = L.latLngBounds([
      [riderLocation.latitude, riderLocation.longitude],
      [destination.latitude, destination.longitude]
    ]);

    map.fitBounds(bounds, { padding: [50, 50] });
  }, [
    map,
    riderLocation?.latitude,
    riderLocation?.longitude,
    destination?.latitude,
    destination?.longitude
  ]);

  return null;
}

export default function RiderDashboard() {
  const navigate = useNavigate();

  const [rider, setRider] = useState(null);
  const [offers, setOffers] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");
  const [locationStatus, setLocationStatus] =
    useState("Waiting for GPS...");
  const [busyOrder, setBusyOrder] = useState(null);

  const [riderLocation, setRiderLocation] = useState(null);
  const [routeCoordinates, setRouteCoordinates] = useState([]);
  const [routeInfo, setRouteInfo] = useState(null);
  const [routeStatus, setRouteStatus] = useState("");

  const loadDashboard = useCallback(async () => {
    try {
      setError("");

      const riderResponse = await api.get("/riders/me");
      const riderData = riderResponse.data;

      setRider(riderData);

      const [offersResponse, deliveriesResponse] = await Promise.all([
        api.get(`/riders/${riderData.riderId}/offers`),
        api.get("/riders/me/active-deliveries")
      ]);

      setOffers(offersResponse.data.offers || []);
      setDeliveries(deliveriesResponse.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message || "Unable to load dashboard."
      );
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    loadDashboard();

    const interval = setInterval(loadDashboard, 15000);
    return () => clearInterval(interval);
  }, [loadDashboard]);

  // Update rider GPS location every 15 seconds
  useEffect(() => {
    if (!rider?.riderId) return;

    if (!navigator.geolocation) {
      setLocationStatus("Geolocation not supported");
      return;
    }

    const updateLocation = () => {
      navigator.geolocation.getCurrentPosition(
        async (position) => {
          const latitude = position.coords.latitude;
          const longitude = position.coords.longitude;

          setRiderLocation({ latitude, longitude });

          try {
            await api.post(`/riders/${rider.riderId}/location`, {
              latitude,
              longitude
            });

            setLocationStatus("Location updated");
          } catch (err) {
            console.error(err);
            setLocationStatus("Location update failed");
          }
        },
        () => {
          setLocationStatus("Allow browser location permission");
        },
        {
          enableHighAccuracy: true,
          maximumAge: 10000,
          timeout: 15000
        }
      );
    };

    updateLocation();

    const interval = setInterval(updateLocation, 15000);
    return () => clearInterval(interval);
  }, [rider?.riderId]);

  const activeDelivery = deliveries[0];

  const destination =
    activeDelivery?.deliveryLatitude != null &&
    activeDelivery?.deliveryLongitude != null
      ? {
          latitude: activeDelivery.deliveryLatitude,
          longitude: activeDelivery.deliveryLongitude
        }
      : null;

  // Calculate road route using OSRM

  useEffect(() => {
    if (!riderLocation || !destination) {
      setRouteCoordinates([]);
      setRouteInfo(null);
      setRouteStatus("");
      return;
    }

    const controller = new AbortController();

    const timer = setTimeout(async () => {
      try {
        setRouteStatus("Finding road route...");

        const start = `${riderLocation.longitude},${riderLocation.latitude}`;
        const end = `${destination.longitude},${destination.latitude}`;

        const url =
          `https://router.project-osrm.org/route/v1/driving/` +
          `${start};${end}?overview=full&geometries=geojson`;

        const response = await fetch(url, {
          signal: controller.signal
        });

        if (!response.ok) {
          throw new Error(`OSRM HTTP error: ${response.status}`);
        }

        const data = await response.json();

        if (data.code !== "Ok" || !data.routes?.length) {
          throw new Error(data.message || "No route found");
        }

        const route = data.routes[0];

        const coordinates = route.geometry.coordinates.map(
          ([longitude, latitude]) => [latitude, longitude]
        );

        if (coordinates.length < 2) {
          throw new Error("Invalid route coordinates");
        }

        setRouteCoordinates(coordinates);

        setRouteInfo({
          distance: (route.distance / 1000).toFixed(2),
          duration: Math.ceil(route.duration / 60)
        });

        setRouteStatus("");

      } catch (err) {
        if (err.name !== "AbortError") {
          console.error("OSRM route error:", err);
          setRouteStatus(err.message || "Unable to calculate route.");
          setRouteCoordinates([]);
          setRouteInfo(null);
        }
      }
    }, 500);

    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [
    riderLocation?.latitude,
    riderLocation?.longitude,
    destination?.latitude,
    destination?.longitude
  ]);

  const acceptOffer = async (offerId) => {
    try {
      setBusyOrder(offerId);
      setError("");

      await api.post(
        `/riders/${rider.riderId}/offers/${offerId}/accept`
      );

      await loadDashboard();
    } catch (err) {
      setError(
        err.response?.data?.message || "Could not accept offer."
      );
    } finally {
      setBusyOrder(null);
    }
  };

  const updateDelivery = async (orderId, action) => {
    try {
      setBusyOrder(orderId);
      setError("");

      await api.post(
        `/riders/${rider.riderId}/orders/${orderId}/${action}`
      );

      await loadDashboard();
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Could not ${action} order.`
      );
    } finally {
      setBusyOrder(null);
    }
  };

  const logout = () => {
    sessionStorage.removeItem("accessToken");
    sessionStorage.removeItem("user");
    navigate("/login");
  };

  const handleRefresh = async () => {
    setRefreshing(true);
    await loadDashboard();
  };

  if (loading) {
    return (
      <div className="rider-loading">
        <div className="rider-spinner" />
        <p>Preparing your dashboard...</p>
      </div>
    );
  }

  return (
    <div className="rider-dashboard">

      {/* HEADER */}
      <header className="rider-header">
        <div className="rider-brand">
          <div className="rider-brand-icon">
            <Bike size={25} />
          </div>
          <div>
            <h2>Tomato<span>Live</span></h2>
            <p>Delivery Partner Portal</p>
          </div>
        </div>

        <div className="rider-header-actions">
          <button
            className="rider-refresh-btn"
            onClick={handleRefresh}
            disabled={refreshing}
          >
            <RefreshCw
              size={17}
              className={refreshing ? "rider-spinning" : ""}
            />
            Refresh
          </button>

          <button className="rider-logout-btn" onClick={logout}>
            <LogOut size={17} />
            Logout
          </button>
        </div>
      </header>

      <main className="rider-main">

        {/* WELCOME */}
        <section className="rider-welcome">
          <div>
            <span className="rider-eyebrow">RIDER WORKSPACE</span>
            <h1>Welcome back, {rider?.name || "Delivery Partner"}!</h1>
            <p>Manage your deliveries and track your journey.</p>
          </div>

          <div className="rider-live-indicator">
            <span />
            Live Dashboard
          </div>
        </section>

        {error && (
          <div className="rider-error">
            {error}
          </div>
        )}

        {/* STATS */}
        <section className="rider-stats">
          <div className="rider-stat-card">
            <div className="rider-stat-icon red">
              <Package size={22} />
            </div>
            <div>
              <p>Active Deliveries</p>
              <h2>{deliveries.length}</h2>
            </div>
          </div>

          <div className="rider-stat-card">
            <div className="rider-stat-icon orange">
              <Radio size={22} />
            </div>
            <div>
              <p>Available Offers</p>
              <h2>{offers.length}</h2>
            </div>
          </div>

          <div className="rider-stat-card">
            <div className="rider-stat-icon green">
              <CheckCircle size={22} />
            </div>
            <div>
              <p>Availability</p>
              <h2 className="rider-stat-text">
                {rider?.available ? "Available" : "Unavailable"}
              </h2>
            </div>
          </div>

          <div className="rider-stat-card">
            <div className="rider-stat-icon blue">
              <LocateFixed size={22} />
            </div>
            <div>
              <p>GPS Status</p>
              <h2 className="rider-stat-text">
                {riderLocation ? "Connected" : "Waiting"}
              </h2>
            </div>
          </div>
        </section>

        {/* RIDER PROFILE */}
        <section className="rider-profile-card">
          <div className="rider-profile-avatar">
            <User size={27} />
          </div>

          <div className="rider-profile-details">
            <h3>{rider?.name || "Delivery Partner"}</h3>
            <p>Rider ID: {rider?.riderId}</p>
          </div>

          <div className="rider-profile-capacity">
            <span>Delivery Capacity</span>
            <strong>{rider?.capacity ?? "—"}</strong>
          </div>

          <div className="rider-gps-status">
            <span className={riderLocation ? "online" : "offline"} />
            <div>
              <strong>GPS Tracking</strong>
              <small>{locationStatus}</small>
            </div>
          </div>
        </section>

        {/* ACTIVE DELIVERIES */}
        <section className="rider-section">
          <div className="rider-section-heading">
            <div>
              <span className="rider-eyebrow">YOUR CURRENT TASKS</span>
              <h2>Active Deliveries</h2>
            </div>
            <span className="rider-count">{deliveries.length} active</span>
          </div>

          {deliveries.length === 0 ? (
            <div className="rider-empty">
              <div className="rider-empty-icon">
                <Truck size={30} />
              </div>
              <h3>No active deliveries</h3>
              <p>New delivery assignments will appear here.</p>
            </div>
          ) : (
            <div className="rider-delivery-grid">
              {deliveries.map((delivery) => (
                <div className="rider-delivery-card" key={delivery.orderId}>
                  <div className="rider-delivery-top">
                    <div>
                      <span className="rider-card-label">ORDER</span>
                      <h3>#{delivery.orderId}</h3>
                    </div>
                    <span className={`rider-status status-${delivery.orderStatus?.toLowerCase()}`}>
                      {delivery.orderStatus?.replace("_", " ")}
                    </span>
                  </div>

                  <div className="rider-delivery-info">
                    <div>
                      <MapPin size={17} />
                      <span>{delivery.deliveryAddress}</span>
                    </div>
                    <div>
                      <IndianRupee size={17} />
                      <span>₹{delivery.total}</span>
                    </div>
                  </div>

                  {delivery.orderStatus === "READY" && (
                    <button
                      className="rider-primary-btn"
                      disabled={busyOrder === delivery.orderId}
                      onClick={() =>
                        updateDelivery(delivery.orderId, "pickup")
                      }
                    >
                      {busyOrder === delivery.orderId
                        ? "Processing..."
                        : "Pick Up Order"}
                    </button>
                  )}

                  {delivery.orderStatus === "PICKED_UP" && (
                    <button
                      className="rider-primary-btn delivered-btn"
                      disabled={busyOrder === delivery.orderId}
                      onClick={() =>
                        updateDelivery(delivery.orderId, "deliver")
                      }
                    >
                      {busyOrder === delivery.orderId
                        ? "Processing..."
                        : "Mark as Delivered"}
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>

        {/* LIVE MAP */}
        <section className="rider-section">
          <div className="rider-section-heading">
            <div>
              <span className="rider-eyebrow">REAL-TIME NAVIGATION</span>
              <h2>Live Delivery Tracking</h2>
            </div>
            <span className="rider-map-live">
              <span /> LIVE GPS
            </span>
          </div>

          {!activeDelivery ? (
            <div className="rider-empty">
              <div className="rider-empty-icon">
                <Navigation size={30} />
              </div>
              <h3>Navigation will appear here</h3>
              <p>Accept a delivery to view the customer destination and route.</p>
            </div>
          ) : (
            <div className="rider-map-card">
              <div className="rider-map-toolbar">
                <div>
                  <span>DELIVERING ORDER</span>
                  <h3>#{activeDelivery.orderId}</h3>
                </div>
                <div className="rider-map-destination">
                  <MapPin size={18} />
                  <span>{activeDelivery.deliveryAddress}</span>
                </div>
              </div>

              {routeInfo && (
                <div className="rider-route-stats">
                  <div>
                    <Navigation size={20} />
                    <div>
                      <small>Distance</small>
                      <strong>{routeInfo.distance} km</strong>
                    </div>
                  </div>

                  <div>
                    <Clock size={20} />
                    <div>
                      <small>Estimated travel time</small>
                      <strong>{routeInfo.duration} min</strong>
                    </div>
                  </div>
                </div>
              )}

              {routeStatus && (
                <p className="rider-route-message">{routeStatus}</p>
              )}

              {!riderLocation && (
                <p className="rider-route-message">
                  Waiting for your current GPS location...
                </p>
              )}

              {riderLocation && !destination && (
                <p className="rider-route-message">
                  Delivery destination coordinates unavailable.
                </p>
              )}

              {riderLocation && destination && (
                <MapContainer
                  center={[
                    riderLocation.latitude,
                    riderLocation.longitude
                  ]}
                  zoom={14}
                  className="rider-map"
                >
                  <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                  />

                  <MapUpdater
                    riderLocation={riderLocation}
                    destination={destination}
                  />

                  <Marker
                    position={[
                      riderLocation.latitude,
                      riderLocation.longitude
                    ]}
                  >
                    <Popup>Your Current Location</Popup>
                  </Marker>

                  <Marker
                    position={[
                      destination.latitude,
                      destination.longitude
                    ]}
                  >
                    <Popup>
                      Customer Destination: {activeDelivery.deliveryAddress}
                    </Popup>
                  </Marker>

                  {routeCoordinates.length > 0 && (
                    <Polyline
                      positions={routeCoordinates}
                      pathOptions={{
                        color: "#e23744",
                        weight: 5
                      }}
                    />
                  )}
                </MapContainer>
              )}
            </div>
          )}
        </section>

        {/* AVAILABLE OFFERS */}
        <section className="rider-section">
          <div className="rider-section-heading">
            <div>
              <span className="rider-eyebrow">NEW OPPORTUNITIES</span>
              <h2>Available Delivery Offers</h2>
            </div>
            <span className="rider-count">{offers.length} offers</span>
          </div>

          {offers.length === 0 ? (
            <div className="rider-empty">
              <div className="rider-empty-icon">
                <Bike size={30} />
              </div>
              <h3>No delivery offers right now</h3>
              <p>Stay online. New orders will appear automatically.</p>
            </div>
          ) : (
            <div className="rider-offer-grid">
              {offers.map((offer) => (
                <div className="rider-offer-card" key={offer.offerId}>
                  <div className="rider-offer-icon">
                    <Package size={23} />
                  </div>

                  <div className="rider-offer-details">
                    <span>DELIVERY REQUEST</span>
                    <h3>Order #{offer.orderId}</h3>
                    <small>Offer ID: {offer.offerId}</small>
                  </div>

                  <button
                    className="rider-primary-btn"
                    disabled={busyOrder === offer.offerId}
                    onClick={() => acceptOffer(offer.offerId)}
                  >
                    {busyOrder === offer.offerId
                      ? "Accepting..."
                      : "Accept Delivery"}
                  </button>
                </div>
              ))}
            </div>
          )}
        </section>

        <footer className="rider-footer">
          <Bike size={17} />
          <span>Tomato Live · Rider Portal</span>
          <span>Drive safe. Deliver fresh.</span>
        </footer>

      </main>
    </div>
  );
}
