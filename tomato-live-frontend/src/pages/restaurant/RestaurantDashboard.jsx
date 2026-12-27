
import { useEffect, useState, useCallback } from "react";
import { RefreshCw, CheckCircle, Clock, Package, LogOut } from "lucide-react";
import { useNavigate } from "react-router-dom";
import api from "../../services/api";

function RestaurantDashboard() {
  const [orders, setOrders] = useState([]);
  const [filter, setFilter] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(null);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const fetchOrders = useCallback(async () => {
    try {
      setError("");
      const response = await api.get("/restaurant/orders");
      setOrders(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message || "Unable to load restaurant orders."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchOrders();

    const interval = setInterval(fetchOrders, 15000);
    return () => clearInterval(interval);
  }, [fetchOrders]);

  const updateOrder = async (orderId, action) => {
    try {
      setActionLoading(orderId);
      setError("");

      await api.post(`/orders/${orderId}/${action}`);
      await fetchOrders();
    } catch (err) {
      setError(
        err.response?.data?.message || `Unable to ${action} order.`
      );
    } finally {
      setActionLoading(null);
    }
  };

  const filteredOrders =
    filter === "ALL"
      ? orders
      : orders.filter((order) => order.status === filter);

  const count = (status) =>
    orders.filter((order) => order.status === status).length;

  const logout = () => {
    sessionStorage.removeItem("accessToken");
    navigate("/login");
  };

  const statusColor = (status) => {
    const colors = {
      PLACED: "#2563eb",
      ACCEPTED: "#d97706",
      READY: "#16a34a",
      DELIVERED: "#64748b",
      CANCELLED: "#dc2626",
      PICKED_UP: "#7c3aed",
    };
    return colors[status] || "#64748b";
  };

  return (
    <div style={styles.page}>
      <header style={styles.header}>
        <div>
          <h1 style={styles.brand}>Tomato Live</h1>
          <p style={styles.subtitle}>Restaurant Management</p>
        </div>

        <div style={styles.headerActions}>
          <button style={styles.refreshButton} onClick={fetchOrders}>
            <RefreshCw size={16} /> Refresh
          </button>
          <button style={styles.logoutButton} onClick={logout}>
            <LogOut size={16} /> Logout
          </button>
        </div>
      </header>

      <main style={styles.container}>
        <h2 style={styles.heading}>Restaurant Dashboard</h2>
        <p style={styles.description}>
          Manage incoming orders and prepare them for delivery.
        </p>

        <div style={styles.stats}>
          {[
            ["Total Orders", orders.length],
            ["New Orders", count("PLACED")],
            ["Accepted", count("ACCEPTED")],
            ["Ready", count("READY")],
          ].map(([label, value]) => (
            <div key={label} style={styles.statCard}>
              <span style={styles.statLabel}>{label}</span>
              <strong style={styles.statValue}>{value}</strong>
            </div>
          ))}
        </div>

        <div style={styles.filterContainer}>
          {["ALL", "PLACED", "ACCEPTED", "READY", "DELIVERED"].map(
            (status) => (
              <button
                key={status}
                onClick={() => setFilter(status)}
                style={{
                  ...styles.filterButton,
                  ...(filter === status ? styles.activeFilter : {}),
                }}
              >
                {status === "ALL" ? "All Orders" : status}
              </button>
            )
          )}
        </div>

        {error && <div style={styles.error}>{error}</div>}

        {loading ? (
          <p>Loading orders...</p>
        ) : filteredOrders.length === 0 ? (
          <div style={styles.empty}>
            <Package size={40} />
            <h3>No orders found</h3>
            <p>New orders will appear here automatically.</p>
          </div>
        ) : (
          <div style={styles.orderList}>
            {filteredOrders.map((order) => (
              <div key={order.orderId} style={styles.orderCard}>
                <div style={styles.orderHeader}>
                  <div>
                    <h3>Order #{order.orderId}</h3>
                    <small>
                      {new Date(order.createdAt).toLocaleString()}
                    </small>
                  </div>

                  <span
                    style={{
                      ...styles.status,
                      backgroundColor: statusColor(order.status),
                    }}
                  >
                    {order.status}
                  </span>
                </div>

                <div style={styles.address}>
                  <strong>Delivery Address</strong>
                  <p>{order.deliveryAddress}</p>
                </div>

                <div style={styles.items}>
                  <strong>Ordered Items</strong>

                  {order.items.map((item, index) => (
                    <div key={index} style={styles.item}>
                      <span>
                        {item.name} × {item.quantity}
                      </span>
                      <span>
                        ₹{(item.price * item.quantity).toFixed(2)}
                      </span>
                    </div>
                  ))}
                </div>

                <div style={styles.total}>
                  <span>Total Amount</span>
                  <strong>₹{Number(order.total).toFixed(2)}</strong>
                </div>

                <div style={styles.actions}>
                  {order.status === "PLACED" && (
                    <button
                      style={styles.acceptButton}
                      disabled={actionLoading === order.orderId}
                      onClick={() =>
                        updateOrder(order.orderId, "accept")
                      }
                    >
                      <CheckCircle size={16} />
                      {actionLoading === order.orderId
                        ? "Processing..."
                        : "Accept Order"}
                    </button>
                  )}

                  {order.status === "ACCEPTED" && (
                    <button
                      style={styles.readyButton}
                      disabled={actionLoading === order.orderId}
                      onClick={() =>
                        updateOrder(order.orderId, "ready")
                      }
                    >
                      <Clock size={16} />
                      {actionLoading === order.orderId
                        ? "Processing..."
                        : "Mark Ready"}
                    </button>
                  )}

                  {order.status === "READY" && (
                    <p style={styles.readyMessage}>
                      Waiting for rider pickup
                    </p>
                  )}

                  {order.status === "DELIVERED" && (
                    <p style={styles.deliveredMessage}>
                      Order successfully delivered
                    </p>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

const styles = {
  page: {
    minHeight: "100vh",
    background: "#f5f6fa",
    fontFamily: "Arial, sans-serif",
    color: "#202124",
  },
  header: {
    background: "#fff",
    padding: "18px 6%",
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    borderBottom: "1px solid #eee",
  },
  brand: { margin: 0, color: "#e53935", fontSize: 25 },
  subtitle: { margin: "5px 0 0", color: "#777", fontSize: 13 },
  headerActions: { display: "flex", gap: 10 },
  refreshButton: {
    display: "flex",
    alignItems: "center",
    gap: 7,
    padding: "10px 14px",
    border: "1px solid #ddd",
    borderRadius: 8,
    background: "#fff",
    cursor: "pointer",
  },
  logoutButton: {
    display: "flex",
    alignItems: "center",
    gap: 7,
    padding: "10px 14px",
    border: "none",
    borderRadius: 8,
    background: "#fee2e2",
    color: "#b91c1c",
    cursor: "pointer",
  },
  container: { maxWidth: 1100, margin: "35px auto", padding: "0 20px" },
  heading: { marginBottom: 5 },
  description: { color: "#777", marginTop: 5 },
  stats: {
    display: "grid",
    gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))",
    gap: 15,
    margin: "25px 0",
  },
  statCard: {
    background: "#fff",
    padding: 20,
    borderRadius: 12,
    boxShadow: "0 2px 8px #00000008",
  },
  statLabel: { display: "block", color: "#777", fontSize: 13 },
  statValue: { display: "block", fontSize: 27, marginTop: 8 },
  filterContainer: {
    display: "flex",
    gap: 8,
    flexWrap: "wrap",
    marginBottom: 22,
  },
  filterButton: {
    padding: "9px 15px",
    border: "1px solid #ddd",
    borderRadius: 20,
    background: "#fff",
    cursor: "pointer",
  },
  activeFilter: { background: "#e53935", color: "#fff", borderColor: "#e53935" },
  orderList: { display: "grid", gap: 18 },
  orderCard: {
    background: "#fff",
    padding: 22,
    borderRadius: 12,
    boxShadow: "0 2px 8px #00000008",
  },
  orderHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    gap: 10,
  },
  status: {
    color: "#fff",
    padding: "7px 12px",
    borderRadius: 20,
    fontSize: 12,
    fontWeight: "bold",
  },
  address: { marginTop: 18 },
  items: { marginTop: 18 },
  item: {
    display: "flex",
    justifyContent: "space-between",
    padding: "10px 0",
    borderBottom: "1px solid #eee",
  },
  total: {
    display: "flex",
    justifyContent: "space-between",
    marginTop: 18,
    fontSize: 17,
  },
  actions: { marginTop: 20 },
  acceptButton: {
    display: "flex",
    alignItems: "center",
    gap: 8,
    background: "#16a34a",
    color: "#fff",
    padding: "12px 18px",
    border: "none",
    borderRadius: 8,
    cursor: "pointer",
  },
  readyButton: {
    display: "flex",
    alignItems: "center",
    gap: 8,
    background: "#2563eb",
    color: "#fff",
    padding: "12px 18px",
    border: "none",
    borderRadius: 8,
    cursor: "pointer",
  },
  readyMessage: { color: "#2563eb", fontWeight: "bold" },
  deliveredMessage: { color: "#16a34a", fontWeight: "bold" },
  empty: {
    background: "#fff",
    padding: 50,
    textAlign: "center",
    borderRadius: 12,
    color: "#777",
  },
  error: {
    background: "#fee2e2",
    color: "#b91c1c",
    padding: 12,
    borderRadius: 8,
    marginBottom: 15,
  },
};

export default RestaurantDashboard;
