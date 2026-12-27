
import { BrowserRouter, Routes, Route } from "react-router-dom";

import Landing from "./pages/Landing";
import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";

import CustomerLayout from "./layouts/CustomerLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";
import CustomerRestaurantMenu from "./pages/customer/CustomerRestaurantMenu";
import CustomerOrderTracking from "./pages/customer/CustomerOrderTracking";
import CustomerDashboard from "./pages/customer/CustomerDashboard";
import CustomerCart from "./pages/customer/CustomerCart";
import CustomerCheckout from "./pages/customer/CustomerCheckout";
import CustomerConfirmOrder from "./pages/customer/CustomerConfirmOrder";

import RestaurantDashboard from "./pages/restaurant/RestaurantDashboard";
import RiderDashboard from "./pages/rider/RiderDashboard";

function App() {
  return (
    <BrowserRouter>
      <Routes>

        <Route path="/" element={<Landing />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
		<Route path="/admin/dashboard" element={<AdminDashboard />} />
		<Route path="/admin" element={<AdminDashboard />} />
        {/* All Customer Pages */}
        <Route path="/customer" element={<CustomerLayout />}>
          <Route path="dashboard" element={<CustomerDashboard />} />
          <Route
            path="restaurant/:restaurantId"
            element={<CustomerRestaurantMenu />}
          />
          <Route path="cart" element={<CustomerCart />} />
          <Route path="checkout" element={<CustomerCheckout />} />
          <Route
            path="confirm-order"
            element={<CustomerConfirmOrder />}
          />
          <Route
            path="orders/:orderId/track"
            element={<CustomerOrderTracking />}
          />
        </Route>

        {/* Restaurant */}
        <Route
          path="/restaurant/dashboard"
          element={<RestaurantDashboard />}
        />

        {/* Rider */}
        <Route path="/rider/dashboard" element={<RiderDashboard />} />

      </Routes>
    </BrowserRouter>
  );
}

export default App;
