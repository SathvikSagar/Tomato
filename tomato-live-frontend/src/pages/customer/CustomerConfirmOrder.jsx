
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  MapPin,
  CheckCircle,
  CreditCard,
  Truck,
} from "lucide-react";
import api from "../../services/api";

function CustomerConfirmOrder() {
  const navigate = useNavigate();

  const [cart, setCart] = useState(null);
  const [delivery, setDelivery] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [placingOrder, setPlacingOrder] = useState(false);
  const [payingOrderId, setPayingOrderId] = useState(null);
  const [placedOrders, setPlacedOrders] = useState(null);
  const [paymentTokens, setPaymentTokens] = useState({});
  const [paymentResults, setPaymentResults] = useState({});

  // LOAD CART AND DELIVERY DETAILS
  useEffect(() => {
    const loadDetails = async () => {
      try {
        const savedDelivery =
          sessionStorage.getItem("deliveryDetails");

        if (!savedDelivery) {
          navigate("/customer/checkout");
          return;
        }

        setDelivery(JSON.parse(savedDelivery));

        const response = await api.get("/cart");
        setCart(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message ||
          "Unable to load order details."
        );
      } finally {
        setLoading(false);
      }
    };

    loadDetails();
  }, [navigate]);

  // GENERATE TOKEN FOR EACH ORDER
  const generatePaymentTokens = async (orders) => {
    const tokens = {};
    const failedOrders = [];

    for (const order of orders) {
      try {
        const response = await api.post(
          `/payments/${order.orderId}/token`
        );

        tokens[order.orderId] = response.data;
      } catch (err) {
        failedOrders.push(order.orderId);
      }
    }

    setPaymentTokens(tokens);

    if (failedOrders.length > 0) {
      setError(
        `Payment token generation failed for order(s): ${failedOrders.join(", ")}. Retry token generation before paying.`
      );
    }
  };

  // PLACE ORDER
  const handlePlaceOrder = async () => {
    if (placingOrder || !delivery) return;

    setError("");
    setPlacingOrder(true);

    try {
      let checkoutKey = sessionStorage.getItem(
        "checkoutIdempotencyKey"
      );

      if (!checkoutKey) {
        checkoutKey = `checkout-${crypto.randomUUID()}`;

        sessionStorage.setItem(
          "checkoutIdempotencyKey",
          checkoutKey
        );
      }

      const response = await api.post(
        "/checkout",
        {
          deliveryAddress: delivery.deliveryAddress,
          deliveryLatitude: Number(delivery.deliveryLatitude),
          deliveryLongitude: Number(delivery.deliveryLongitude),
        },
        {
          headers: {
            "Idempotency-Key": checkoutKey,
          },
        }
      );

      const orders = response.data.orders || [];

      if (orders.length === 0) {
        throw new Error("No orders were created.");
      }

      setPlacedOrders(orders);

      // Automatically generate tokens after checkout.
      await generatePaymentTokens(orders);

      // Prevent accidental reuse for a future checkout.
      sessionStorage.removeItem("checkoutIdempotencyKey");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        err.message ||
        "Unable to place your order. Please try again."
      );
    } finally {
      setPlacingOrder(false);
    }
  };

  // RETRY TOKEN GENERATION
  const retryTokenGeneration = async (orderId) => {
    setError("");

    try {
      const response = await api.post(
        `/payments/${orderId}/token`
      );

      setPaymentTokens((previous) => ({
        ...previous,
        [orderId]: response.data,
      }));
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to generate payment token."
      );
    }
  };

  // PAY USING TOKEN
  const handleTokenPayment = async (orderId) => {
    const tokenData = paymentTokens[orderId];

    if (!tokenData?.paymentToken || payingOrderId !== null) {
      return;
    }

    setError("");
    setPayingOrderId(orderId);

    try {
      const response = await api.post(
        `/payments/${orderId}/mock-success`,
        {},
        {
          headers: {
            "X-Payment-Token": tokenData.paymentToken,
          },
        }
      );

      setPaymentResults((previous) => ({
        ...previous,
        [orderId]: response.data,
      }));
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Payment failed. Please try again."
      );
    } finally {
      setPayingOrderId(null);
    }
  };

  if (loading) {
    return <p>Loading order details...</p>;
  }

  // ORDER CREATED AND PAYMENT SCREEN
  if (placedOrders) {
    return (
      <div className="customer-dashboard">
        <main className="customer-main">
          <CheckCircle size={55} color="green" />

          <h1>Order Created Successfully!</h1>
          <p>Complete payment to confirm each order.</p>

          {error && (
            <p className="dashboard-error">{error}</p>
          )}

          {placedOrders.map((order) => {
            const payment = paymentResults[order.orderId];
            const tokenData = paymentTokens[order.orderId];

            const paid =
              payment?.paymentStatus === "SUCCEEDED";

            return (
              <section
                className="cart-section"
                key={order.orderId}
              >
                <h2>Order #{order.orderId}</h2>
                <h3>₹{order.total}</h3>

                <p>
                  Order Status:{" "}
                  {payment?.orderStatus || order.status}
                </p>

                <p>
                  Payment Status:{" "}
                  {paid ? "SUCCEEDED" : "PENDING"}
                </p>

                {!paid ? (
                  tokenData?.paymentToken ? (
                    <button
                      onClick={() =>
                        handleTokenPayment(order.orderId)
                      }
                      disabled={payingOrderId !== null}
                    >
                      <CreditCard size={17} />

                      {payingOrderId === order.orderId
                        ? "Processing Payment..."
                        : `Pay ₹${order.total} with Token`}
                    </button>
                  ) : (
                    <button
                      onClick={() =>
                        retryTokenGeneration(order.orderId)
                      }
                    >
                      Generate Payment Token
                    </button>
                  )
                ) : (
                  <>
                    <p style={{ color: "green" }}>
                      <CheckCircle size={18} />
                      Payment Successful!
                    </p>

                    <button
                      onClick={() =>
                        navigate(
                          `/customer/orders/${order.orderId}/track`
                        )
                      }
                    >
                      <Truck size={17} />
                      Track Order
                    </button>
                  </>
                )}
              </section>
            );
          })}

          <button
            onClick={() =>
              navigate("/customer/dashboard")
            }
          >
            Go to Dashboard
          </button>
        </main>
      </div>
    );
  }

  if (error && !cart) {
    return <p className="dashboard-error">{error}</p>;
  }

  if (!cart || !delivery) return null;

  // GROUP CART ITEMS BY RESTAURANT
  const groupedItems = Object.values(
    (cart.items || []).reduce((groups, item) => {
      const id = item.restaurantId;

      if (!groups[id]) {
        groups[id] = {
          restaurantName: item.restaurantName,
          items: [],
        };
      }

      groups[id].items.push(item);
      return groups;
    }, {})
  );

  return (
    <div className="customer-dashboard">
      <main className="customer-main">
        <button
          onClick={() =>
            navigate("/customer/checkout")
          }
        >
          <ArrowLeft size={17} />
          Back
        </button>

        <h1>Review Your Order</h1>

        <section className="cart-section">
          <h2>
            <MapPin size={20} />
            Delivery Address
          </h2>

          <p>{delivery.deliveryAddress}</p>

          <p>
            Coordinates: {delivery.deliveryLatitude},{" "}
            {delivery.deliveryLongitude}
          </p>
        </section>

        <h2>Order Summary</h2>

        {groupedItems.map((group, index) => (
          <section
            className="cart-section"
            key={index}
          >
            <h3>{group.restaurantName}</h3>

            {group.items.map((item) => (
              <div key={item.id}>
                <p>
                  {item.menuItemName} × {item.quantity}
                </p>
                <p>₹{item.subtotal}</p>
              </div>
            ))}
          </section>
        ))}

        <section className="cart-section">
          <h2>Grand Total</h2>
          <h2>₹{cart.totalAmount}</h2>
          <p>Total Items: {cart.totalItems}</p>
        </section>

        {error && (
          <p className="dashboard-error">{error}</p>
        )}

        <button
          onClick={handlePlaceOrder}
          disabled={
            placingOrder ||
            !cart.items?.length
          }
        >
          {placingOrder
            ? "Placing Order..."
            : "Place Order"}
        </button>
      </main>
    </div>
  );
}

export default CustomerConfirmOrder;
