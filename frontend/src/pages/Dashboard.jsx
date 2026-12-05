import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function Dashboard() {
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .get("/categories")
      .then((res) => setCategories(res.data))
      .catch(() => setError("Could not load categories"));
  }, []);

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <h1 className="text-2xl font-bold">Dashboard</h1>
        {error && <p className="text-red-600">{error}</p>}
        <div className="grid sm:grid-cols-2 gap-4">
          {categories.map((c) => (
            <Link
              key={c.id}
              to={`/category/${c.id}`}
              state={{ name: c.name }}
              className="bg-white rounded-lg shadow p-4 hover:shadow-md hover:ring-1 hover:ring-indigo-300 transition"
            >
              <h2 className="font-semibold">{c.name}</h2>
              <p className="text-sm text-gray-600">{c.description}</p>
            </Link>
          ))}
        </div>
      </main>
    </div>
  );
}