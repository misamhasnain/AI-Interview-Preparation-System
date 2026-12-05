import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import ProtectedRoute from "./components/ProtectedRoute";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Practice from "./pages/Practice";
import Category from "./pages/Category";
import AdminRoute from "./components/AdminRoute";
import Admin from "./pages/Admin";
import History from "./pages/History";
import Search from "./pages/Search";
import Mock from "./pages/Mock";

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
                    <Route path="/category/:categoryId" element={<ProtectedRoute><Category /></ProtectedRoute>} />
          <Route path="/practice/:subcategoryId" element={<ProtectedRoute><Practice /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
                    <Route path="/admin" element={<AdminRoute><Admin /></AdminRoute>} />
                              <Route path="/history" element={<ProtectedRoute><History /></ProtectedRoute>} />

                            <Route path="/search" element={<ProtectedRoute><Search /></ProtectedRoute>} />
          <Route path="/mock" element={<ProtectedRoute><Mock /></ProtectedRoute>} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}