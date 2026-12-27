
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  ArrowLeft, ShoppingCart, Plus, Minus, Trash2, LoaderCircle
} from "lucide-react";
import api from "../../services/api";

function CustomerCart() {
  const navigate = useNavigate();

  const [cart, setCart] = useState({
    items: [],
    totalItems: 0,
    totalAmount: 0
  });

  
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(false);
  const [error, setError] = useState("");

  const fetchCart = async () => {
    try {
      const response = await api.get("/cart");
      setCart(response.data);
    } catch {
      setError("Unable to load your cart.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCart();
  }, []);

  const updateQuantity = async (item, change) => {
    const quantity = item.quantity + change;
    setUpdating(true);
    setError("");

    try {
      const response = quantity <= 0
        ? await api.delete(`/cart/items/${item.menuItemId}`)
        : await api.put(`/cart/items/${item.menuItemId}`, {
            menuItemId: item.menuItemId,
            quantity
          });

      setCart(response.data);
    } catch {
      setError("Unable to update quantity.");
    } finally {
      setUpdating(false);
    }
  };

  const removeItem = async (menuItemId) => {
    setUpdating(true);
    setError("");

    try {
      const response = await api.delete(`/cart/items/${menuItemId}`);
      setCart(response.data);
    } catch {
      setError("Unable to remove item.");
    } finally {
      setUpdating(false);
    }
  };

  const clearCart = async () => {
    setUpdating(true);
    setError("");

    try {
      const response = await api.delete("/cart");
      setCart(response.data);
    } catch {
      setError("Unable to clear cart.");
    } finally {
      setUpdating(false);
    }
  };

  // Group cart items by restaurant
  const groupedItems = Object.values(
    cart.items.reduce((groups, item) => {
      const id = item.restaurantId;

      if (!groups[id]) {
        groups[id] = {
          restaurantName: item.restaurantName,
          items: []
        };
      }

      groups[id].items.push(item);
      return groups;
    }, {})
  );

  if (loading) {
    return <LoaderCircle className="loading-icon" />;
  }

  return (
    <div className="customer-dashboard">
      <main className="customer-main">
        <button onClick={() => navigate("/customer/dashboard")}>
          <ArrowLeft size={17} /> Back to restaurants
        </button>

        <h1>
          <ShoppingCart size={26} /> Your Cart
        </h1>

        <p>Review your selected items before checkout.</p>

        {error && <p className="dashboard-error">{error}</p>}

        {cart.items.length === 0 ? (
          <section className="cart-section">
            <h2>Your cart is empty</h2>
            <p>Add delicious food from your favourite restaurants.</p>
            <button onClick={() => navigate("/customer/dashboard")}>
              Explore restaurants
            </button>
          </section>
        ) : (
          <>
            {groupedItems.map((group, index) => (
              <section className="cart-section" key={index}>
                <h2>{group.restaurantName}</h2>

                {group.items.map((item) => (
                  <div className="cart-item" key={item.id}>
                    <div>
                      <strong>{item.menuItemName}</strong>
                      <p>₹{Number(item.price).toFixed(2)}</p>
                      <small>
                        Subtotal: ₹{Number(item.subtotal).toFixed(2)}
                      </small>
                    </div>

                    <div className="cart-controls">
                      <button
                        disabled={updating}
                        onClick={() => updateQuantity(item, -1)}
                      >
                        <Minus size={15} />
                      </button>

                      <span>{item.quantity}</span>

                      <button
                        disabled={updating}
                        onClick={() => updateQuantity(item, 1)}
                      >
                        <Plus size={15} />
                      </button>

                      <button
                        disabled={updating}
                        onClick={() => removeItem(item.menuItemId)}
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </div>
                ))}
              </section>
            ))}

            <section className="cart-section">
              <div className="cart-total">
                <strong>Total items</strong>
                <strong>{cart.totalItems}</strong>
              </div>

              <div className="cart-total">
                <strong>Total amount</strong>
                <strong>
                  ₹{Number(cart.totalAmount).toFixed(2)}
                </strong>
              </div>

              <button disabled={updating} onClick={clearCart}>
                Clear Cart
              </button>

              <button
                className="checkout-button"
                disabled={updating}
                onClick={() => navigate("/customer/checkout")}
              >
                Proceed to Checkout
              </button>
            </section>
          </>
        )}
      </main>
    </div>
  );
}

export default CustomerCart;
