
import { useState } from "react";
import "./AdminDashboard.css";
import AdminApprovals from "./AdminApprovals";
const menuItems = [
  { id: "overview", label: "Overview", icon: "📊" },
  { id: "orders", label: "Orders", icon: "📦" },
  { id: "customers", label: "Customers", icon: "👥" },
  { id: "restaurants", label: "Restaurants", icon: "🍽️" },
  { id: "riders", label: "Riders", icon: "🛵" },
  { id: "approvals", label: "Approvals", icon: "✅" },
];

function AdminDashboard() {
  const [activeTab, setActiveTab] = useState("overview");

  const stats = [
    { label: "Total Orders", value: "—", icon: "📦" },
    { label: "Total Customers", value: "—", icon: "👥" },
    { label: "Restaurants", value: "—", icon: "🍽️" },
    { label: "Active Riders", value: "—", icon: "🛵" },
  ];

  return (
    <div className="admin-container">
      <aside className="admin-sidebar">
        <h2 className="admin-logo">🍅 Tomato Live</h2>
        <p className="admin-role">ADMIN PANEL</p>

        <nav>
          {menuItems.map((item) => (
            <button
              key={item.id}
              className={`admin-nav-item ${
                activeTab === item.id ? "active" : ""
              }`}
              onClick={() => setActiveTab(item.id)}
            >
              <span>{item.icon}</span>
              {item.label}
            </button>
          ))}
        </nav>

        <button
          className="admin-logout"
          onClick={() => {
            sessionStorage.removeItem("accessToken");
            window.location.href = "/login";
          }}
        >
          ↪ Logout
        </button>
      </aside>

      <main className="admin-main">
        <header className="admin-header">
          <div>
		  {activeTab === "approvals" && <AdminApprovals />}
            <h1>
              {activeTab === "overview"
                ? "Dashboard Overview"
                : menuItems.find((item) => item.id === activeTab)?.label}
            </h1>
            <p>Manage your Tomato Live platform</p>
          </div>
          <div className="admin-profile">
            <span>Administrator</span>
            <span className="admin-avatar">A</span>
          </div>
        </header>

        {activeTab === "overview" && (
          <>
            <section className="admin-stats">
              {stats.map((stat) => (
                <div className="admin-stat-card" key={stat.label}>
                  <span className="stat-icon">{stat.icon}</span>
                  <p>{stat.label}</p>
                  <h2>{stat.value}</h2>
                </div>
              ))}
            </section>

            <section className="admin-content-card">
              <h2>Platform Management</h2>
              <p>
                Monitor orders, customers, restaurants and delivery riders
                from one place.
              </p>
              <div className="admin-quick-links">
                {menuItems.slice(1).map((item) => (
                  <button
                    key={item.id}
                    onClick={() => setActiveTab(item.id)}
                  >
                    {item.icon} {item.label} →
                  </button>
                ))}
              </div>
            </section>
          </>
        )}

        {activeTab !== "overview" && (
          <section className="admin-content-card">
            <h2>{menuItems.find((item) => item.id === activeTab)?.label}</h2>
            <p>
              This section is ready for integration with your backend APIs.
            </p>
          </section>
        )}
      </main>
    </div>
  );
}


export default AdminDashboard;
