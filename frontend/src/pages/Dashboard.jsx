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
      .catch(() => setError("Categories load nahi hui"));
  }, []);

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <h1 className="text-2xl font-bold">Dashboard</h1>
        {error && <p className="text-red-600">{error}</p>}
        <div className="grid sm:grid-cols-2 gap-4">
          {categories.map((c) => (
            <div key={c.id} className="bg-white rounded-lg shadow p-4">
              <h2 className="font-semibold">{c.name}</h2>
              <p className="text-sm text-gray-600">{c.description}</p>
            </div>
          ))}
        </div>
        <Link
          to="/practice/1"
          className="inline-block bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700"
        >
          Practice shuru karo (Stacks and Queues)
        </Link>
      </main>
    </div>
  );
}