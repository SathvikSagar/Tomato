
import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  ArrowLeft, Utensils, LoaderCircle,
  ShoppingCart, Plus, Minus, Trash2
} from "lucide-react";
import api from "../../services/api";

function CustomerRestaurantMenu() {
  const { restaurantId } = useParams();
  const navigate = useNavigate();

  const [menu, setMenu] = useState([]);
  const [cart, setCart] = useState({
    items: [],
    totalItems: 0,
    totalAmount: 0
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [cartError, setCartError] = useState("");
  const [cartLoading, setCartLoading] = useState(false);

  const fetchCart = async () => {
    const response = await api.get("/cart");
    setCart(response.data);
  };

  useEffect(() => {
    const loadData = async () => {
      try {
        const [menuResponse, cartResponse] = await Promise.all([
          api.get(`/restaurants/${restaurantId}/menu`),
          api.get("/cart")
        ]);

        setMenu(menuResponse.data);
        setCart(cartResponse.data);
      } catch {
        setError("Unable to load menu or cart.");
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [restaurantId]);

  const addToCart = async (item) => {
    setCartLoading(true);
    setCartError("");

    try {
      const response = await api.post("/cart/items", {
        menuItemId: item.id,
        quantity: 1
      });

      setCart(response.data);
    } catch {
      setCartError("Unable to add item to cart.");
    } finally {
      setCartLoading(false);
    }
  };

  const updateQuantity = async (item, change) => {
    const newQuantity = item.quantity + change;

    setCartLoading(true);
    setCartError("");

    try {
      let response;

      if (newQuantity <= 0) {
        response = await api.delete(
          `/cart/items/${item.menuItemId}`
        );
      } else {
        response = await api.put(
          `/cart/items/${item.menuItemId}`,
          {
            menuItemId: item.menuItemId,
            quantity: newQuantity
          }
        );
      }

      setCart(response.data);
    } catch {
      setCartError("Unable to update cart.");
    } finally {
      setCartLoading(false);
    }
  };

  const removeItem = async (menuItemId) => {
    setCartLoading(true);
    setCartError("");

    try {
      const response = await api.delete(
        `/cart/items/${menuItemId}`
      );
      setCart(response.data);
    } catch {
      setCartError("Unable to remove item.");
    } finally {
      setCartLoading(false);
    }
  };

  return (
    <div className="customer-dashboard">
      <main className="customer-main">
        <button onClick={() => navigate("/customer/dashboard")}>
          <ArrowLeft size={17} /> Back to restaurants
        </button>

        <h1>Restaurant Menu</h1>
        <p>Choose your favourite food.</p>

        {loading ? (
          <LoaderCircle className="loading-icon" />
        ) : error ? (
          <p className="dashboard-error">{error}</p>
        ) : (
          <>
            <div className="restaurant-section">
              <h2>Available Food</h2>

              <div className="restaurant-grid">
                {menu.map((item) => (
                  <div className="restaurant-card" key={item.id}>
                    <div className="restaurant-placeholder">
                      <Utensils size={35} />
                    </div>

                    <div className="restaurant-info">
                      <h3>{item.name}</h3>
                      <h3>₹{Number(item.price).toFixed(2)}</h3>

                      <button
                        onClick={() => addToCart(item)}
                        disabled={cartLoading}
                      >
                        Add to Cart
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <section className="cart-section">
              <h2>
                <ShoppingCart size={22} />
                Your Cart ({cart.totalItems})
              </h2>

              {cartError && (
                <p className="dashboard-error">{cartError}</p>
              )}

              {cart.items.length === 0 ? (
                <p>Your cart is empty. Add something delicious!</p>
              ) : (
                <>
                  {cart.items.map((item) => (
                    <div className="cart-item" key={item.id}>
                      <div>
                        <strong>{item.menuItemName}</strong>
                        <p>
                          ₹{Number(item.price).toFixed(2)}
                        </p>
                        <small>{item.restaurantName}</small>
                      </div>

                      <div className="cart-controls">
                        <button
                          disabled={cartLoading}
                          onClick={() => updateQuantity(item, -1)}
                        >
                          <Minus size={15} />
                        </button>

                        <span>{item.quantity}</span>

                        <button
                          disabled={cartLoading}
                          onClick={() => updateQuantity(item, 1)}
                        >
                          <Plus size={15} />
                        </button>

                        <button
                          disabled={cartLoading}
                          onClick={() => removeItem(item.menuItemId)}
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </div>
                  ))}

                  <div className="cart-total">
                    <strong>Subtotal</strong>
                    <strong>
                      ₹{Number(cart.totalAmount).toFixed(2)}
                    </strong>
                  </div>

                  <button
                    className="checkout-button"
                    onClick={() => navigate("/customer/cart")}
                  >
                    Proceed to Checkout
                  </button>
                </>
              )}
            </section>
          </>
        )}
      </main>
    </div>
  );
}

export default CustomerRestaurantMenu;
