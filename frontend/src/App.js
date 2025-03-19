import { BrowserRouter as Router, Route, Routes } from "react-router-dom";
import { useState } from "react";
import Navbar from "./components/Navbar"
import Homepage from "./Pages/Homepage";
import MenuPage from "./Pages/MenuPage";
import CheckoutPage from "./Pages/CheckoutPage";
import OrderPage from "./Pages/OrderPage";
import OrderConfirmationPage from "./Pages/OrderConfirmationPage";
import WaiterPage from "./Pages/WaiterPage"
import WaiterMenuPage from "./Pages/WaiterMenuPage";
import OrderStatusPage from "./Pages/OrderStatusPage";
import WaiterDashboardLayout from "./components/WaiterDashboardLayout";
import KitchenStaffPage from "./Pages/KitchenStaffPage";
import WaiterNotifications from "./Pages/WaiterNotifications"
import TableNumberPage from "./Pages/TableNumberPage"
import "./components/Navbar.css";
import "./components/Logo.jpg"; 
import { CartProvider } from "./CartContext";

const MainPage = () => {
  return (
    <div>
      <Homepage />
      <OrderPage/>
    </div>
  )
}


function App() {
  return (
    <CartProvider>
    <Router>
      <Navbar />
      <Routes>
        <Route path="/" element={<MainPage />} />
        <Route path="/menu" element={<MenuPage/>}/>
        <Route path="/table-number" element={<TableNumberPage />} />
        <Route path="/checkout" element={<CheckoutPage/>} />
        <Route path="/order-confirmation" element={<OrderConfirmationPage />} />
        <Route path="/orderPage" element={<OrderPage/>}/>
        <Route path="/waiter" element={<WaiterPage/>}/>
        <Route path="/waiter/menu" element={<WaiterMenuPage />} />
        <Route
            path="/waiter/*"
            element={
              <WaiterDashboardLayout>
                <Routes>
                  <Route path="menu" element={<WaiterMenuPage />} />
                  <Route path="adjusting-menu" element={<WaiterPage />} /> {/* Redirect to WaiterPage */}
                  <Route path="availability" element={<div>Availability Placeholder</div>} />
                  <Route path="status-of-orders" element={<OrderStatusPage/>} />
                  <Route path="notifications" element={<WaiterNotifications />} />
                </Routes>
              </WaiterDashboardLayout>
            } />
        <Route path="/kitchen-staff" element={<KitchenStaffPage />} />
      </Routes>
    </Router>
    </CartProvider>
  );
}

export default App;
