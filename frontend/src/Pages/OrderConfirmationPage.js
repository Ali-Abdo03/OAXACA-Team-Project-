import React from 'react';
import { Link } from 'react-router-dom';

const OrderConfirmationPage = () => {
    return (
        <div className="container mx-auto px-4 py-16 text-center">
            <div className="bg-white p-8 rounded-lg shadow-lg max-w-md mx-auto">
                <h1 className="text-3xl font-bold text-green-600 mb-4">
                    Order Confirmed!
                </h1>
                <p className="text-gray-600 mb-8">
                    Thank you for your order. We'll start preparing your food right away!
                </p>
                <Link
                    to="/menu"
                    className="inline-block bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700"
                >
                    Return to Menu
                </Link>
            </div>
        </div>
    );
};

export default OrderConfirmationPage;