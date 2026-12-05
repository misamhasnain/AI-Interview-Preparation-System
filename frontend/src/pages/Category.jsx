import { useEffect, useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function Category() {
  const { categoryId } = useParams();
  const location = useLocation();
  const [subcategories, setSubcategories] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get(`/categories/${categoryId}/subcategories`)
      .then((res) => setSubcategories(res.data))
      .catch(() => setError("Subcategories load nahi huin"))
      .finally(() => setLoading(false));
  }, [categoryId]);

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <Link to="/" className="text-sm text-indigo-600">&larr; Dashboard</Link>
        <h1 className="text-2xl font-bold">{location.state?.name || "Subcategories"}</h1>
        {error && <p className="text-red-600">{error}</p>}
        {!loading && !error && subcategories.length === 0 && (
          <p className="text-gray-600">Is category mein abhi koi subcategory nahi hai.</p>
        )}
        <div className="grid sm:grid-cols-2 gap-4">
          {subcategories.map((s) => (
            <Link
              key={s.id}
              to={`/practice/${s.id}`}
              className="bg-white rounded-lg shadow p-4 hover:shadow-md hover:ring-1 hover:ring-indigo-300 transition"
            >
              <h2 className="font-semibold">{s.name}</h2>
              <p className="text-sm text-gray-600">{s.description}</p>
              <p className="text-sm text-indigo-600 mt-2">Practice shuru karo &rarr;</p>
            </Link>
          ))}
        </div>
      </main>
    </div>
  );
}