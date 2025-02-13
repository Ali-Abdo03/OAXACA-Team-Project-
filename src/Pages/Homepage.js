// Homepage.js
import React from "react";
import { useNavigate } from "react-router-dom";
import '.././styles.css';

const Homepage = () => {
  const navigate = useNavigate();

  return (
    <div className="bg-gray-200 min-h-screen">
      <header className="bg-gray-800 text-white text-center py-6">
        <h1 className="text-4xl font-bold uppercase">Oaxaca</h1>
      </header>

      <main className="flex flex-col items-center justify-center min-h-screen">
        <button
          onClick={() => navigate("/menu")}
          className="mt-6 bg-red-500 text-white px-6 py-3 rounded-lg shadow-lg hover:bg-red-600 transition text-xl"
        >
          Menu
        </button>
      </main>

      <footer className="bg-gray-800 text-white text-center py-4">
        <p className="text-sm">OPEN TUESDAY - FRIDAY: FROM 5 PM & SATURDAY: FROM 1 PM</p>
      </footer>
    </div>
  );
};

export default Homepage;