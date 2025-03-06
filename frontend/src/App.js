import { BrowserRouter as Router, Route, Routes } from "react-router-dom";
import { useState } from "react";
import Navbar from "./components/Navbar"
import Homepage from "./Pages/Homepage";
import MenuPage from "./Pages/MenuPage";
import CheckoutPage from "./Pages/CheckoutPage";
import OrderPage from "./Pages/OrderPage";
import OrderConfirmationPage from "./Pages/OrderConfirmationPage";
import WaiterPage from "./Pages/WaiterPage"
import "./components/Navbar.css";
import "./components/Logo.jpg"; 
import { CartProvider } from "./CartContext";

const MainPage = () => {
  return (
    <div>
      <Homepage />
      <OrderPage />
    </div>
  );
};


function App() {
  return (
    <CartProvider>
    <Router>
      <Navbar />
      <Routes>
        <Route path="/" element={<MainPage />} />
        <Route path="/menu" element={<MenuPage/>}/>
        <Route path="/checkout" element={<CheckoutPage/>} />
        <Route path="/order-confirmation" element={<OrderConfirmationPage />} />
        <Route path="/orderPage" element={<OrderPage/>}/>
        <Route path="/waiter" element={<WaiterPage/>}/>
      </Routes>
    </Router>
    </CartProvider>
  );
}

export default App;
