import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <nav className="bg-white shadow">
      <div className="max-w-4xl mx-auto px-4 py-3 flex items-center justify-between">
        <Link to="/" className="font-bold text-indigo-600">
          AI Interview Prep
        </Link>
        {user && (
          <div className="flex items-center gap-4 text-sm">
                        <Link to="/history" className="text-indigo-600 font-medium">History</Link>
                        <Link to="/search" className="text-indigo-600 font-medium">Search</Link>
            <Link to="/mock" className="text-indigo-600 font-medium">Mock Interview</Link>
                        {user.role === "ADMIN" && (
              <Link to="/admin" className="text-indigo-600 font-medium">Admin</Link>
            )}
            <span className="text-gray-600">{user.email}</span>
            <button
              onClick={handleLogout}
              className="px-3 py-1 rounded bg-gray-100 hover:bg-gray-200"
            >
              Logout
            </button>
          </div>
        )}
      </div>
    </nav>
  );
}