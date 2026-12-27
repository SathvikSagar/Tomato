
import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";

import {
  MapContainer,
  TileLayer,
  CircleMarker,
  Popup,
  useMap,
  Polyline
} from "react-leaflet";

import {
  ArrowLeft,
  MapPin,
  Radio,
  Truck
} from "lucide-react";

import "leaflet/dist/leaflet.css";
import api from "../../services/api";

// Automatically move map when rider location changes
function MapUpdater({ latitude, longitude }) {
  const map = useMap();

  useEffect(() => {
    map.setView([latitude, longitude], 15, {
      animate: true
    });
  }, [latitude, longitude, map]);

  return null;
}

function CustomerOrderTracking() {
  const { orderId } = useParams();
  const navigate = useNavigate();

  const [destination, setDestination] = useState(null);
  const [tracking, setTracking] = useState(null);

  const [connected, setConnected] = useState(false);
  const [error, setError] = useState("");

  const [routeCoordinates, setRouteCoordinates] = useState([]);
  const [routeDistance, setRouteDistance] = useState(null);
  const [routeDuration, setRouteDuration] = useState(null);
  const [routeError, setRouteError] = useState("");

  // Fetch customer's delivery destination
  useEffect(() => {
    const controller = new AbortController();

    const fetchDestination = async () => {
      try {
        const response = await api.get(
          `/orders/${orderId}/tracking-details`,
          { signal: controller.signal }
        );

        setDestination(response.data);
      } catch (err) {
        if (err.name !== "CanceledError" &&
            err.name !== "AbortError") {
          console.error(
            "Failed to load delivery destination:",
            err
          );
        }
      }
    };

    fetchDestination();

    return () => controller.abort();
  }, [orderId]);

  // Connect to authenticated Server-Sent Events
  useEffect(() => {
    const controller = new AbortController();

    const connectToTracking = async () => {
      try {
        const token = sessionStorage.getItem("accessToken");

        if (!token) {
          setError("Please log in to track your order.");
          return;
        }

        const baseURL = api.defaults.baseURL.replace(/\/$/, "");

        const response = await fetch(
          `${baseURL}/orders/${orderId}/track`,
          {
            method: "GET",
            headers: {
              Authorization: `Bearer ${token}`,
              Accept: "text/event-stream"
            },
            signal: controller.signal
          }
        );

        if (!response.ok) {
          throw new Error(
            `Tracking connection failed (${response.status}).`
          );
        }

        if (!response.body) {
          throw new Error(
            "Your browser does not support live tracking."
          );
        }

        setConnected(true);
        setError("");

        const reader = response.body.getReader();
        const decoder = new TextDecoder();

        let buffer = "";

        while (true) {
          const { value, done } = await reader.read();

          if (done) break;

          buffer += decoder.decode(value, { stream: true });
          buffer = buffer.replace(/\r\n/g, "\n");

          const events = buffer.split("\n\n");
          buffer = events.pop() || "";

          for (const eventText of events) {
            const dataLines = eventText
              .split("\n")
              .filter(line => line.startsWith("data:"))
              .map(line => line.slice(5).trim());

            if (!dataLines.length) continue;

            try {
              const data = JSON.parse(dataLines.join("\n"));
              setTracking(data);
            } catch {
              setTracking({
                message: dataLines.join("\n")
              });
            }
          }
        }

        setConnected(false);

      } catch (err) {
        if (err.name !== "AbortError") {
          setConnected(false);
          setError(
            err.message ||
            "Unable to connect to live tracking."
          );
        }
      }
    };

    connectToTracking();

    return () => controller.abort();
  }, [orderId]);

  // Read values from the latest tracking update
  const getValue = (...keys) => {
    for (const key of keys) {
      if (
        tracking?.[key] !== undefined &&
        tracking?.[key] !== null
      ) {
        return tracking[key];
      }
    }

    return null;
  };

  const status = getValue(
    "orderStatus",
    "status",
    "newStatus"
  );

  const latitude = getValue(
    "latitude",
    "riderLatitude"
  );

  const longitude = getValue(
    "longitude",
    "riderLongitude"
  );

  const eta = getValue(
    "etaMinutes",
    "eta",
    "estimatedMinutes",
    "estimatedDeliveryTime"
  );

  const hasLocation =
    latitude !== null &&
    longitude !== null &&
    Number.isFinite(Number(latitude)) &&
    Number.isFinite(Number(longitude)) &&
    Math.abs(Number(latitude)) <= 90 &&
    Math.abs(Number(longitude)) <= 180;

  const destinationLat = destination?.deliveryLatitude;
  const destinationLon = destination?.deliveryLongitude;

  const hasDestination =
    destinationLat !== null &&
    destinationLat !== undefined &&
    destinationLon !== null &&
    destinationLon !== undefined &&
    Number.isFinite(Number(destinationLat)) &&
    Number.isFinite(Number(destinationLon)) &&
    Math.abs(Number(destinationLat)) <= 90 &&
    Math.abs(Number(destinationLon)) <= 180;

  // Automatically recalculate route when rider GPS changes
  useEffect(() => {
    if (!hasLocation || !hasDestination) {
      setRouteCoordinates([]);
      return;
    }

    const riderLat = Number(latitude);
    const riderLon = Number(longitude);
    const destLat = Number(destinationLat);
    const destLon = Number(destinationLon);

    const controller = new AbortController();

    // Small debounce to avoid unnecessary route requests
    const timer = setTimeout(async () => {
      try {
        setRouteError("");

        const url =
          `https://router.project-osrm.org/route/v1/driving/` +
          `${riderLon},${riderLat};${destLon},${destLat}` +
          `?overview=full&geometries=geojson`;

        const response = await fetch(url, {
          signal: controller.signal
        });

        if (!response.ok) {
          throw new Error("Route service unavailable");
        }

        const data = await response.json();

        if (
          data.code !== "Ok" ||
          !data.routes ||
          !data.routes.length
        ) {
          throw new Error("No driving route found");
        }

        const route = data.routes[0];

        const coordinates =
          route.geometry.coordinates.map(
            ([lon, lat]) => [lat, lon]
          );

        setRouteCoordinates(coordinates);

        setRouteDistance(
          (route.distance / 1000).toFixed(2)
        );

        setRouteDuration(
          Math.ceil(route.duration / 60)
        );

      } catch (err) {
        if (err.name !== "AbortError") {
          setRouteError(err.message);
        }
      }
    }, 500);

    return () => {
      clearTimeout(timer);
      controller.abort();
    };

  }, [
    latitude,
    longitude,
    destinationLat,
    destinationLon,
    hasLocation,
    hasDestination
  ]);

  return (
    <div className="customer-dashboard">
      <main className="customer-main">

        <button onClick={() => navigate("/customer/dashboard")}>
          <ArrowLeft size={17} /> Dashboard
        </button>

        <h1>Track Your Order</h1>
        <h3>Order #{orderId}</h3>

        <section className="cart-section">

          {/* Connection status */}
          <div style={{
            display: "flex",
            gap: 10,
            alignItems: "center"
          }}>
            <Radio color={connected ? "green" : "gray"} />

            <strong>
              {connected
                ? "Live tracking connected"
                : "Connecting to tracking..."}
            </strong>
          </div>

          {error && (
            <p className="dashboard-error">{error}</p>
          )}

          {/* Order status */}
          <h2>
            <Truck size={20} /> Delivery Status
          </h2>

          <h3>{status || "Waiting for rider update"}</h3>

          {eta !== null && (
            <p>Estimated delivery: {eta} minutes</p>
          )}

          {/* Live map */}
          {hasLocation ? (
            <>
              <h2>
                <MapPin size={20} /> Live Delivery Map
              </h2>

              <div style={{
                width: "100%",
                height: "420px",
                borderRadius: "12px",
                overflow: "hidden",
                marginTop: "15px"
              }}>

                <MapContainer
                  center={[
                    Number(latitude),
                    Number(longitude)
                  ]}
                  zoom={15}
                  style={{
                    height: "100%",
                    width: "100%"
                  }}
                >

                  <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                  />

                  {/* Follow rider */}
                  <MapUpdater
                    latitude={Number(latitude)}
                    longitude={Number(longitude)}
                  />

                  {/* Rider marker */}
                  <CircleMarker
                    center={[
                      Number(latitude),
                      Number(longitude)
                    ]}
                    radius={11}
                    pathOptions={{
                      color: "#ffffff",
                      weight: 3,
                      fillColor: "#2563eb",
                      fillOpacity: 1
                    }}
                  >
                    <Popup>
                      <strong>Delivery Rider</strong>
                      <br />
                      Order #{orderId}
                    </Popup>
                  </CircleMarker>

                  {/* Customer destination marker */}
                  {hasDestination && (
                    <CircleMarker
                      center={[
                        Number(destinationLat),
                        Number(destinationLon)
                      ]}
                      radius={11}
                      pathOptions={{
                        color: "#ffffff",
                        weight: 3,
                        fillColor: "#16a34a",
                        fillOpacity: 1
                      }}
                    >
                      <Popup>
                        <strong>Delivery Destination</strong>
                        <br />
                        {destination.deliveryAddress}
                      </Popup>
                    </CircleMarker>
                  )}

                  {/* Road-following route */}
                  {routeCoordinates.length > 0 && (
                    <Polyline
                      positions={routeCoordinates}
                      pathOptions={{
                        color: "#2563eb",
                        weight: 6,
                        opacity: 0.8
                      }}
                    />
                  )}

                </MapContainer>
              </div>

              {/* Map legend */}
              <div style={{ marginTop: "12px" }}>
                <p>🔵 Rider location</p>
                <p>🟢 Delivery destination</p>
                <p>🔷 Driving route</p>

                {destination && (
                  <p>
                    Destination: {destination.deliveryAddress}
                  </p>
                )}
              </div>

              {/* Route information */}
              {routeCoordinates.length > 0 && (
                <div className="route-info">
                  <h3>Delivery Route</h3>

                  <p>
                    Distance: {routeDistance} km
                  </p>

                  <p>
                    Estimated road travel time: {routeDuration} minutes
                  </p>

                  <p>
                    <Radio color="green" size={15} />
                    Route updates automatically with rider GPS.
                  </p>
                </div>
              )}

              {routeError && (
                <p className="dashboard-error">
                  {routeError}. The next rider location update
                  will trigger another route request.
                </p>
              )}

            </>
          ) : (
            <p>Waiting for the rider's GPS location...</p>
          )}

          {!hasDestination && (
            <p>Loading delivery destination...</p>
          )}

          {/* Latest tracking data */}
          {tracking?.message && (
            <p>{tracking.message}</p>
          )}

          {tracking && (
            <details>
              <summary>Latest tracking update</summary>

              <pre style={{
                whiteSpace: "pre-wrap",
                overflowWrap: "anywhere"
              }}>
                {JSON.stringify(tracking, null, 2)}
              </pre>
            </details>
          )}

        </section>
      </main>
    </div>
  );
}

export default CustomerOrderTracking;
