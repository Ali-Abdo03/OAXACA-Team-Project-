import React, { useState } from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Homepage from "./Pages/Homepage";
import MenuPage from "./Pages/MenuPage";
import CheckoutPage from "./Pages/CheckoutPage";

const App = () => {
  const [cart, setCart] = useState([]);

  return (
    <Router>
      <Routes>
        <Route path="/" element={<Homepage />} />
        <Route
          path="/menu"
          element={<MenuPage cart={cart} setCart={setCart} />}
        />
        <Route path="/checkout" element={<CheckoutPage cart={cart} />} />
      </Routes>
    </Router>
  );
};

export default App;
