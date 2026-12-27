
import { useEffect, useState } from "react";
import api from "../../services/api";

function AdminApprovals() {
  const [approvals, setApprovals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchApprovals = async () => {
    try {
      setLoading(true);
      const response = await api.get("/admin/approvals/pending");
      setApprovals(response.data);
      setError("");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load approvals.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApprovals();
  }, []);

  const handleDecision = async (userId, decision) => {
    try {
      await api.post(`/admin/users/${userId}/${decision}`);
      setApprovals((previous) =>
        previous.filter((user) => user.userId !== userId)
      );
    } catch (err) {
      alert(err.response?.data?.message || `Failed to ${decision} user.`);
    }
  };

  if (loading) return <p>Loading pending approvals...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div className="admin-content-card">
      <h2>Pending Approvals</h2>

      {approvals.length === 0 ? (
        <p>No pending applications.</p>
      ) : (
        <div style={{ overflowX: "auto" }}>
          <table width="100%" cellPadding="12">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Role</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {approvals.map((user) => (
                <tr key={user.userId}>
                  <td>{user.name}</td>
                  <td>{user.email}</td>
                  <td>{user.phone}</td>
                  <td>{user.role}</td>
                  <td>
                    <button
                      onClick={() => handleDecision(user.userId, "approve")}
                    >
                      Approve
                    </button>
                    {" "}
                    <button
                      onClick={() => handleDecision(user.userId, "reject")}
                    >
                      Reject
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default AdminApprovals;
